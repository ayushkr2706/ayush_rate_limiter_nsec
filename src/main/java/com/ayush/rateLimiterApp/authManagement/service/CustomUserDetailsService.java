package com.ayush.rateLimiterApp.authManagement.service;

import com.ayush.rateLimiterApp.authManagement.CustomUserDetails;
import com.ayush.rateLimiterApp.tenantManagement.entity.Users;
import com.ayush.rateLimiterApp.tenantManagement.enums.UserStatus;
import com.ayush.rateLimiterApp.tenantManagement.repository.UserRepository;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @NullMarked
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        String email = username.trim().toLowerCase(Locale.ROOT);

        Optional<Users> user = userRepository.findByEmail(email);

        if(user.isPresent()){
            if(user.get().getStatus() == UserStatus.ACTIVE){
                return new CustomUserDetails(user.get());
            }
            else{
                throw new UsernameNotFoundException("Invalid username or password");
            }
        }
        else{
            throw new UsernameNotFoundException("Invalid username or password");
        }
    }
}
