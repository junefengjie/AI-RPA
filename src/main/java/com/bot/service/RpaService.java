package com.bot.service;

import com.bot.config.RpaConfig;
import com.bot.model.CommandResult;
import com.bot.rpa.BrowserAutomation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RpaService {
    private final RpaConfig config;
    private final BrowserAutomation browserAutomation;

    public CommandResult executeTask(String taskType, String param) {
        if (!config.isEnabled()) {
            return CommandResult.fail("RPA功能未启用");
        }

        return switch (taskType.toLowerCase()) {
            case "screenshot" -> {
                try {
                    browserAutomation.takeScreenshot(param, "screenshot_" + System.currentTimeMillis() + ".png");
                    yield CommandResult.success("截图任务已执行");
                } catch (Exception e) {
                    log.error("截图失败", e);
                    yield CommandResult.fail("截图失败: " + e.getMessage());
                }
            }
            case "query" -> {
                try {
                    String result = browserAutomation.queryWebData(param, "");
                    yield CommandResult.success("查询完成", result);
                } catch (Exception e) {
                    log.error("查询失败", e);
                    yield CommandResult.fail("查询失败: " + e.getMessage());
                }
            }
            default -> CommandResult.fail("未知的RPA任务类型: " + taskType);
        };
    }
}
