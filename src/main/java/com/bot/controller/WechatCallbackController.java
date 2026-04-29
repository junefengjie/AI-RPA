package com.bot.controller;

import com.bot.config.WechatConfig;
import com.bot.model.WechatMessage;
import com.bot.service.MessageService;
import com.bot.util.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.impl.WxCpServiceImpl;
import me.chanjar.weixin.cp.bean.message.WxCpXmlMessage;
import me.chanjar.weixin.cp.config.impl.WxCpDefaultConfigImpl;
import me.chanjar.weixin.cp.util.crypto.WxCpCryptUtil;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/wechat")
@RequiredArgsConstructor
public class WechatCallbackController {
    private final WechatConfig config;
    private final MessageService messageService;

    @GetMapping(produces = MediaType.TEXT_PLAIN_VALUE)
    public String verify(
            @RequestParam("msg_signature") String msgSignature,
            @RequestParam String timestamp,
            @RequestParam String nonce,
            @RequestParam("echostr") String echoStr) {

        log.info("收到企业微信验证请求");
        try {
            WxCpDefaultConfigImpl wxConfig = new WxCpDefaultConfigImpl();
            wxConfig.setCorpId(config.getCorpId());
            wxConfig.setToken(config.getToken());
            wxConfig.setAesKey(config.getEncodingAesKey());

            WxCpServiceImpl wxCpService = new WxCpServiceImpl();
            wxCpService.setWxCpConfigStorage(wxConfig);

            String decrypted = wxCpService.getMessageCryptService().decrypt(echoStr);
            log.info("验证成功");
            return decrypted;
        } catch (WxErrorException e) {
            log.error("验证失败", e);
            return "fail";
        }
    }

    @PostMapping(consumes = MediaType.TEXT_XML_VALUE, produces = MediaType.TEXT_XML_VALUE)
    public String receiveMessage(
            @RequestParam("msg_signature") String msgSignature,
            @RequestParam String timestamp,
            @RequestParam String nonce,
            @RequestBody String requestBody) {

        log.debug("收到消息回调: {}", requestBody);
        try {
            WxCpDefaultConfigImpl wxConfig = new WxCpDefaultConfigImpl();
            wxConfig.setCorpId(config.getCorpId());
            wxConfig.setToken(config.getToken());
            wxConfig.setAesKey(config.getEncodingAesKey());

            WxCpCryptUtil cryptUtil = new WxCpCryptUtil(wxConfig);
            String decrypted = cryptUtil.decrypt(msgSignature, timestamp, nonce, requestBody);

            WxCpXmlMessage xmlMessage = WxCpXmlMessage.fromXml(decrypted);

            WechatMessage message = new WechatMessage();
            message.setToUserName(xmlMessage.getToUserName());
            message.setFromUserName(xmlMessage.getFromUserName());
            message.setCreateTime(xmlMessage.getCreateTime());
            message.setMsgType(xmlMessage.getMsgType());
            message.setContent(xmlMessage.getContent());
            message.setMsgId(xmlMessage.getMsgId());
            message.setEvent(xmlMessage.getEvent());
            message.setEventKey(xmlMessage.getEventKey());

            // 异步处理消息，避免阻塞回调
            new Thread(() -> messageService.handleMessage(message)).start();

            return "success";
        } catch (Exception e) {
            log.error("处理消息回调失败", e);
            return "fail";
        }
    }

    @PostMapping("/webhook")
    public String receiveWebhook(@RequestBody Map<String, Object> payload) {
        log.info("收到Webhook消息: {}", payload);
        return "ok";
    }
}
