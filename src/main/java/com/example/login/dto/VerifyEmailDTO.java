package com.example.login.dto;

import lombok.Data;

@Data
public class VerifyEmailDTO {

    private String code;
    private String email;

}
