package com.example.BlogApplication.service;

import com.example.BlogApplication.dto.RegisterRequest;
import com.example.BlogApplication.dto.RegisterResponse;
import com.example.BlogApplication.entity.Role;
import com.example.BlogApplication.entity.User;
import com.example.BlogApplication.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder ;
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

}
