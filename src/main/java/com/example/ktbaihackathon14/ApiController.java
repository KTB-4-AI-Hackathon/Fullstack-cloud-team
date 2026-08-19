package com.example.ktbaihackathon14;

import java.time.LocalDateTime;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 클라이언트 렌더링 경로의 예시.
 * 화면 갱신에 필요한 데이터는 JSON으로 내려보내고 app.js가 DOM을 바꾼다.
 */
@RestController
@RequestMapping("/api")
public class ApiController {

    private final DataSource dataSource;

    public ApiController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "database", databaseVersion(),
                "checkedAt", LocalDateTime.now().toString());
    }

    /**
     * 실제로 커넥션을 열어 컨테이너까지 살아 있는지 확인한다.
     */
    private String databaseVersion() {
        try (var connection = dataSource.getConnection();
             var statement = connection.createStatement();
             var rs = statement.executeQuery("SELECT version()")) {
            return rs.next() ? rs.getString(1) : "unknown";
        } catch (Exception e) {
            return "unavailable: " + e.getMessage();
        }
    }
}
