# AI 聊天应用

基于 Spring Boot + Vaadin + 通义千问的交互式 AI 聊天应用。 
![img.png](imgs/img.png)

## 功能特性

- 🤖 **AI 对话** - 集成阿里云通义千问 LLM，支持流式响应
- 💬 **多会话管理** - 支持创建多个独立聊天会话，自动保存聊天历史
- 📝 **消息记录** - 每个会话保存最近 20 条聊天记录，支持切换会话恢复历史
- 🛠️ **AI 工具调用** - AI 可自动调用天气查询等工具
- 🎨 **Vaadin UI** - 现代化响应式网页界面

## 技术栈

| 技术 | 版本 | 用途 |
|-----|------|------|
| Spring Boot | 3.5.14 | 后端框架 |
| Vaadin | 24.8.16 | UI 组件库 |
| Spring AI Alibaba | 1.1.2.2 | 通义千问集成 |
| Spring AI | 1.1.5 | AI 核心框架 |
| Lombok | - | 代码生成 |

## 快速开始

### 前置要求

- JDK 17+
- Maven 3.6+

### 环境配置

在运行前设置通义千问 API Key：

在 `src/main/resources/application.yml` 中修改：

```yaml
spring:
  ai:
    dashscope:
      api-key: your-api-key-here
```

### 启动应用

```bash
cd springboot-vaadin-chat
mvn spring-boot:run
```

打开浏览器访问：http://localhost:8080

## 项目结构

```
src/main/java/com/example/demo/ai/
├── VaadinChatApplication.java       # Spring Boot 主程序
├── ChatBotView.java                 # 聊天界面（Vaadin View）
├── MainLayout.java                  # 应用布局
├── data/
│   ├── Message.java                 # 消息数据模型
│   └── ChatSession.java             # 会话数据模型
├── service/
│   ├── ChatService.java             # AI 聊天服务
│   ├── ChatHistoryCache.java        # 聊天记录缓存
│   └── ChatSessionService.java      # 会话管理服务
└── tools/
    └── WeatherTools.java            # AI 工具示例
```

## 核心功能说明

### 1. 新建会话
点击左侧"新建会话"按钮，创建新的 chatId，进入空聊天页面。

### 2. 发送消息
在底部输入框输入问题，AI 会流式返回答案，支持 Markdown 格式。

### 3. 会话切换
- 左侧会话列表显示所有历史会话（按创建时间倒序）
- 会话标题为首条消息内容（截断至 10 字符）
- 点击会话链接切换，自动加载该会话的聊天记录

### 4. 聊天记忆
- 每个会话最多保存 20 条消息
- AI 能够理解对话上下文并进行连贯回复
- 刷新页面或切换会话后，消息记录持久保存

## License

MIT
