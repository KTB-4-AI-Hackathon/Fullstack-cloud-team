package com.example.ktbaihackathon14.login;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpSession;

/**
 * 로그인 흐름을 한 곳에 모은다.
 * 인가 코드 → 토큰 → 사용자 정보 → 저장 순서로 진행한다.
 */
@Service
public class LoginService {

    static final String SESSION_USER_ID = "loginUserId";

    private final KakaoOAuthClient kakaoOAuthClient;
    private final KakaoUserRepository kakaoUserRepository;

    public LoginService(KakaoOAuthClient kakaoOAuthClient, KakaoUserRepository kakaoUserRepository) {
        this.kakaoOAuthClient = kakaoOAuthClient;
        this.kakaoUserRepository = kakaoUserRepository;
    }

    @Transactional
    public KakaoUser login(String authorizationCode) {
        KakaoToken token = kakaoOAuthClient.requestToken(authorizationCode);
        KakaoProfile profile = kakaoOAuthClient.requestProfile(token.accessToken());

        // 처음 로그인하면 새로 만들고, 다시 로그인하면 기존 행의 토큰만 갱신한다.
        KakaoUser user = kakaoUserRepository.findByKakaoId(profile.id())
                .orElseGet(() -> new KakaoUser(profile.id()));
        user.apply(profile, token);

        return kakaoUserRepository.save(user);
    }

    /**
     * 세션에 담긴 사용자 ID로 현재 로그인한 사용자를 찾는다.
     */
    @Transactional(readOnly = true)
    public Optional<KakaoUser> findLoggedInUser(HttpSession session) {
        Object userId = session.getAttribute(SESSION_USER_ID);
        if (userId == null) {
            return Optional.empty();
        }
        return kakaoUserRepository.findById((Long) userId);
    }
}
