package com.example.ktbaihackathon14;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 서버 렌더링 경로의 예시.
 * 초기 화면에 필요한 데이터는 Model에 담아 Thymeleaf가 HTML로 그린다.
 */
@Controller
public class HomeController {

    /**
     * 카카오 JavaScript 키. application.properties에 비어 있으면 빈 문자열이 들어온다.
     */
    private final String kakaoJavascriptKey;

    private final String kakaoRedirectUri;

    public HomeController(
            @Value("${kakao.javascript-key:}") String kakaoJavascriptKey,
            @Value("${kakao.redirect-uri:}") String kakaoRedirectUri) {
        this.kakaoJavascriptKey = kakaoJavascriptKey;
        this.kakaoRedirectUri = kakaoRedirectUri;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("projectName", "KTB AI Hackathon 14");
        model.addAttribute("renderedBy", "Thymeleaf (서버 렌더링)");
        model.addAttribute("kakaoJavascriptKey", kakaoJavascriptKey);
        model.addAttribute("kakaoRedirectUri", kakaoRedirectUri);
        return "index";
    }
}
