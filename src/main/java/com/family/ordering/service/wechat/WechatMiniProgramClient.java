package com.family.ordering.service.wechat;

import com.fasterxml.jackson.databind.JsonNode;
import com.family.ordering.config.WechatOrderProperties;
import java.net.http.HttpClient;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class WechatMiniProgramClient {

    private final WechatOrderProperties properties;
    private final RestClient restClient;
    private String accessToken;
    private Instant tokenExpiresAt = Instant.EPOCH;

    public WechatMiniProgramClient(WechatOrderProperties properties) {
        this.properties = properties;
        var factory = new JdkClientHttpRequestFactory(HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3)).build());
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.restClient = RestClient.builder()
                .baseUrl("https://api.weixin.qq.com")
                .requestFactory(factory)
                .build();
    }

    public String exchangeOpenId(String code) {
        try {
            JsonNode reply = restClient.get().uri("/sns/jscode2session"
                            + "?appid={appId}&secret={secret}&js_code={code}&grant_type=authorization_code",
                    properties.appId(), properties.appSecret(), code)
                    .retrieve().body(JsonNode.class);
            return readRequiredValue(reply, "openid");
        } catch (RestClientException exception) {
            throw new WechatRequestException(-1);
        }
    }

    public void sendOrderReminder(String openId, Map<String, Map<String, String>> data) {
        String token = getAccessToken();
        try {
            JsonNode reply = restClient.post().uri("/cgi-bin/message/subscribe/send?access_token={token}", token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "touser", openId,
                            "template_id", properties.templateId(),
                            "page", "pages/chefOrders/chefOrders",
                            "miniprogram_state", properties.miniprogramState(),
                            "lang", "zh_CN",
                            "data", data))
                    .retrieve().body(JsonNode.class);
            int code = reply == null ? -1 : reply.path("errcode").asInt(-1);
            if (code != 0) {
                if (code == 40001 || code == 42001) invalidate(token);
                throw new WechatRequestException(code);
            }
        } catch (RestClientException exception) {
            throw new WechatRequestException(-1);
        }
    }

    private synchronized String getAccessToken() {
        if (Instant.now().isBefore(tokenExpiresAt)) return accessToken;
        try {
            JsonNode reply = restClient.post().uri("/cgi-bin/stable_token")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "grant_type", "client_credential",
                            "appid", properties.appId(),
                            "secret", properties.appSecret(),
                            "force_refresh", false))
                    .retrieve().body(JsonNode.class);
            accessToken = readRequiredValue(reply, "access_token");
            tokenExpiresAt = Instant.now().plusSeconds(Math.max(0, reply.path("expires_in").asLong() - 120));
            return accessToken;
        } catch (RestClientException exception) {
            throw new WechatRequestException(-1);
        }
    }

    private synchronized void invalidate(String token) {
        if (token.equals(accessToken)) tokenExpiresAt = Instant.EPOCH;
    }

    private static String readRequiredValue(JsonNode reply, String key) {
        if (reply == null) throw new WechatRequestException(-1);
        int code = reply.path("errcode").asInt(0);
        String value = reply.path(key).asText("");
        if (code != 0 || value.isBlank()) throw new WechatRequestException(code == 0 ? -1 : code);
        return value;
    }

    public static final class WechatRequestException extends RuntimeException {
        private final int code;

        WechatRequestException(int code) {
            super("WeChat request failed: " + code);
            this.code = code;
        }

        int code() {
            return code;
        }
    }
}
