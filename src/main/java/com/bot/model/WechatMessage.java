package com.bot.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class WechatMessage {
    private String toUserName;
    private String fromUserName;
    private Long createTime;
    private String msgType;
    private String content;
    private Long msgId;
    private String event;
    private String eventKey;
    private String mediaId;
    private String picUrl;
    private String format;
    private String recognition;
    private String thumbMediaId;
    private Double locationX;
    private Double locationY;
    private Integer scale;
    private String label;
    private String title;
    private String description;
    private String url;
}
