package com.example.ktbaihackathon14;

import java.time.LocalDateTime;
import java.util.Map;

import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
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

    private final MongoTemplate mongoTemplate;

    public ApiController(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "database", databaseVersion(),
                "checkedAt", LocalDateTime.now().toString());
    }

    /**
     * 실제로 명령을 보내 컨테이너까지 살아 있는지 확인한다.
     */
    private String databaseVersion() {
        try {
            Document buildInfo = mongoTemplate.executeCommand(new Document("buildInfo", 1));
            return "MongoDB " + buildInfo.getString("version")
                    + " (" + mongoTemplate.getDb().getName() + ")";
        } catch (Exception e) {
            return "unavailable: " + e.getMessage();
        }
    }
}
