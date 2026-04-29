package com.bot.client;

import com.bot.config.AiConfig;
import com.bot.model.AiRequest;
import com.bot.model.AiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OpenAiClient {
    private final AiConfig config;
    private final WebClient.Builder webClientBuilder;

    private WebClient getClient() {
        return webClientBuilder
            .baseUrl(config.getBaseUrl())
            .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + config.getApiKey())
            .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .build();
    }

    public Mono<AiResponse> chatCompletion(List<AiRequest.AiMessage> messages) {
        AiRequest request = new AiRequest();
        request.setModel(config.getModel());
        request.setMessages(messages);
        request.setMaxTokens(config.getMaxTokens());
        request.setTemperature(config.getTemperature());

        return getClient().post()
            .uri("/chat/completions")
            .bodyValue(request)
            .retrieve()
            .bodyToMono(AiResponse.class)
            .doOnNext(resp -> log.debug("AI响应: {}", resp))
            .doOnError(e -> log.error("AI请求失败", e));
    }

    public Mono<String> chat(String userMessage, String contextId) {
        List<AiRequest.AiMessage> messages = new ArrayList<>();
        if (config.getSystemPrompt() != null && !config.getSystemPrompt().isBlank()) {
            messages.add(new AiRequest.AiMessage("system", config.getSystemPrompt()));
        }
        messages.add(new AiRequest.AiMessage("user", userMessage));

        return chatCompletion(messages)
            .map(resp -> {
                if (resp.getChoices() == null || resp.getChoices().isEmpty()) {
                    return "抱歉，我暂时无法回答这个问题。";
                }
                return resp.getChoices().get(0).getMessage().getContent();
            })
            .onErrorResume(e -> {
                log.error("AI对话异常", e);
                return Mono.just("服务暂时不可用，请稍后重试。");
            });
    }
}
