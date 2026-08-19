package com.example.ktbaihackathon14.login;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * 카카오로 로그인한 사용자.
 *
 * <p>액세스 토큰을 평문으로 저장한다. 해커톤 범위의 선택이며,
 * 운영 서비스라면 암호화하거나 별도 저장소로 분리해야 한다.
 */
@Entity
@Table(name = "kakao_user")
public class KakaoUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 카카오 회원번호. 같은 사용자가 다시 로그인해도 행이 늘어나지 않도록 unique로 둔다.
     */
    @Column(nullable = false, unique = true)
    private Long kakaoId;

    private String nickname;

    @Column(length = 512)
    private String profileImageUrl;

    @Column(length = 512)
    private String accessToken;

    @Column(length = 512)
    private String refreshToken;

    private LocalDateTime accessTokenExpiresAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    protected KakaoUser() {
        // JPA용 기본 생성자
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

    public Long getId() {
        return id;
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
