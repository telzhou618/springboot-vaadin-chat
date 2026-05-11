package com.example.demo.ai.data;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

@Data
@AllArgsConstructor
public class ChatSession {
    private String chatId;           // 会话唯一ID
    private String title;            // 会话标题（首条用户消息）
    private Instant createdAt;       // 创建时间
}
