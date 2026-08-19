package com.example.ktbaihackathon14.login;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

/**
 * 로그인한 사용자의 액세스 토큰으로 카카오 API를 대신 호출해 응답을 그대로 보여준다.
 *
 * <p>토큰을 브라우저로 내려보내지 않기 위해 서버가 중개한다.
 * 화면에서 API가 실제로 동작하는지 확인하는 용도다.
 */
@RestController
@RequestMapping("/api/kakao")
public class KakaoApiController {

    private final LoginService loginService;
    private final KakaoOAuthClient kakaoOAuthClient;

    public KakaoApiController(LoginService loginService, KakaoOAuthClient kakaoOAuthClient) {
        this.loginService = loginService;
        this.kakaoOAuthClient = kakaoOAuthClient;
    }

    /**
     * 카카오톡 프로필 가져오기.
     * https://kapi.kakao.com/v1/api/talk/profile
     *
     * <p>talk_profile 동의항목이 필요하다. 없으면 카카오가 403과 함께 사유를 준다.
     */
    @GetMapping("/talk-profile")
    public ResponseEntity<Map<String, Object>> talkProfile(HttpSession session) {
        return call("/v1/api/talk/profile", session);
    }

    /**
     * 사용자 정보 가져오기. 비교용으로 함께 노출한다.
     */
    @GetMapping("/user-me")
    public ResponseEntity<Map<String, Object>> userMe(HttpSession session) {
        return call("/v2/user/me", session);
    }

    /**
     * 동의항목 목록. 어떤 항목이 켜져 있고 동의됐는지 확인할 때 쓴다.
     */
    @GetMapping("/scopes")
    public ResponseEntity<Map<String, Object>> scopes(HttpSession session) {
        return call("/v2/user/scopes", session);
    }

    private ResponseEntity<Map<String, Object>> call(String path, HttpSession session) {
        KakaoUser user = loginService.findLoggedInUser(session).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "로그인이 필요합니다."));
        }

        KakaoApiResult result;
        try {
            result = kakaoOAuthClient.get(path, user.getAccessToken());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("error", "카카오 호출 실패: " + e.getMessage()));
        }

        // 순서를 유지해야 화면에서 읽기 좋다.
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("endpoint", "GET https://kapi.kakao.com" + path);
        response.put("status", result.status());
        response.put("body", result.body() == null ? "" : result.body());
        return ResponseEntity.ok(response);
    }
}
