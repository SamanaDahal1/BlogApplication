package com.example.BlogApplication.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
     public SecurityFilterChain filterChain (HttpSecurity http) throws Exception{
    http.csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(req->req.requestMatchers("/api/auth/**")
                    .permitAll()
                    .anyRequest()
                    .authenticated())
                    .exceptionHandling(exception -> exception.authenticationEntryPoint((request, response, authException) ->
                        response.sendError(401, "Authentication required")
                )
        );
        return http.build();
    }
}
