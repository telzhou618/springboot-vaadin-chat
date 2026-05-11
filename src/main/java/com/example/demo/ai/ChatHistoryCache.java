package com.example.demo.ai;

import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class ChatHistoryCache {
    private static final int MAX_MESSAGES_PER_CHAT = 20;
    private final Map<String, List<Message>> chatHistories = new ConcurrentHashMap<>();

    /**
     * 添加消息到指定chatId的历史记录
     */
    public void addMessage(String chatId, Message message) {
        chatHistories
                .computeIfAbsent(chatId, k -> new CopyOnWriteArrayList<>())
                .add(message);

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
}
