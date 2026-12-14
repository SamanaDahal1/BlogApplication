package com.example.BlogApplication.service;

import com.example.BlogApplication.dto.*;
import com.example.BlogApplication.entity.Role;
import com.example.BlogApplication.entity.User;
import com.example.BlogApplication.exception.EmailAlreadyExistsException;
import com.example.BlogApplication.exception.ResourceNotFoundException;
import com.example.BlogApplication.repository.UserRepository;
import com.example.BlogApplication.security.JwtService;
import com.example.BlogApplication.security.LoginRateLimiter;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;


@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder ;
    private final JwtService jwtService;
    private final ModelMapper mapper;
    private final LoginRateLimiter loginRateLimiter;

    public RegisterResponse register(RegisterRequest request){
       if(repository.existsByEmail(request.getEmail())){
           throw new EmailAlreadyExistsException("Email already registered");
       }
       User user = new User();
       user.setName(request.getName());
       user.setEmail(request.getEmail());
       user.setPassword(passwordEncoder.encode(request.getPassword()));
       user.setRole(Role.USER);
       User user1 =repository.save(user);
       return response(user1);
    }
    public void createInitialAdmin(String name, String email, String password) {
        if (repository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException("Admin email already exists");
        }
        User admin = new User();
        admin.setName(name);
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRole(Role.ADMIN);
        repository.save(admin);
    }
    private RegisterResponse response(User user) {
        return mapper.map(user,RegisterResponse.class);
    }
    public LoginResponse login(LoginRequest request, String ipAddress) {
        if (loginRateLimiter.isBlocked(ipAddress)) {
            throw new TooManyRequestsException("Too many failed login attempts. Try again later.");
        }
        try {
            User user = repository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                throw new BadCredentialsException("Invalid email or password");
            }
            loginRateLimiter.recordSuccessfulLogin(ipAddress);
            LoginResponse loginResponse = mapper.map(user, LoginResponse.class);
            String token = jwtService.generateToken(user.getEmail());
            loginResponse.setToken(token);
            return loginResponse;
        }
        catch (BadCredentialsException ex) {
            loginRateLimiter.recordFailedAttempt(ipAddress);
            throw ex;
        }
    }
    public RegisterResponse updateUserRole(UUID id, RoleUpdateRequest request){
        User user = repository.findById(id).orElseThrow(()->new ResourceNotFoundException("Id not found: "+id));
        if (request.getRole()==(Role.ADMIN)) {
            throw new IllegalArgumentException("Cannot assign ADMIN role through this API");
        }
        if(user.getRole()==(Role.ADMIN)){
            throw new IllegalArgumentException("Admin already exist. Put Role as Author Or User");
        }
        user.setRole(request.getRole());

        User user1= repository.save(user);
        return response(user1);
    }
}
