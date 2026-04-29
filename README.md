# AI + RPA + 企业微信 智能客服机器人

基于 Spring Boot + Java 17 构建的企业微信智能客服机器人，集成大语言模型(AI)与浏览器自动化(RPA)能力。

## 技术栈

| 组件 | 技术 |
|------|------|
| 框架 | Spring Boot 3.2 |
| AI 接口 | OpenAI API 兼容接口 |
| RPA | Microsoft Playwright |
| 企业微信 | weixin-java-cp SDK |
| HTTP 客户端 | WebFlux WebClient |
| 构建工具 | Maven |

## 项目结构

```
src/main/java/com/bot/
├── WechatBotApplication.java      # 主入口
├── config/                        # 配置类
│   ├── AiConfig.java
│   ├── RpaConfig.java
│   ├── WechatConfig.java
│   └── WebClientConfig.java
├── client/                        # 外部API客户端
│   ├── OpenAiClient.java          # AI对话客户端
│   └── WechatApiClient.java       # 企业微信API客户端
├── controller/                    # Web控制器
│   └── WechatCallbackController.java # 企业微信消息回调
├── model/                         # 数据模型
│   ├── AiRequest.java
│   ├── AiResponse.java
│   ├── CommandResult.java
│   └── WechatMessage.java
├── rpa/                           # RPA自动化
│   └── BrowserAutomation.java     # Playwright浏览器自动化
├── service/                       # 业务服务
│   ├── AiService.java             # AI对话服务
│   ├── MessageService.java        # 消息路由处理
│   └── RpaService.java            # RPA任务执行
└── util/                          # 工具类
    └── JsonUtil.java
```

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.8+
- 企业微信应用（CorpID, AgentID, Secret, Token, EncodingAESKey）
- AI API Key（OpenAI 或兼容接口）

### 2. 配置环境变量

复制 `.env.example` 为 `.env` 并填写实际值：

```bash
cp .env.example .env
```

或在启动时传入：

```bash
mvn spring-boot:run \
  -Dspring-boot.run.jvmArguments="
    -DWECHAT_CORP_ID=your_corp_id
    -DWECHAT_AGENT_ID=your_agent_id
    -DWECHAT_SECRET=your_secret
    -DWECHAT_TOKEN=your_token
    -DWECHAT_ENCODING_AES_KEY=your_aes_key
    -DAI_API_KEY=your_ai_key
    -DAI_BASE_URL=https://api.openai.com/v1
  "
```

### 3. 构建与运行

```bash
# 编译
mvn clean package -DskipTests

# 运行
java -jar target/ai-rpa-wechat-bot-1.0.0.jar
```

### 4. 企业微信回调配置

在企业微信管理后台：
1. 应用管理 → 选择应用 → 接收消息 → 设置API
2. URL: `http://你的服务器地址:8000/wechat`
3. Token: 与 `.env` 中 `WECHAT_TOKEN` 一致
4. EncodingAESKey: 随机生成或自定义，与 `.env` 一致

## 功能特性

### AI 智能对话
- 支持上下文记忆（单实例内存缓存，生产建议接入Redis）
- 可配置系统提示词（System Prompt）
- 支持流式响应（可扩展）

### RPA 自动化
- 基于 Playwright 的浏览器自动化
- 支持网页截图、数据采集
- 通过命令 `/rpa <任务> <参数>` 触发

### 内置命令
| 命令 | 说明 |
|------|------|
| `/help` | 显示帮助 |
| `/clear` | 清除对话上下文 |
| `/time` | 查看当前时间 |
| `/rpa screenshot <url>` | 网页截图 |
| `/rpa query <url>` | 查询网页内容 |

## 扩展开发

### 添加新的命令处理器

在 `MessageService.handleCommand()` 中添加新的 `case` 分支：

```java
case "custom" -> {
    // 你的业务逻辑
    yield "自定义命令执行结果";
}
```

### 添加新的RPA任务

在 `RpaService.executeTask()` 中添加新的任务类型。

### 替换AI模型

修改 `AI_BASE_URL` 和 `AI_MODEL` 即可对接任意兼容OpenAI API格式的模型（如 Azure、通义千问、智谱等）。

## 生产部署建议

1. **会话持久化**：将 `AiService` 中的 `contextCache` 替换为 Redis
2. **消息队列**：接入 RabbitMQ/Kafka 处理高并发消息
3. **限流熔断**：为 AI API 和 企业微信 API 添加 resilience4j 限流
4. **监控**：接入 Spring Boot Actuator + Prometheus
5. **日志**：使用 ELK 或 Loki 收集日志

## 许可证

MIT
