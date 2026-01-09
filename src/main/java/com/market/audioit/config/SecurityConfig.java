package com.market.audioit.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF for simplicity (enable in production with proper configuration)
                .csrf(csrf -> csrf.disable())
                // Permit all requests - we handle auth manually via session
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll())
                // Disable the default login form
                .formLogin(form -> form.disable())
                // Disable HTTP Basic auth
                .httpBasic(basic -> basic.disable());

        return http.build();
    }
}
