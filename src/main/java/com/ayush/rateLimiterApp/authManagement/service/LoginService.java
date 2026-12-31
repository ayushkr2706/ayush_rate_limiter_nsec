//package com.ayush.rateLimiterApp.authManagement.service;
//
//import com.ayush.rateLimiterApp.authManagement.dto.LoginRequestDto;
//import com.ayush.rateLimiterApp.authManagement.dto.LoginResponseDto;
//import com.ayush.rateLimiterApp.authManagement.exception.BadCredentialsException;
//import com.ayush.rateLimiterApp.tenantManagement.entity.Users;
//import com.ayush.rateLimiterApp.tenantManagement.enums.UserStatus;
//import com.ayush.rateLimiterApp.tenantManagement.repository.UserRepository;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//
//import java.util.Locale;
//
//@Service
//public class LoginService {
//
//    private final UserRepository userRepository;
//
//    private final PasswordEncoder passwordEncoder;
//
//    private final JwtService jwtService;
//
//    public LoginService(UserRepository userRepository,
//                        PasswordEncoder passwordEncoder,
//                        JwtService jwtService){
//
//        this.userRepository = userRepository;
//        this.passwordEncoder = passwordEncoder;
//        this.jwtService = jwtService;
//    }
//
//    public LoginResponseDto login(LoginRequestDto loginRequestDto){
//
//        String email = loginRequestDto.getEmail().trim().toLowerCase(Locale.ROOT);
//        String password = loginRequestDto.getPassword();
//
//        Users user = userRepository.findByEmail(email)
//                .orElseThrow(() -> new BadCredentialsException("Invalid Credentials"));
//
//        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
//            throw new BadCredentialsException("Invalid email or password");
//        }
//
//        if (user.getStatus() != UserStatus.ACTIVE) {
//            throw new BadCredentialsException("Account is not active");
//        }
//
//        String token = jwtService.generateToken(user);
//
//        LoginResponseDto loginResponseDto = new LoginResponseDto();
//
//        loginResponseDto.setAccessToken(token);
//        loginResponseDto.setExpiresIn(jwtService.getExpirationMs()/1000);
//        loginResponseDto.setTokenType("Bearer");
//
//        return loginResponseDto;
//    }
//}
