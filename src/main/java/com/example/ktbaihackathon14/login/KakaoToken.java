package com.example.ktbaihackathon14.login;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 카카오 토큰 발급 응답.
 * https://kauth.kakao.com/oauth/token
 */
public record KakaoToken(
        @JsonProperty("access_token") String accessToken,
        @JsonProperty("refresh_token") String refreshToken,
        @JsonProperty("expires_in") Long expiresIn,
        @JsonProperty("token_type") String tokenType) {
}
