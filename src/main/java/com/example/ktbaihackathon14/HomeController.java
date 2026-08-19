package com.example.ktbaihackathon14;

import com.example.ktbaihackathon14.login.KakaoOAuthClient;
import com.example.ktbaihackathon14.login.LoginService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;

/**
 * 서버 렌더링 경로의 예시.
 * 초기 화면에 필요한 데이터는 Model에 담아 Thymeleaf가 HTML로 그린다.
 */
@Controller
public class HomeController {

    private final LoginService loginService;
    private final KakaoOAuthClient kakaoOAuthClient;

    public HomeController(LoginService loginService, KakaoOAuthClient kakaoOAuthClient) {
        this.loginService = loginService;
        this.kakaoOAuthClient = kakaoOAuthClient;
    }

    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        model.addAttribute("projectName", "KTB AI Hackathon 14");
        model.addAttribute("renderedBy", "Thymeleaf (서버 렌더링)");

        // 로그인한 사용자가 있으면 완료 화면을, 없으면 로그인 버튼을 그린다.
        model.addAttribute("loginUser", loginService.findLoggedInUser(session).orElse(null));
        model.addAttribute("kakaoConfigured", kakaoOAuthClient.isConfigured());
        model.addAttribute("kakaoRedirectUri", kakaoOAuthClient.redirectUri());

        return "index";
    }
}
