package com.dduru.gildongmu.user.controller;

import com.dduru.gildongmu.common.annotation.CurrentUser;
import com.dduru.gildongmu.common.exception.GlobalExceptionHandler;
import com.dduru.gildongmu.post.service.PostQueryService;
import com.dduru.gildongmu.recommendation.service.TravelPreferenceService;
import com.dduru.gildongmu.user.service.MyPageOverviewQueryService;
import com.dduru.gildongmu.user.service.UserWithdrawalService;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class UserWithdrawalControllerTest {

    @Test
    void withdrawsCurrentUser() throws Exception {
        UserWithdrawalService service = mock(UserWithdrawalService.class);
        MockMvc mvc = standaloneSetup(new UserController(
                        mock(PostQueryService.class),
                        mock(TravelPreferenceService.class),
                        mock(MyPageOverviewQueryService.class),
                        service
                ))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(currentUserResolver(10L))
                .build();

        mvc.perform(delete("/api/v1/users/me"))
                .andExpect(status().isNoContent());

        verify(service).withdraw(10L);
    }

    private HandlerMethodArgumentResolver currentUserResolver(Long userId) {
        return new HandlerMethodArgumentResolver() {
            @Override
            public boolean supportsParameter(MethodParameter parameter) {
                return parameter.hasParameterAnnotation(CurrentUser.class);
            }

            @Override
            public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer container,
                                          NativeWebRequest request, WebDataBinderFactory factory) {
                return userId;
            }
        };
    }
}
