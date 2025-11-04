package com.example.login.repository;

import com.example.login.entity.ChatLog;
import com.example.login.entity.ChatSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatSessionRepository extends JpaRepository<ChatSession, Integer> {
    public abstract List<ChatSession> findByUser_Email(String email);
}
