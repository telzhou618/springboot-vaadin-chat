package com.example.demo.ai.service;


import com.example.demo.ai.tools.WeatherTools;
import com.example.demo.ai.data.Message;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.Instant;
import java.util.List;

@Service
public class ChatService {

    private final ChatClient chatClient;
    private final ChatHistoryCache chatHistoryCache;

    public ChatService(ChatClient.Builder chatClientBuilder,
                       WeatherTools weatherTools,
                       ChatMemory chatMemory,
                       ChatHistoryCache chatHistoryCache) {

        this.chatHistoryCache = chatHistoryCache;

        // Build the chat client
        chatClient = chatClientBuilder.defaultSystem("""
                        你是一个专业、友好的 AI 助手。
                        请根据上下文回答用户问题。
                        如果不确定，请诚实说明。
                        """)
                // 启用聊天记忆
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory)
                                .build(),
                        new SimpleLoggerAdvisor()
                )
                .defaultTools(weatherTools)
                .build();
    }

    public Flux<String> chatStream(String userInput, String chatId) {
        // 保存用户消息到缓存
        chatHistoryCache.addMessage(chatId, new Message("User", userInput, Instant.now()));

        // 用于收集完整响应
        StringBuilder fullResponse = new StringBuilder();

        return chatClient.prompt()
                .advisors(advisorSpec ->
                        advisorSpec.param(ChatMemory.CONVERSATION_ID, chatId)
                )
                .user(userInput)
                .stream()
                .content()
                .doOnNext(fullResponse::append)
                .doOnComplete(() -> {
                    // 在完整响应获取后保存到缓存
                    chatHistoryCache.addMessage(chatId, new Message("Bot", fullResponse.toString(), Instant.now()));
                });
    }

    /**
     * 获取指定chatId的最近20条聊天记录
     */
    public List<Message> getHistoryMessages(String chatId) {
        return chatHistoryCache.getLastMessages(chatId, 20);
    }
}