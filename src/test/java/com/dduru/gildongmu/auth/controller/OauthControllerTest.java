package com.dduru.gildongmu.auth.controller;

import com.dduru.gildongmu.auth.exception.InvalidTokenException;
import com.dduru.gildongmu.auth.service.OauthAuthService;
import com.dduru.gildongmu.common.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class OauthControllerTest {

    @Test
    void expiredRefreshTokenReturnsUnauthorizedWithInvalidTokenCode() throws Exception {
        OauthAuthService service = mock(OauthAuthService.class);
        doThrow(new InvalidTokenException())
                .when(service).refreshAccessToken("expired-token");
        MockMvc mvc = standaloneSetup(new OauthController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken":"expired-token"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.data.errorCode").value("INVALID_TOKEN"));
    }
}
