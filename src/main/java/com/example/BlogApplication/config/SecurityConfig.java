package com.example.BlogApplication.config;

import com.example.BlogApplication.dto.ApiResponse;
import com.example.BlogApplication.security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import tools.jackson.databind.ObjectMapper;

import java.util.Arrays;
import java.util.List;
@Slf4j
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    private final JwtAuthenticationFilter authenticationFilter;
    private final ObjectMapper objectMapper;
    @Bean
     public SecurityFilterChain filterChain (HttpSecurity http) throws Exception{
        http.csrf(AbstractHttpConfigurer::disable)
            .cors(cors->cors.configurationSource(corsConfiguration()))
            .authorizeHttpRequests(req -> req.requestMatchers("/api/v1/auth/logout").authenticated()
                    .requestMatchers(
                            "/api/v1/auth/**",
                            "/swagger-ui/**",
                            "/v3/api-docs/**"
                    )
                    .permitAll()
                    .anyRequest()
                    .authenticated())
                    .sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                    .addFilterBefore(authenticationFilter, UsernamePasswordAuthenticationFilter.class)
            .exceptionHandling(exception -> exception
                    .authenticationEntryPoint((request, response, authException) -> {
                        log.warn("Unauthenticated access attempt: {} {} from IP: {}",
                                request.getMethod(),
                                request.getRequestURI(),
                                request.getRemoteAddr());
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        response.setContentType("application/json");

                        objectMapper.writeValue(
                                response.getWriter(),
                                ApiResponse.error("Authentication required",401)
                        );
                    })
                    .accessDeniedHandler((request, response, accessDeniedException) -> {
                        log.warn("Access denied for request: {} {} from IP: {}",
                                request.getMethod(),
                                request.getRequestURI(),
                                request.getRemoteAddr());
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        response.setContentType("application/json");
                        objectMapper.writeValue(
                                response.getWriter(),
                                ApiResponse.error("Access denied",403)
                        );
                    })

        );
        return http.build();
    }
    @Bean
    public AuthenticationManager authenticationManager (AuthenticationConfiguration config){
        return config.getAuthenticationManager();
    }
    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> filterRegistrationBean (JwtAuthenticationFilter filter){
        FilterRegistrationBean <JwtAuthenticationFilter> registrationBean = new FilterRegistrationBean<>(filter);
        registrationBean.setEnabled(false);
        return registrationBean;
    }
    @Bean
    public CorsConfigurationSource corsConfiguration (){
        CorsConfiguration corsConfiguration = new CorsConfiguration();
        corsConfiguration.setAllowedOrigins(List.of("http://localhost:5173"));
        corsConfiguration.setAllowedMethods(Arrays.asList("GET","POST","PUT","DELETE","OPTIONS"));
        corsConfiguration.setAllowedHeaders(Arrays.asList("Authorization","Content-Type"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfiguration);
        return source;
    }

}
