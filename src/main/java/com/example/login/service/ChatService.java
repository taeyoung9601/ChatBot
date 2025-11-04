package com.example.login.service;

import com.example.login.dto.*;
import com.example.login.entity.ChatLog;
import com.example.login.entity.ChatSession;

import java.util.List;

public interface ChatService {
    public abstract CreateSessionDTO createChatSession(CreateSessionRequest request, String email);
    public abstract UpdateTitleDTO updateTitle(UpdateTitleRequest request, Integer sessionId, String email);
    public abstract List<ChatLogResponse> readChatLog(Integer sessionId, String email);
    public abstract List<ChatSessionListResponse> getUserChatSessions(String email);
    public abstract DeleteSessionDTO deleteChatSession(Integer sessionId, String email);
}
