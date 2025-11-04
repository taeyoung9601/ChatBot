package com.example.login.service;

import com.example.login.dto.ChatDTO;
import com.example.login.dto.ChatResponse;
import com.example.login.entity.ChatLog;

import java.util.List;

public interface ChatLogService {
    public abstract ChatResponse executeRag(ChatDTO dto, String email);
}
