package com.example.demo.ai.service;

import com.example.demo.ai.data.ChatSession;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatSessionService {
    private final ChatHistoryCache chatHistoryCache;

    public ChatSessionService(ChatHistoryCache chatHistoryCache) {
        this.chatHistoryCache = chatHistoryCache;
    }

    /**
     * 获取所有聊天会话
     */
    public List<ChatSession> getAllSessions() {
        return chatHistoryCache.getChatSessions();
    }

    /**
     * 获取单个聊天会话
     */
    public ChatSession getSession(String chatId) {
        return chatHistoryCache.getChatSession(chatId);
    }
}
