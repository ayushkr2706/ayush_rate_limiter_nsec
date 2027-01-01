package com.ayush.rateLimiterApp.authManagement.service;

import com.ayush.rateLimiterApp.authManagement.CustomUserDetails;
import com.ayush.rateLimiterApp.authManagement.dto.LoginRequestDto;
import com.ayush.rateLimiterApp.authManagement.dto.LoginResponseDto;
import com.ayush.rateLimiterApp.authManagement.exception.BadCredentialsException;
import com.ayush.rateLimiterApp.tenantManagement.enums.UserStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class LoginService {

   private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    public LoginService(AuthenticationManager authenticationManager,
                        JwtService jwtService){

        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public LoginResponseDto login(LoginRequestDto loginRequestDto){

        String email = loginRequestDto.getEmail().trim().toLowerCase(Locale.ROOT);
        String password = loginRequestDto.getPassword();

        try{
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password)
            );

            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

            if(userDetails == null){
                throw new BadCredentialsException("Invalid Username or Password");
            }

            if(userDetails.getUser().getStatus() != UserStatus.ACTIVE){
                throw new BadCredentialsException("Invalid Username or Password");
            }

            String token = jwtService.generateToken(userDetails.getUser());


            LoginResponseDto loginResponseDto = new LoginResponseDto();

            loginResponseDto.setAccessToken(token);
            loginResponseDto.setExpiresIn(jwtService.getExpirationMs()/1000);
            loginResponseDto.setTokenType("Bearer");

            return loginResponseDto;

        }   catch(AuthenticationException ex){
            throw new BadCredentialsException("Invalid Username or Password");
        }

    }
}
