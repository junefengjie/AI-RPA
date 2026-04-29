package com.bot.service;

import com.bot.client.WechatApiClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduledTaskService {
    private final WechatApiClient wechatApiClient;

    /**
     * 每日晨报推送（仅在有webhook key时生效）
     */
    @Scheduled(cron = "0 0 9 * * MON-FRI")
    public void morningReport() {
        String report = String.format(
            "## 早安晨报 🌅\n\n" +
            "- 日期：%s\n" +
            "- 状态：系统运行正常\n" +
            "- 提示：输入 /help 查看机器人命令\n",
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        );

        try {
            wechatApiClient.sendWebhookMessage(report);
            log.info("晨报推送完成");
        } catch (Exception e) {
            log.error("晨报推送失败", e);
        }
    }

    /**
     * 心跳检测：每5分钟检查一次AI服务状态（可扩展）
     */
    @Scheduled(fixedRate = 300_000)
    public void healthCheck() {
        log.debug("系统心跳检测: {}", LocalDateTime.now());
    }
}
