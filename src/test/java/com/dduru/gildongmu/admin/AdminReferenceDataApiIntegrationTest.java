package com.dduru.gildongmu.admin;

import com.dduru.gildongmu.admin.avatar.service.AdminAvatarProfileService;
import com.dduru.gildongmu.admin.bgcolor.service.AdminBgColorService;
import com.dduru.gildongmu.admin.destination.dto.AdminDestinationListResponse;
import com.dduru.gildongmu.admin.destination.service.AdminDestinationService;
import com.dduru.gildongmu.admin.survey.service.AdminSurveyQuestionService;
import com.dduru.gildongmu.admin.user.dto.response.AdminSurveyResultResponse;
import com.dduru.gildongmu.admin.user.service.AdminUserSurveyService;
import com.dduru.gildongmu.onboarding.domain.enums.SurveyStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AdminReferenceDataApiIntegrationTest {

    @Autowired MockMvc mvc;
    @MockitoBean AdminAvatarProfileService avatarService;
    @MockitoBean AdminDestinationService destinationService;
    @MockitoBean AdminBgColorService bgColorService;
    @MockitoBean AdminSurveyQuestionService questionService;
    @MockitoBean AdminUserSurveyService userSurveyService;

    @Test
    void guestsCannotAccessAdminReferenceData() throws Exception {
        for (String path : List.of(
                "/api/v1/admin/avatar-profiles",
                "/api/v1/admin/destinations",
                "/api/v1/admin/bg-colors",
                "/api/v1/admin/survey-questions",
                "/api/v1/admin/users/1/survey-result")) {
            mvc.perform(get(path)).andExpect(status().isUnauthorized());
        }
    }

    @Test
    @WithMockUser(username = "1")
    void ordinaryUsersCannotAccessAdminReferenceData() throws Exception {
        mvc.perform(get("/api/v1/admin/avatar-profiles")).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/admin/destinations")).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/admin/bg-colors")).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/admin/survey-questions")).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/admin/users/1/survey-result")).andExpect(status().isForbidden());
        verifyNoInteractions(avatarService, destinationService, bgColorService, questionService, userSurveyService);
    }

    @Test
    @WithMockUser(username = "2", roles = "ADMIN")
    void adminCanReadReferenceDataAndIncompleteSurveyStatus() throws Exception {
        when(avatarService.findAll()).thenReturn(List.of());
        when(destinationService.findAll(eq(null), eq(null), any())).thenReturn(
                new AdminDestinationListResponse(List.of(), 0, 0, 0, 20, true));
        when(bgColorService.findAll()).thenReturn(List.of());
        when(questionService.findAll()).thenReturn(List.of());
        when(userSurveyService.findByUserId(1L)).thenReturn(
                AdminSurveyResultResponse.incomplete(1L, SurveyStatus.SKIPPED));

        mvc.perform(get("/api/v1/admin/avatar-profiles")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/admin/destinations")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/admin/bg-colors")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/admin/survey-questions")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/admin/users/1/survey-result"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.surveyStatus").value("SKIPPED"))
                .andExpect(jsonPath("$.data.completed").value(false));
        verify(userSurveyService).findByUserId(1L);
    }

    @Test
    void adminOpenApiContainsReferenceDataPaths() throws Exception {
        mvc.perform(get("/v3/api-docs/admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/admin/avatar-profiles'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/admin/avatar-profiles/{avatarType}'].patch").exists())
                .andExpect(jsonPath("$.paths['/api/v1/admin/destinations'].post").exists())
                .andExpect(jsonPath("$.paths['/api/v1/admin/destinations'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/admin/destinations'].post.responses['401']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/admin/destinations'].post.responses['403']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/admin/destinations/{destinationId}'].delete.responses['204']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/admin/bg-colors/display-orders'].patch").exists())
                .andExpect(jsonPath("$.paths['/api/v1/admin/survey-questions'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/admin/users/{userId}/survey-result'].get").exists());
    }
}
