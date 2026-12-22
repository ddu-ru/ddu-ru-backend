package com.dduru.gildongmu.survey.controller;

import com.dduru.gildongmu.profile.exception.ProfileNotFoundException;
import com.dduru.gildongmu.survey.service.TravelStyleTagQueryService;
import com.dduru.gildongmu.survey.service.TravelStyleTagService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.contains;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TravelStyleTagApiIntegrationTest {

    private static final String TAGS = "/api/v1/users/me/travel-style-tags";

    @Autowired private MockMvc mvc;
    @MockitoBean private TravelStyleTagQueryService queries;
    @MockitoBean private TravelStyleTagService settings;

    @Test
    void bothEndpointsRequireAuthentication() throws Exception {
        mvc.perform(get(TAGS)).andExpect(status().isUnauthorized());
        mvc.perform(patch(TAGS + "/1").contentType(APPLICATION_JSON).content("{\"isVisible\":true}"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(queries, settings);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"isVisible\":null}", "{\"isVisible\":\"invalid\"}"})
    void rejectsMissingOrInvalidVisibility(String body) throws Exception {
        mvc.perform(patch(TAGS + "/1").with(authentication(principal()))
                        .contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data.errorCode").value("INVALID_INPUT_VALUE"));
        verifyNoInteractions(settings);
    }

    @Test
    void missingProfileUsesProfileError() throws Exception {
        when(queries.getMyTags(1L)).thenThrow(new ProfileNotFoundException());
        mvc.perform(get(TAGS).with(authentication(principal())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.data.errorCode").value("PROFILE_NOT_FOUND"));
    }

    @Test
    void documentsVisibilityAndHidesAuthenticatedUser() throws Exception {
        String list = "$.paths['" + TAGS + "'].get";
        String update = "$.paths['" + TAGS + "/{tagId}'].patch";
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath(list + ".responses['200']").exists())
                .andExpect(jsonPath(list + ".responses['401']").exists())
                .andExpect(jsonPath(list + ".parameters").doesNotExist())
                .andExpect(jsonPath(update + ".parameters[*].name", contains("tagId")))
                .andExpect(jsonPath(update + ".requestBody").exists())
                .andExpect(jsonPath(update + ".responses['400']").exists())
                .andExpect(jsonPath(update + ".responses['404']").exists())
                .andExpect(jsonPath("$.components.schemas.TravelStyleTagVisibilityRequest.required", contains("isVisible")));
    }

    private UsernamePasswordAuthenticationToken principal() {
        return new UsernamePasswordAuthenticationToken("1", null, List.of());
    }
}
