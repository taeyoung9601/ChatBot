package com.example.login.controller;

import com.example.login.dto.*;
import com.example.login.entity.ChatSession;
import com.example.login.entity.EmailVerification;
import com.example.login.entity.User;
import com.example.login.repository.ChatSessionRepository;
import com.example.login.repository.EmailVerificationRepository;
import com.example.login.repository.UserRepository;
import com.example.login.service.MailService;
import com.example.login.service.UserServiceImpl;
import com.example.login.util.CodeGenerator;
import com.example.login.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;



@Slf4j

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserServiceImpl userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MailService emailService;

    @Autowired
    private EmailVerificationRepository emailVerificationRepository;

    @Autowired
    private ChatSessionRepository chatSessionRepository;

    Map<String, Object> response = new HashMap<>();

    @PostMapping("/email/send")
    public ResponseEntity<Map<String, Object>> sendCode(@RequestBody SendEmailDTO sendEmailDTO) {

        String code = CodeGenerator.generateCode();
        EmailVerification verification = new EmailVerification ();
        verification.setEmail(sendEmailDTO.getEmail());
        verification.setCode(code);
        verification.setVerified(false);
        verification.setCreatedAt(new Date());

        emailVerificationRepository.save(verification);
        emailService.sendVerificationEmail(sendEmailDTO.getEmail(), code);

        response.put("status", "success");

        return ResponseEntity.ok(response);
    }// sendCode

    @PostMapping("/email/verify")
    public ResponseEntity<Map<String, String>> verifyCode(@RequestBody VerifyEmailDTO verifyEmailDTO) {
        Map<String, String> response = new HashMap<>();

        return emailVerificationRepository.findByEmail(verifyEmailDTO.getEmail())
                .map(verification -> {
                    if (verification.getCode().equals(verifyEmailDTO.getCode())) {
                        verification.setVerified(true);
                        emailVerificationRepository.save(verification);
                        response.put("status", "success");
                    } else {
                        response.put("status", "fail");
                    }
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    response.put("status", "fail");
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                });
    }// verifyCode

    @PostMapping("/auth/register")
    public ResponseEntity<String> register(@RequestBody ResiterDTO resiterDTO) {
        User user = userService.registerUser(resiterDTO);

        ChatSession chatSession = new ChatSession();
        chatSession.setTitle("new chat");
        chatSession.setStartedAt(new Date());
        chatSession.setEndedAt(new Date());
        chatSession.setUser(user);
        this.chatSessionRepository.save(chatSession);

        return ResponseEntity.ok("회원 가입 성공");
    }// register


    @PostMapping("/auth/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginDTO loginRequest) {
        User user = userService.loginUser(loginRequest.getEmail(), loginRequest.getUser_password());
        if (user != null) {
            TokenDTO tokenDTO = new TokenDTO();
            tokenDTO.setSub(user.getEmail());
            tokenDTO.setIat(System.currentTimeMillis() / 1000);
            tokenDTO.setExp((System.currentTimeMillis() + 1000 * 60 * 60) / 1000);
            tokenDTO.setIss("your-app-name");
            tokenDTO.setAud("your-app-client");
            tokenDTO.setUserName(user.getUserName());
//            tokenDTO.setRole();

            String token = JwtUtil.generateToken(tokenDTO);

            response.put("status", "success");
            response.put("token", token);
            response.put("message", "로그인 성공");

            log.info("로그인성공!");

            return ResponseEntity.ok(response);
        }
        response.put("status", "fail");
        response.put("message", "로그인 실패. 아이디 또는 비밀번호를 확인하세요.");

        return ResponseEntity.status(401).body(response);
    }// login


    @PutMapping("/user/findPassword")
    public ResponseEntity<Map<String, Object>> resetPassword(@RequestBody RestPasswordDTO restPasswordDTO, @AuthenticationPrincipal UserDetails userDetails){
        String email = userDetails.getUsername();
        boolean result = userService.resetPassword(email, restPasswordDTO);

        if(result){
            response.put("status", "success");
            response.put("message", "비밀번호 변경 완료");

            return ResponseEntity.ok(response);
        }
        response.put("status", "fail");
        response.put("message", "비밀번호 변경 실패: 현재 비밀번호가 일치하지 않거나 새로운 비밀번호가 이전과 동일합니다.");

        return ResponseEntity.status(401).body(response);
    }// resetPassword

    @PutMapping("/user/modify")
    public ResponseEntity<Map<String, Object>> updateUserInfo(@RequestBody UpdateUserDTO updateUserDTO, @AuthenticationPrincipal UserDetails userDetails){
        String email = userDetails.getUsername();

        boolean result = userService.updateUserInfo(email, updateUserDTO);

        if(result){
            response.put("status", "success");
            response.put("message", "회원정보 수정 완료");
            response.put("new_name", updateUserDTO.getNewName());

            return ResponseEntity.ok(response);
        }
        response.put("status", "fail");
        response.put("message", "회원정보 수정 실패");

        return ResponseEntity.status(401).body(response);
    }// updateUserInfo
}// end class
