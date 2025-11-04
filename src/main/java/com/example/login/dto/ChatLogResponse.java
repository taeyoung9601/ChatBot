package com.example.login.dto;

import lombok.Data;

import java.util.Date;

@Data
public class ChatLogResponse {

    private String user_message;
    private String bot_response;
    private Date create_at;

}
