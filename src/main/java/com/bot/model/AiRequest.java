package com.bot.model;

import lombok.Data;
import java.util.List;

@Data
public class AiRequest {
    private String model;
    private List<AiMessage> messages;
    private Integer maxTokens;
    private Double temperature;

    @Data
    public static class AiMessage {
        private String role;
        private String content;

        public AiMessage(String role, String content) {
            this.role = role;
            this.content = content;
        }
    }
}
