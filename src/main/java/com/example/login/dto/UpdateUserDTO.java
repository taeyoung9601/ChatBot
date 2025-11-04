package com.example.login.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@NoArgsConstructor

@Data
public class UpdateUserDTO {
    private String newName;
}
