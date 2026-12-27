package com.ayush.rateLimiterApp.security;

import com.ayush.rateLimiterApp.authManagement.service.JwtService;
import com.ayush.rateLimiterApp.tenantManagement.entity.Users;
import com.ayush.rateLimiterApp.tenantManagement.enums.UserStatus;
import com.ayush.rateLimiterApp.tenantManagement.exception.UserNotFoundException;
import com.ayush.rateLimiterApp.tenantManagement.repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtService jwtService,
                                   UserRepository userRepository){

        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
                                    throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        String token = "";

        if (SecurityContextHolder.getContext().getAuthentication() == null) {

            if(authHeader != null) {

                if (!authHeader.startsWith("Bearer ") || authHeader.length() == 7) {
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                            "Invalid Authorization header");
                    return;
                }

                token = authHeader.substring(7);

                try {
                    Claims claims = jwtService.parseToken(token);

                    String userId = claims.getSubject();

                    UUID userUUID = UUID.fromString(userId);

                    Optional<Users> optionalUser = userRepository.findById(userUUID);

                    if (optionalUser.isEmpty()) {
                        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired token");
                        return;
                    }

                    Users user = optionalUser.get();

                    if (user.getStatus() != UserStatus.ACTIVE) {
                        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Account is inactive");
                        return;
                    }


                    SecurityContext context = SecurityContextHolder.getContext();
                    Authentication authentication = new UsernamePasswordAuthenticationToken(
                            user,
                            null,
                            Collections.emptyList()
                    );

                    context.setAuthentication(authentication);
                } catch (JwtException | IllegalArgumentException exception) {
                    SecurityContextHolder.clearContext();
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired token");
                    return;
                }
            }

        }

        filterChain.doFilter(request, response);
    }
}
