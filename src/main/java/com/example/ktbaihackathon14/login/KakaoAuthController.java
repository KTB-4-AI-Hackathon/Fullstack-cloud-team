package com.example.ktbaihackathon14.login;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/oauth/kakao")
public class KakaoAuthController {

    private static final Logger log = LoggerFactory.getLogger(KakaoAuthController.class);

    private static final String SESSION_STATE = "kakaoOauthState";

    private final KakaoOAuthClient kakaoOAuthClient;
    private final LoginService loginService;

    public KakaoAuthController(KakaoOAuthClient kakaoOAuthClient, LoginService loginService) {
        this.kakaoOAuthClient = kakaoOAuthClient;
        this.loginService = loginService;
    }

    /**
     * 카카오 로그인 화면으로 보낸다.
     * state는 위조된 콜백 요청을 걸러내기 위한 값으로, 세션에 보관했다가 콜백에서 대조한다.
     */
    @GetMapping("/login")
    public String login(HttpSession session, RedirectAttributes redirectAttributes) {
        if (!kakaoOAuthClient.isConfigured()) {
            redirectAttributes.addFlashAttribute("loginError",
                    "kakao.rest-api-key가 설정되지 않았습니다. application-local.properties를 확인하세요.");
            return "redirect:/";
        }

        String state = UUID.randomUUID().toString();
        session.setAttribute(SESSION_STATE, state);

        return "redirect:" + kakaoOAuthClient.authorizeUrl(state);
    }

    /**
     * 카카오가 인가 코드를 붙여 돌려보내는 지점.
     *
     * <p>처리 후 반드시 리다이렉트한다. 이 URL을 그대로 렌더링하면 새로고침 시
     * 이미 사용한 인가 코드로 다시 요청이 나가 실패한다.
     */
    @GetMapping("/callback")
    public String callback(
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String error,
            @RequestParam(name = "error_description", required = false) String errorDescription,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        String expectedState = (String) session.getAttribute(SESSION_STATE);
        session.removeAttribute(SESSION_STATE);

        // 사용자가 동의 화면에서 취소한 경우 카카오가 error를 붙여 보낸다.
        if (StringUtils.hasText(error)) {
            redirectAttributes.addFlashAttribute("loginError",
                    "카카오 로그인이 취소되었습니다. (" + error + ": " + errorDescription + ")");
            return "redirect:/";
        }

        if (!StringUtils.hasText(code)) {
            redirectAttributes.addFlashAttribute("loginError", "인가 코드가 전달되지 않았습니다.");
            return "redirect:/";
        }

        if (expectedState == null || !expectedState.equals(state)) {
            redirectAttributes.addFlashAttribute("loginError",
                    "state 값이 일치하지 않습니다. 로그인을 처음부터 다시 시도해주세요.");
            return "redirect:/";
        }

        try {
            KakaoUser user = loginService.login(code);
            session.setAttribute(LoginService.SESSION_USER_ID, user.getId());
        } catch (Exception e) {
            log.error("카카오 로그인 처리 실패", e);
            redirectAttributes.addFlashAttribute("loginError",
                    "로그인 처리에 실패했습니다: " + e.getMessage());
        }

        return "redirect:/";
    }

    /**
     * 세션만 지운다. 카카오 계정 자체의 로그아웃이나 연결 끊기는 하지 않는다.
     */
    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
