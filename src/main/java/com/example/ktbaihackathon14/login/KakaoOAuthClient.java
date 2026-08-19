package com.example.ktbaihackathon14.login;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * 카카오 인증 서버와 통신한다.
 *
 * <p>세 요청 모두 REST API 키를 쓴다. JavaScript 키로는 토큰을 발급받을 수 없다.
 */
@Component
public class KakaoOAuthClient {

    private static final String AUTH_HOST = "https://kauth.kakao.com";
    private static final String API_HOST = "https://kapi.kakao.com";

    private final RestClient restClient = RestClient.create();

    private final String restApiKey;
    private final String clientSecret;
    private final String redirectUri;

    public KakaoOAuthClient(
            @Value("${kakao.rest-api-key:}") String restApiKey,
            @Value("${kakao.client-secret:}") String clientSecret,
            @Value("${kakao.redirect-uri:}") String redirectUri) {
        this.restApiKey = restApiKey;
        this.clientSecret = clientSecret;
        this.redirectUri = redirectUri;
    }

    /**
     * 키가 설정되지 않았으면 로그인 버튼을 비활성화하기 위해 확인한다.
     */
    public boolean isConfigured() {
        return StringUtils.hasText(restApiKey);
    }

    public String redirectUri() {
        return redirectUri;
    }

    /**
     * 사용자를 보낼 카카오 로그인 화면 주소.
     */
    public String authorizeUrl(String state) {
        return UriComponentsBuilder.fromUriString(AUTH_HOST + "/oauth/authorize")
                .queryParam("client_id", restApiKey)
                .queryParam("redirect_uri", redirectUri)
                .queryParam("response_type", "code")
                .queryParam("state", state)
                .build()
                .toUriString();
    }

    /**
     * 인가 코드를 액세스 토큰으로 교환한다. 인가 코드는 1회용이라 재사용하면 실패한다.
     */
    public KakaoToken requestToken(String code) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "authorization_code");
        form.add("client_id", restApiKey);
        form.add("redirect_uri", redirectUri);
        form.add("code", code);
        if (StringUtils.hasText(clientSecret)) {
            form.add("client_secret", clientSecret);
        }

        return restClient.post()
                .uri(AUTH_HOST + "/oauth/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(KakaoToken.class);
    }

    /**
     * 카카오 API를 GET으로 호출하고 응답을 상태 코드째로 돌려준다.
     *
     * <p>exchange()를 쓰면 4xx/5xx에도 예외를 던지지 않아 에러 응답 본문을 그대로 볼 수 있다.
     * 동의항목이 없으면 카카오가 어떤 코드를 주는지 확인해야 하므로 이 방식이 필요하다.
     */
    public KakaoApiResult get(String path, String accessToken) {
        return restClient.get()
                .uri(API_HOST + path)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .exchange((request, response) -> new KakaoApiResult(
                        response.getStatusCode().value(),
                        response.bodyTo(String.class)), false);
    }

    public KakaoProfile requestProfile(String accessToken) {
        return restClient.get()
                .uri(API_HOST + "/v2/user/me")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .body(KakaoProfile.class);
    }
}
