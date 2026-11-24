package com.dduru.gildongmu.auth.service;

import com.dduru.gildongmu.auth.dto.response.LoginResponse;
import com.dduru.gildongmu.auth.exception.InvalidTokenException;
import com.dduru.gildongmu.common.jwt.JwtTokenProvider;
import com.dduru.gildongmu.user.domain.User;
import com.dduru.gildongmu.user.domain.enums.OauthType;
import com.dduru.gildongmu.user.domain.enums.Role;
import io.jsonwebtoken.MalformedJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OauthAuthServiceTest {

    @Mock OauthFactory oauthFactory;
    @Mock JwtTokenProvider jwtTokenProvider;
    @Mock RefreshTokenService refreshTokenService;
    @Mock UserDomainService userDomainService;

    private OauthAuthService service;

    @BeforeEach
    void setUp() {
        service = new OauthAuthService(
                oauthFactory,
                jwtTokenProvider,
                refreshTokenService,
                userDomainService
        );
    }

    @Test
    void expiredRefreshTokenThrowsInvalidTokenBeforeUserAndRedisLookup() {
        when(jwtTokenProvider.validateRefreshToken("expired-token")).thenReturn(false);

        assertThatThrownBy(() -> service.refreshAccessToken("expired-token"))
                .isInstanceOf(InvalidTokenException.class);

        verify(jwtTokenProvider, never()).getUserIdFromToken(anyString());
        verifyNoInteractions(userDomainService, refreshTokenService);
    }

    @Test
    void parsingFailureIsConvertedToInvalidToken() {
        when(jwtTokenProvider.validateRefreshToken("malformed-token")).thenReturn(true);
        when(jwtTokenProvider.getUserIdFromToken("malformed-token"))
                .thenThrow(new MalformedJwtException("malformed"));

        assertThatThrownBy(() -> service.refreshAccessToken("malformed-token"))
                .isInstanceOf(InvalidTokenException.class);

        verifyNoInteractions(userDomainService, refreshTokenService);
    }

    @Test
    void validRefreshTokenIsProcessedInValidationOrder() {
        User user = User.builder()
                .email("user@example.com")
                .name("사용자")
                .oauthId("oauth-id")
                .oauthType(OauthType.KAKAO)
                .role(Role.USER)
                .build();
        ReflectionTestUtils.setField(user, "id", 10L);

        when(jwtTokenProvider.validateRefreshToken("refresh-token")).thenReturn(true);
        when(jwtTokenProvider.getUserIdFromToken("refresh-token")).thenReturn(10L);
        when(userDomainService.getUserOrThrow(10L)).thenReturn(user);
        when(refreshTokenService.validateRefreshToken(10L, "refresh-token")).thenReturn(true);
        when(jwtTokenProvider.createToken(10L, Role.USER)).thenReturn("new-access-token");

        LoginResponse response = service.refreshAccessToken("refresh-token");

        assertThat(response.accessToken()).isEqualTo("new-access-token");
        assertThat(response.refreshToken()).isEqualTo("refresh-token");
        InOrder order = inOrder(jwtTokenProvider, userDomainService, refreshTokenService);
        order.verify(jwtTokenProvider).validateRefreshToken("refresh-token");
        order.verify(jwtTokenProvider).getUserIdFromToken("refresh-token");
        order.verify(userDomainService).getUserOrThrow(10L);
        order.verify(refreshTokenService).validateRefreshToken(10L, "refresh-token");
    }
}
