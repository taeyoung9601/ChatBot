package com.example.login.repository;

import com.example.login.entity.ChatLog;
import com.example.login.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatLogRepository extends JpaRepository<ChatLog,Integer> {
    List<ChatLog> findBySessionIdOrderByCreatedAtAsc(Integer sessionId);
    List<ChatLog> findBySessionId(Integer sessionId);
}

