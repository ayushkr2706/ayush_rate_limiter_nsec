package com.ayush.rateLimiterApp.authManagement.controller;

import com.ayush.rateLimiterApp.authManagement.dto.LoginRequestDto;
import com.ayush.rateLimiterApp.authManagement.dto.LoginResponseDto;
import com.ayush.rateLimiterApp.authManagement.service.LoginService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/login")
public class UserLoginController {

    private final LoginService loginService;

    public UserLoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(
            @Valid @RequestBody LoginRequestDto loginRequestDto) {

        LoginResponseDto response =
                loginService.login(loginRequestDto);

        return ResponseEntity.ok(response);
    }
}
