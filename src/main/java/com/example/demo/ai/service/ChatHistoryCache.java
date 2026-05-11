package com.example.demo.ai.service;

import cn.hutool.core.util.StrUtil;
import com.example.demo.ai.data.ChatSession;
import com.example.demo.ai.data.Message;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

@Component
public class ChatHistoryCache {
    private static final int MAX_MESSAGES_PER_CHAT = 20;
    private final Map<String, List<Message>> chatHistories = new ConcurrentHashMap<>();
    private final Map<String, ChatSession> chatSessions = new ConcurrentHashMap<>();

    /**
     * 添加消息到指定chatId的历史记录
     */
    public void addMessage(String chatId, Message message) {
        chatHistories
                .computeIfAbsent(chatId, k -> new CopyOnWriteArrayList<>())
                .add(message);

        // 如果这是该会话的第一条用户消息，保存为会话标题
        if ("User".equals(message.getSender()) &&
                !chatSessions.containsKey(chatId)) {
            String title = StrUtil.maxLength(message.getContent(), 10);
            chatSessions.put(chatId, new ChatSession(chatId, title, Instant.now()));
        }

        // 保持只有最近20条消息
        List<Message> messages = chatHistories.get(chatId);
        if (messages.size() > MAX_MESSAGES_PER_CHAT) {
            messages.remove(0);
        }
    }

    /**
     * 获取指定chatId的最近limit条消息
     */
    public List<Message> getLastMessages(String chatId, int limit) {
        List<Message> allMessages = chatHistories.get(chatId);
        if (allMessages == null || allMessages.isEmpty()) {
            return Collections.emptyList();
        }

        int start = Math.max(0, allMessages.size() - limit);
        return new ArrayList<>(allMessages.subList(start, allMessages.size()));
    }

    /**
     * 获取指定chatId的所有消息
     */
    public List<Message> getAllMessages(String chatId) {
        List<Message> messages = chatHistories.get(chatId);
        return messages == null ? Collections.emptyList() : new ArrayList<>(messages);
    }

    /**
     * 清空指定chatId的所有消息
     */
    public void clearChat(String chatId) {
        chatHistories.remove(chatId);
    }

    /**
     * 获取所有会话列表（按创建时间倒序）
     */
    public List<ChatSession> getChatSessions() {
        return chatSessions.values().stream()
                .sorted((s1, s2) -> s2.getCreatedAt().compareTo(s1.getCreatedAt()))
                .collect(Collectors.toList());
    }

    /**
     * 获取指定chatId的会话信息
     */
    public ChatSession getChatSession(String chatId) {
        return chatSessions.get(chatId);
    }
}
