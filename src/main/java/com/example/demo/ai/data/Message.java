package com.example.demo.ai.data;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

@Data
@AllArgsConstructor
public class Message {
    private String sender;      // "User" 或 "Bot"
    private String content;
    private Instant timestamp;
}
