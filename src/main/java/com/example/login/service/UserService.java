package com.example.login.service;

import com.example.login.dto.ResiterDTO;
import com.example.login.dto.RestPasswordDTO;
import com.example.login.dto.UpdateUserDTO;
import com.example.login.entity.EmailVerification;
import com.example.login.entity.User;
import com.example.login.repository.EmailVerificationRepository;
import com.example.login.repository.UserRepository;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@NoArgsConstructor
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailVerificationRepository emailVerificationRepository;

    public User registerUser(ResiterDTO resiterDTO) {

        if (userRepository.existsByEmail(resiterDTO.getEmail())) {
            throw new IllegalStateException("이미 사용 중인 사용자 ID입니다.");
        }

        EmailVerification verification = emailVerificationRepository.findByEmail(resiterDTO.getEmail())
                .orElseThrow(() -> new IllegalStateException("이메일 인증이 필요합니다."));

        if (!verification.isVerified()) {
            throw new IllegalStateException("이메일 인증이 완료되지 않았습니다.");
        }

        User user = new User();
        user.setEmail(resiterDTO.getEmail());
        user.setUserPassword(passwordEncoder.encode(resiterDTO.getUser_password())); // 비밀번호 암호화
        user.setUserName(resiterDTO.getUser_name());
        return userRepository.save(user);

    }// registerUser


    public User loginUser(String email, String userPassword) {
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
              if (passwordEncoder.matches(userPassword, user.getUserPassword())) {
                    return user;
                }
        }
        return null;

    }// loginUser

    public boolean resetPassword(String email, RestPasswordDTO restPasswordDTO) {
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            if (!passwordEncoder.matches(restPasswordDTO.getCurrent_password(), user.getUserPassword())) {
                return false; // 현재 비밀번호 불일치
            }
            if (passwordEncoder.matches(restPasswordDTO.getNew_password(), user.getUserPassword())) {
                return false; // 새 비밀번호가 현재 비밀번호와 동일
            }
            String encodedPassword = passwordEncoder.encode(restPasswordDTO.getNew_password());
            user.setUserPassword(encodedPassword);
            userRepository.save(user);
            return true;
        }
        return false; // 유저 없음

    }// resetPassword

    public boolean updateUserInfo(String email, UpdateUserDTO updateUserDTO){
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            user.setUserName(updateUserDTO.getNewName());
            userRepository.save(user);
            return true;
        }
        return false; // 유저 없음

    }// updateUserInfo

}
