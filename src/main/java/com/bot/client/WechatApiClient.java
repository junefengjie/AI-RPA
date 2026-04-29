package com.bot.client;

import com.bot.config.WechatConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class WechatApiClient {
    private final WechatConfig config;
    private final WebClient webClient;

    private final Map<String, AccessToken> tokenCache = new ConcurrentHashMap<>();

    public String getAccessToken() {
        AccessToken cached = tokenCache.get("default");
        if (cached != null && !cached.isExpired()) {
            return cached.token;
        }

        String url = String.format(
            "https://qyapi.weixin.qq.com/cgi-bin/gettoken?corpid=%s&corpsecret=%s",
            config.getCorpId(), config.getSecret()
        );

        Map<String, Object> resp = webClient.get()
            .uri(url)
            .retrieve()
            .bodyToMono(Map.class)
            .block();

        if (resp == null || resp.get("access_token") == null) {
            log.error("获取企业微信access_token失败: {}", resp);
            throw new RuntimeException("获取access_token失败");
        }

        String token = (String) resp.get("access_token");
        Integer expiresIn = (Integer) resp.get("expires_in");
        tokenCache.put("default", new AccessToken(token, Instant.now().getEpochSecond() + expiresIn - 300));
        return token;
    }

    public void sendTextMessage(String userId, String content) {
        String token = getAccessToken();
        String url = "https://qyapi.weixin.qq.com/cgi-bin/message/send?access_token=" + token;

        Map<String, Object> body = Map.of(
            "touser", userId,
            "msgtype", "text",
            "agentid", config.getAgentId(),
            "text", Map.of("content", content),
            "safe", 0
        );

        Map<String, Object> resp = webClient.post()
            .uri(url)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(body)
            .retrieve()
            .bodyToMono(Map.class)
            .block();

        if (resp == null || !Integer.valueOf(0).equals(resp.get("errcode"))) {
            log.error("发送企业微信消息失败: {}", resp);
        } else {
            log.info("消息发送成功到用户: {}", userId);
        }
    }

    public void sendWebhookMessage(String content) {
        if (config.getWebhookKey() == null || config.getWebhookKey().isBlank()) {
            log.warn("Webhook key未配置，跳过发送");
            return;
        }

        String url = "https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=" + config.getWebhookKey();

        Map<String, Object> body = Map.of(
            "msgtype", "markdown",
            "markdown", Map.of("content", content)
        );

        webClient.post()
            .uri(url)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(body)
            .retrieve()
            .bodyToMono(Map.class)
            .subscribe(resp -> {
                if (!Integer.valueOf(0).equals(resp.get("errcode"))) {
                    log.error("Webhook发送失败: {}", resp);
                }
            });
    }

    private record AccessToken(String token, long expireAt) {
        boolean isExpired() {
            return Instant.now().getEpochSecond() >= expireAt;
        }
    }
}
