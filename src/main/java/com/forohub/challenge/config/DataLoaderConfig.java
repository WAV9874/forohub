package com.forohub.challenge.config;

import com.forohub.challenge.domain.user.User;
import com.forohub.challenge.domain.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataLoaderConfig {

    @Bean
    CommandLineRunner initUsers(UserRepository userRepository, PasswordEncoder encoder) {
        return args -> {
            if (!userRepository.existsByUsername("admin@forohub.com")) {
                User u = User.builder()
                        .username("admin@forohub.com")
                        .password(encoder.encode("123456"))
                        .role("ROLE_USER")
                        .build();
                userRepository.save(u);
            }
        };
    }
}
