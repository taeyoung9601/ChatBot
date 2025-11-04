package com.example.login.dto;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.util.Date;

@Data
public class ResiterDTO {
    private String email;
    private String user_password;
    private String user_name;
}// ResiterDTO
