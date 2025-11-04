package com.example.login.dto;

import lombok.Data;

import java.util.Date;

@Data
public class ChatSessionListResponse {
    private Integer session_id;
    private String title;
    private Date ended_at;
}
