package com.example.BlogApplication.service;

import com.example.BlogApplication.dto.LoginRequest;
import com.example.BlogApplication.dto.LoginResponse;
import com.example.BlogApplication.dto.RegisterRequest;
import com.example.BlogApplication.dto.RegisterResponse;
import com.example.BlogApplication.entity.Role;
import com.example.BlogApplication.entity.User;
import com.example.BlogApplication.repository.UserRepository;
import com.example.BlogApplication.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder ;
    private final JwtService jwtService;

    public RegisterResponse register(RegisterRequest request){
       if(repository.existsByEmail(request.getEmail())){
           throw new RuntimeException("Email already registered");
       }
       User user = new User();
       user.setName(request.getName());
       user.setEmail(request.getEmail());
       user.setPassword(passwordEncoder.encode(request.getPassword()));
       user.setRole(Role.USER);
       User user1 =repository.save(user);
       return response(user1);
    }
    private RegisterResponse response(User user) {
        RegisterResponse register = new RegisterResponse();

        register.setId(user.getId());
        register.setName(user.getName());
        register.setEmail(user.getEmail());
        register.setRole(user.getRole());
        return register;
    }
    public LoginResponse login (LoginRequest request){
        User user = repository.findByEmail(request.getEmail()).orElseThrow(()->new BadCredentialsException("Invalid email or password"));
        if(!passwordEncoder.matches(request.getPassword(),user.getPassword())){
            throw new BadCredentialsException("Invalid email or password");
        }
        LoginResponse loginResponse =new LoginResponse();
        loginResponse.setId(user.getId());
        loginResponse.setName(user.getName());
        loginResponse.setEmail(user.getEmail());
        loginResponse.setRole(user.getRole());
        String token = jwtService.generateToken(user.getEmail());
        loginResponse.setToken(token);
        return loginResponse;
    }

}
