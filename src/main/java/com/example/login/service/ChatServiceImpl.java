package com.example.login.service;

import com.example.login.dto.*;
import com.example.login.entity.ChatLog;
import com.example.login.entity.ChatSession;
import com.example.login.entity.User;
import com.example.login.repository.ChatLogRepository;
import com.example.login.repository.ChatSessionRepository;
import com.example.login.repository.UserRepository;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@NoArgsConstructor

@Service
public class ChatServiceImpl implements ChatService{

    @Autowired
    ChatSessionRepository chatSessionRepository;
    @Autowired
    ChatLogRepository chatLogRepository;
    @Autowired
    UserRepository userRepository;

    @Override
    public CreateSessionDTO createChatSession(CreateSessionRequest request, String email) {

        ChatSession chatSession = new ChatSession();
        chatSession.setTitle(request.getTitle());
        chatSession.setStartedAt(new Date());
        chatSession.setEndedAt(new Date());
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
        chatSession.setUser(user);
        this.chatSessionRepository.save(chatSession);

        CreateSessionDTO createSessionDTO = new CreateSessionDTO();
        createSessionDTO.setSession_id(chatSession.getId());
        createSessionDTO.setTitle(request.getTitle());

        return createSessionDTO;
    }// createChatSession

    @Override
    public UpdateTitleDTO updateTitle(UpdateTitleRequest request, Integer sessionId, String email) {

        try {
            ChatSession chatSession = chatSessionRepository.findById(sessionId)
                    .orElseThrow(() -> new IllegalArgumentException("세션을 찾을 수 없습니다."));

            if (!Objects.equals(chatSession.getUser().getEmail(), email)) {
                throw new SecurityException("세션에 대한 권한이 없습니다.");
            }

                chatSession.setTitle(request.getUpdate_title());
                chatSession.setEndedAt(new Date());
                this.chatSessionRepository.save(chatSession);

                UpdateTitleDTO updateTitleDTO = new UpdateTitleDTO();
                updateTitleDTO.setTitle(request.getUpdate_title());
                updateTitleDTO.setSession_id(sessionId);

                return updateTitleDTO;
        } catch (Exception e) {
            throw new RuntimeException("세션 제목 업데이트 중 오류가 발생했습니다.", e);
        }

    }// updateTitle
    // 업데이트 후 리스트를 다시 뿌려줘야하는것인지
    // 생성도 마찬가지!

    @Override
    public List<ChatLogResponse> readChatLog(Integer sessionId, String email) {

        ChatSession chatSession = chatSessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("세션을 찾을 수 없습니다."));

        if (!Objects.equals(chatSession.getUser().getEmail(), email)) {
            throw new SecurityException("세션에 대한 권한이 없습니다.");
        }

        List<ChatLog> findChatLogs = chatLogRepository.findBySessionId(sessionId);

        List<ChatLogResponse> responseList = new ArrayList<>();
        for (ChatLog chatLog : findChatLogs) {
            ChatLogResponse response = new ChatLogResponse();
            response.setUser_message(chatLog.getUserMessage());
            response.setBot_response(chatLog.getBotResponse());
            response.setCreate_at(chatLog.getCreatedAt());

            responseList.add(response);
        }

        return responseList;
    }

    @Override
    public List<ChatSessionListResponse> getUserChatSessions(String email) {

        List<ChatSession> findChatSessions = this.chatSessionRepository.findByUser_Email(email);

        List<ChatSessionListResponse> responseList = new ArrayList<>();
        for(ChatSession chatSession : findChatSessions){
            ChatSessionListResponse response = new ChatSessionListResponse();
            response.setSession_id(chatSession.getId());
            response.setTitle(chatSession.getTitle());
            response.setEnded_at(chatSession.getEndedAt());

            responseList.add(response);
        }

        return responseList;
    }// getUserChatSessions

    @Override
    public DeleteSessionDTO deleteChatSession(Integer sessionId, String email) {

        try {
            ChatSession chatSession = chatSessionRepository.findById(sessionId)
                    .orElseThrow(() -> new IllegalArgumentException("세션을 찾을 수 없습니다."));

            if (!Objects.equals(chatSession.getUser().getEmail(), email)) {
                throw new SecurityException("세션에 대한 권한이 없습니다.");
            }
            chatSessionRepository.deleteById(sessionId);

            DeleteSessionDTO response = new DeleteSessionDTO();
            response.setSession_id(sessionId);
            return response;
        } catch (Exception e) {
            throw new RuntimeException("세션 삭제 중 오류가 발생했습니다.", e);
        }
    }// deleteChatSession




}// end class
