package com.example.ktbaihackathon14.login;

/**
 * 카카오 API 호출 결과. 성공/실패를 가리지 않고 상태 코드와 본문을 그대로 담는다.
 */
public record KakaoApiResult(int status, String body) {
}
