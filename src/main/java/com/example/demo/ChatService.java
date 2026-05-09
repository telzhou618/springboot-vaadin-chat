package com.example.demo;


import com.example.demo.tools.WeatherTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class ChatService {

    private final ChatClient chatClient;

    public ChatService(ChatClient.Builder chatClientBuilder,
                       WeatherTools weatherTools,
                       ChatMemory chatMemory) {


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
        return chatClient.prompt()
                .advisors(advisorSpec ->
                        advisorSpec.param(ChatMemory.CONVERSATION_ID, chatId)
                )
                .user(userInput)
                .stream()
                .content();
    }
}