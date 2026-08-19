package com.example.ktbaihackathon14.login;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 카카오 사용자 정보 응답.
 * https://kapi.kakao.com/v2/user/me
 *
 * <p>닉네임과 프로필 사진은 카카오 콘솔에서 동의항목을 켜고 사용자가 동의해야 내려온다.
 * 켜지 않았거나 동의하지 않으면 kakaoAccount / profile이 null이므로 항상 방어적으로 읽는다.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record KakaoProfile(
        Long id,
        @JsonProperty("kakao_account") KakaoAccount kakaoAccount) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record KakaoAccount(Profile profile) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Profile(
            String nickname,
            @JsonProperty("profile_image_url") String profileImageUrl) {
    }

    public String nickname() {
        Profile profile = profileOrNull();
        return profile == null ? null : profile.nickname();
    }

    public String profileImageUrl() {
        Profile profile = profileOrNull();
        return profile == null ? null : profile.profileImageUrl();
    }

    private Profile profileOrNull() {
        return kakaoAccount == null ? null : kakaoAccount.profile();
    }
}
