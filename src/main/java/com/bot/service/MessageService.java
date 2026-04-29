package com.bot.service;

import com.bot.client.WechatApiClient;
import com.bot.model.CommandResult;
import com.bot.model.WechatMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageService {
    private final WechatApiClient wechatApiClient;
    private final AiService aiService;
    private final RpaService rpaService;

    public void handleMessage(WechatMessage message) {
        String userId = message.getFromUserName();
        String content = message.getContent();

        log.info("收到消息 from=[{}] type=[{}] content=[{}]", userId, message.getMsgType(), content);

        if (content == null || content.isBlank()) {
            sendReply(userId, "收到您的消息，但内容为空。");
            return;
        }

        // 检查是否为命令
        if (content.startsWith("/")) {
            handleCommand(userId, content);
            return;
        }

        // 普通消息走AI处理
        aiService.processMessage(userId, content)
            .subscribeOn(Schedulers.boundedElastic())
            .subscribe(reply -> sendReply(userId, reply));
    }

    private void handleCommand(String userId, String command) {
        String[] parts = command.trim().substring(1).split(" ", 2);
        String cmd = parts[0].toLowerCase();
        String arg = parts.length > 1 ? parts[1] : "";

        String reply = switch (cmd) {
            case "help", "h" -> getHelpText();
            case "clear" -> {
                aiService.clearContext(userId);
                yield "已清除对话上下文，我们可以开始新的话题了。";
            }
            case "time" -> "当前时间：" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            case "rpa" -> {
                String[] rpaParts = arg.split(" ", 2);
                if (rpaParts.length < 2) {
                    yield "用法: /rpa <任务类型> <参数>，例如 /rpa screenshot https://example.com";
                }
                CommandResult result = rpaService.executeTask(rpaParts[0], rpaParts[1]);
                yield result.isSuccess() ? "RPA执行结果:\n" + result.getMessage()
                                         : "RPA执行失败: " + result.getMessage();
            }
            default -> "未知命令: /" + cmd + "\n输入 /help 查看可用命令。";
        };

        sendReply(userId, reply);
    }

    private void sendReply(String userId, String content) {
        try {
            wechatApiClient.sendTextMessage(userId, content);
        } catch (Exception e) {
            log.error("回复消息失败 to=[{}]", userId, e);
        }
    }

    private String getHelpText() {
        return """
            🤖 智能客服机器人命令列表

            /help    - 显示此帮助信息
            /clear   - 清除对话上下文
            /time    - 查看当前时间
            /rpa <type> <param> - 执行RPA自动化任务

            直接发送消息即可与AI对话。
            """;
    }
}
