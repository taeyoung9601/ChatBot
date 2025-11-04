package com.example.login.util;

import java.util.Random;

public class CodeGenerator {

    public static String generateCode() {

        Random random = new Random();
        int code = random.nextInt(10000); // 4자리 숫자
        return String.format("%04d", code);

    }// generateCode

}// end class