package com.bot.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "bot.rpa")
public class RpaConfig {
    private boolean enabled = true;
    private boolean headless = true;
    private int timeout = 30;
    private String browserType = "chromium";
}
