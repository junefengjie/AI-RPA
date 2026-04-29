package com.bot.service;

import com.bot.client.OpenAiClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiService {
    private final OpenAiClient openAiClient;

    // 简单的上下文缓存（生产环境建议用Redis）
    private final Map<String, String> contextCache = new ConcurrentHashMap<>();

    public Mono<String> processMessage(String userId, String content) {
        String context = contextCache.getOrDefault(userId, "");
        String fullPrompt = context.isEmpty() ? content : "前文:\n" + context + "\n\n用户问题:\n" + content;

        return openAiClient.chat(fullPrompt, userId)
            .doOnNext(reply -> {
                // 更新上下文（保留最近一轮）
                contextCache.put(userId, content + "\nAI: " + reply);
                log.info("用户[{}] AI回复: {}", userId, reply.substring(0, Math.min(reply.length(), 100)));
            });
    }

    public void clearContext(String userId) {
        contextCache.remove(userId);
        log.info("已清除用户[{}]的对话上下文", userId);
    }
}
