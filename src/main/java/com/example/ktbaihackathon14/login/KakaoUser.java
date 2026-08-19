package com.example.ktbaihackathon14.login;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 카카오로 로그인한 사용자.
 *
 * <p>액세스 토큰을 평문으로 저장한다. 해커톤 범위의 선택이며,
 * 운영 서비스라면 암호화하거나 별도 저장소로 분리해야 한다.
 */
@Document(collection = "kakao_user")
public class KakaoUser {

    /**
     * MongoDB가 만들어주는 ObjectId 문자열.
     */
    @Id
    private String id;

    /**
     * 카카오 회원번호. 같은 사용자가 다시 로그인해도 문서가 늘어나지 않도록 unique 인덱스를 건다.
     * 인덱스는 spring.data.mongodb.auto-index-creation=true 일 때 기동 시 생성된다.
     */
    @Indexed(unique = true)
    private Long kakaoId;

    private String nickname;

    private String profileImageUrl;

    private String accessToken;

    private String refreshToken;

    private LocalDateTime accessTokenExpiresAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    protected KakaoUser() {
        // 매핑용 기본 생성자
    }

    public KakaoUser(Long kakaoId) {
        this.kakaoId = kakaoId;
        this.createdAt = LocalDateTime.now();
    }

    /**
     * 로그인할 때마다 프로필과 토큰을 최신 값으로 갱신한다.
     */
    public void apply(KakaoProfile profile, KakaoToken token) {
        this.nickname = profile.nickname();
        this.profileImageUrl = profile.profileImageUrl();
        this.accessToken = token.accessToken();
        this.refreshToken = token.refreshToken();
        this.accessTokenExpiresAt = token.expiresIn() == null
                ? null
                : LocalDateTime.now().plusSeconds(token.expiresIn());
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 화면에 표시할 이름. 동의항목을 켜지 않으면 닉네임이 내려오지 않는다.
     */
    public String displayName() {
        return nickname == null || nickname.isBlank() ? "이름 미제공" : nickname;
    }

    /**
     * 액세스 토큰은 비밀값이므로 화면에는 앞 6자만 보여준다.
     */
    public String maskedAccessToken() {
        if (accessToken == null || accessToken.length() <= 6) {
            return "-";
        }
        return accessToken.substring(0, 6) + "…(" + accessToken.length() + "자)";
    }

    public String getId() {
        return id;
    }

    /**
     * 액세스 토큰은 비밀값이라 같은 패키지 안에서만 꺼낼 수 있게 둔다.
     * 화면이나 API 응답에 그대로 실어 보내면 안 된다.
     */
    String getAccessToken() {
        return accessToken;
    }

    public Long getKakaoId() {
        return kakaoId;
    }

    public String getNickname() {
        return nickname;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public LocalDateTime getAccessTokenExpiresAt() {
        return accessTokenExpiresAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
