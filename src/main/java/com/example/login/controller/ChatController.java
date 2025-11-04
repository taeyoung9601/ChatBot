package com.example.login.controller;

import com.example.login.dto.*;
import com.example.login.entity.ChatLog;
import com.example.login.entity.ChatSession;
import com.example.login.service.ChatLogService;
import com.example.login.service.ChatService;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;


@Slf4j
@NoArgsConstructor

@RestController
@RequestMapping("/api")
public class ChatController {

    @Autowired private ChatService chatService;
    @Autowired private ChatLogService chatLogService;

    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatDTO dto, @AuthenticationPrincipal UserDetails userDetails) {
        log.debug("chat() invoked.");
        log.debug("dto: {}", dto);
        String email = (userDetails != null) ? userDetails.getUsername() : null;
        return chatLogService.executeRag(dto, email);
    }// chat

    @PostMapping("/session/create")
    public CreateSessionDTO create(@RequestBody CreateSessionRequest request, @AuthenticationPrincipal UserDetails userDetails) {
        log.debug("create() invoked.");
        String email = userDetails.getUsername();
        log.info("email:{}", email);
        return chatService.createChatSession(request, email);
    }// create

    @PutMapping("/session/{session_id}")
    public UpdateTitleDTO update(@RequestBody UpdateTitleRequest request, @PathVariable("session_id") Integer sessionId, @AuthenticationPrincipal UserDetails userDetails) {
        log.debug("update() invoked.");
        log.debug("title: {}", request);
        String email = userDetails.getUsername();
        log.debug("email: {}", email);
        return chatService.updateTitle(request, sessionId, email);
    }// update

    @GetMapping("/session/{session_id}")
    public List<ChatLogResponse> read(@PathVariable("session_id") Integer sessionId, @AuthenticationPrincipal UserDetails userDetails) {
        log.debug("read() invoked.");
        log.debug("sessionId: {}", sessionId);
        String email = userDetails.getUsername();
        log.debug("email: {}", email);
        return chatService.readChatLog(sessionId, email);
    }// read

    @PostMapping("/session/list")
    public List<ChatSessionListResponse> list(@AuthenticationPrincipal UserDetails userDetails){
        log.debug("list() invoked.");
        String email = userDetails.getUsername();
        log.debug("email: {}", email);
        return chatService.getUserChatSessions(email);
    }// list

    @DeleteMapping("/session/{session_id}")
    public DeleteSessionDTO delete(@PathVariable("session_id") Integer sessionId, @AuthenticationPrincipal UserDetails userDetails){
        log.debug("delete() invoked.");
        log.debug("sessionId: {}", sessionId);
        String email = userDetails.getUsername();
        log.debug("email: {}", email);
        return chatService.deleteChatSession(sessionId, email);
    }// delete

}// end class
