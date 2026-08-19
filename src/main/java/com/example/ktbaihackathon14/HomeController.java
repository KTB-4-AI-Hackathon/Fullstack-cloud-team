package com.example.ktbaihackathon14;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 서버 렌더링 경로의 예시.
 * 초기 화면에 필요한 데이터는 Model에 담아 Thymeleaf가 HTML로 그린다.
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("projectName", "KTB AI Hackathon 14");
        model.addAttribute("renderedBy", "Thymeleaf (서버 렌더링)");
        return "index";
    }
}
