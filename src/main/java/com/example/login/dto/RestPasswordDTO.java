package com.example.login.dto;

import lombok.Data;

@Data
public class RestPasswordDTO {
    private String current_password;
    private String new_password;
}
