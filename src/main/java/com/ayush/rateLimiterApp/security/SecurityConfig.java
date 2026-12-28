package com.ayush.rateLimiterApp.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter){
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    //Put the returned SecurityFilterChain object in the Spring IOC container.
    @Bean
    public SecurityFilterChain createFilterChain(HttpSecurity httpSecurity) throws Exception{

        //Disable the CSRF (Cross-Site Request Forgery)
        httpSecurity
                .csrf(csrf -> csrf.disable());

        //Set the Authentication to be STATELESS.
        httpSecurity
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        //Make register and login endpoints public but secure others.
        httpSecurity
                .authorizeHttpRequests(auth -> {
                    auth.requestMatchers(HttpMethod.POST,"/api/auth/register",
                                    "/api/auth/login")
                            .permitAll()
                            .anyRequest().authenticated();
                });

        httpSecurity.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        //Builds a SecurityFilterChain object and return it.
        return httpSecurity.build();
    }
}
