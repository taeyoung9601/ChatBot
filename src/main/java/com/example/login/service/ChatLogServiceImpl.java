package com.example.login.service;

import com.example.login.dto.ChatDTO;
import com.example.login.dto.ChatResponse;
import com.example.login.entity.ChatLog;
import com.example.login.entity.ChatSession;
import com.example.login.repository.ChatLogRepository;
import com.example.login.repository.ChatSessionRepository;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Slf4j
@NoArgsConstructor

@Service
public class ChatLogServiceImpl implements ChatLogService {

    @Autowired
    ChatLogRepository chatLogRepository;
    @Autowired
    ChatSessionRepository chatSessionRepository;

    @Override
    public ChatResponse executeRag(ChatDTO dto, String email) {

        ChatSession chatSession;

        if (email == null) {
            // 비회원: 0번 세션 가져오기
            chatSession = chatSessionRepository.findById(0)
                    .orElseThrow(() -> new IllegalArgumentException("비회원용 기본 세션이 없습니다."));
        } else {
            // 회원: 세션 소유권 검증
            chatSession = chatSessionRepository.findById(dto.getSession_id())
                    .orElseThrow(() -> new IllegalArgumentException("세션을 찾을 수 없습니다."));

            if (!Objects.equals(chatSession.getUser().getEmail(), email)) {
                throw new SecurityException("세션에 대한 권한이 없습니다.");
            }
        }

        String[] command = {"python", "main.py", dto.getChat()};
        String response = "";

        try {
            long startTime = System.currentTimeMillis();

            ProcessBuilder builder = new ProcessBuilder(command);
            builder.redirectErrorStream(true);

            Process process = builder.start();

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), "UTF-8")
            );

            String line;
            while ((line = reader.readLine()) != null) {
                response = line;
            }

            long endTime = System.currentTimeMillis();
            int responseTime = (int) (endTime - startTime);

            // 회원인 경우에만 채팅내역 저장
            if (email != null) {
                ChatLog chatLog = new ChatLog();
                chatLog.setUserMessage(dto.getChat());
                chatLog.setBotResponse(response);
                chatLog.setSession(chatSession);
                chatLog.setCreatedAt(new Date());
                chatLog.setResponse_time(responseTime);

                this.chatLogRepository.save(chatLog);

                chatSession.setEndedAt(new Date());
                this.chatSessionRepository.save(chatSession);
            }

        } catch (Exception e) {
            e.printStackTrace();
            response = "에러 발생: " + e.getMessage();
        }

        ChatResponse chatResponse = new ChatResponse();
        chatResponse.setMessage(response);

        return chatResponse;
    }


}
