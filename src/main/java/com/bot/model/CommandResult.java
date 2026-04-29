package com.bot.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CommandResult {
    private boolean success;
    private String message;
    private Object data;
    private String type;

    public static CommandResult success(String message) {
        return CommandResult.builder().success(true).message(message).build();
    }

    public static CommandResult success(String message, Object data) {
        return CommandResult.builder().success(true).message(message).data(data).build();
    }

    public static CommandResult fail(String message) {
        return CommandResult.builder().success(false).message(message).build();
    }
}
