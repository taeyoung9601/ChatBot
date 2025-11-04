package com.example.login.dto;


import lombok.Data;

@Data
public class TokenDTO {
    private String sub;         // subject (예: userId)
    private Long iat;           // issued at (발급 시각, epoch seconds)
    private Long exp;           // expiration (만료 시각, epoch seconds)
    private String iss;         // issuer (발급자)
    private String aud;         // audience (대상자)
    private String userName;    // 사용자 이름
//    private String role;        // 권한
}
