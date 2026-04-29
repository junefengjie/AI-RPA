package com.bot.rpa;

import com.bot.config.RpaConfig;
import com.microsoft.playwright.*;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.file.Paths;
import java.util.function.Function;

@Slf4j
@Component
@RequiredArgsConstructor
public class BrowserAutomation {
    private final RpaConfig config;

    private Playwright playwright;
    private Browser browser;

    @PostConstruct
    public void init() {
        if (!config.isEnabled()) {
            log.info("RPA功能已禁用");
            return;
        }
        try {
            playwright = Playwright.create();
            BrowserType.LaunchOptions options = new BrowserType.LaunchOptions()
                .setHeadless(config.isHeadless());

            browser = switch (config.getBrowserType()) {
                case "firefox" -> playwright.firefox().launch(options);
                case "webkit" -> playwright.webkit().launch(options);
                default -> playwright.chromium().launch(options);
            };
            log.info("RPA浏览器初始化完成: {}", config.getBrowserType());
        } catch (Exception e) {
            log.error("RPA初始化失败", e);
        }
    }

    @PreDestroy
    public void destroy() {
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }

    public <T> T execute(Function<Page, T> action) {
        if (browser == null) {
            throw new IllegalStateException("浏览器未初始化");
        }
        Page page = browser.newPage();
        page.setDefaultTimeout(config.getTimeout() * 1000L);
        try {
            return action.apply(page);
        } finally {
            page.close();
        }
    }

    public String queryWebData(String url, String query) {
        return execute(page -> {
            page.navigate(url);
            page.waitForLoadState(LoadState.NETWORKIDLE);
            String content = page.content();
            // 实际项目中，这里应解析HTML或执行JS提取所需数据
            log.info("页面内容长度: {}", content.length());
            return content.substring(0, Math.min(content.length(), 500));
        });
    }

    public void takeScreenshot(String url, String outputPath) {
        execute(page -> {
            page.navigate(url);
            page.waitForLoadState(LoadState.NETWORKIDLE);
            page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get(outputPath)).setFullPage(true));
            log.info("截图已保存: {}", outputPath);
            return null;
        });
    }
}
