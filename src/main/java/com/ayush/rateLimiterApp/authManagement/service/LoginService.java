package com.ayush.rateLimiterApp.authManagement.service;

import com.ayush.rateLimiterApp.authManagement.dto.LoginRequestDto;
import com.ayush.rateLimiterApp.authManagement.dto.LoginResponseDto;
import com.ayush.rateLimiterApp.authManagement.exception.BadCredentialsException;
import com.ayush.rateLimiterApp.tenantManagement.entity.Users;
import com.ayush.rateLimiterApp.tenantManagement.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    public LoginService(UserRepository userRepository,
                        PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResponseDto login(LoginRequestDto loginRequestDto){

        String email = loginRequestDto.getEmail();
        String password = loginRequestDto.getPassword();

        Users user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Invalid Credentials"));

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        return null;

    }
}
