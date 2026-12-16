package com.example.BlogApplication.service;

import com.example.BlogApplication.dto.*;
import com.example.BlogApplication.entity.Role;
import com.example.BlogApplication.entity.User;
import com.example.BlogApplication.exception.EmailAlreadyExistsException;
import com.example.BlogApplication.exception.ResourceNotFoundException;
import com.example.BlogApplication.exception.TooManyRequestsException;
import com.example.BlogApplication.repository.UserRepository;
import com.example.BlogApplication.security.JwtService;
import com.example.BlogApplication.security.LoginRateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.access.AccessDeniedException;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder ;
    private final JwtService jwtService;
    private final ModelMapper mapper;
    private final LoginRateLimiter loginRateLimiter;
    private final FileStorageService fileStorageService;


    public RegisterResponse register(RegisterRequest request,MultipartFile image){
       if(repository.existsByEmail(request.getEmail())){
           throw new EmailAlreadyExistsException("Email already registered");
       }
       User user = new User();
       user.setName(request.getName());
       user.setEmail(request.getEmail());
       user.setPassword(passwordEncoder.encode(request.getPassword()));
       user.setRole(Role.USER);
       String imagePath = null;
        if (image != null && !image.isEmpty()) {
            imagePath = fileStorageService.store(image);
            user.setProfileImage(imagePath);
        }
        try {
            User user1 =repository.save(user);
            log.info("New user registered: userId={}, role={}", user1.getId(), user1.getRole());
            return  response(user1);
        }
        catch (RuntimeException e){
            if(imagePath!=null){
                fileStorageService.delete(imagePath);
            }
            throw e;
        }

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
        log.info("Initial admin account created: userId={}, role={}", admin.getId(), admin.getRole());
    }
    private RegisterResponse response(User user) {
        return mapper.map(user,RegisterResponse.class);
    }
    public LoginResponse login(LoginRequest request, String ipAddress) {
        if (loginRateLimiter.isBlocked(ipAddress)) {
            log.warn("Login blocked due to repeated failed attempts from IP: {}", ipAddress);
            throw new TooManyRequestsException("Too many failed login attempts. Try again later.");
        }
        try {
            User user = repository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                throw new BadCredentialsException("Invalid email or password");
            }
            loginRateLimiter.recordSuccessfulLogin(ipAddress);
            log.info("Successful login for user: {} from IP: {}",user.getEmail(),ipAddress);
            LoginResponse loginResponse = mapper.map(user, LoginResponse.class);
            String token = jwtService.generateToken(user.getEmail());
            loginResponse.setToken(token);
            return loginResponse;
        }
        catch (BadCredentialsException e) {
            loginRateLimiter.recordFailedAttempt(ipAddress);
            log.warn("Failed login attempt for email: {} from IP: {}", request.getEmail(), ipAddress);
            throw e;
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
        log.info("User role updated: userId={}, newRole={}", user1.getId(), user1.getRole());
        return response(user1);
    }
    public RegisterResponse updateProfileImage(MultipartFile image){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        User user = repository.findByEmail(email).orElseThrow(()->new ResourceNotFoundException("Email not found"));
        if(image== null ||image.isEmpty()){
            throw  new IllegalArgumentException("Profile image is required");
        }
        String oldImage = user.getProfileImage();
        String imageName = fileStorageService.store(image);
        user.setProfileImage(imageName);
        User user1;
        try {
           user1 = repository.save(user);
        }
        catch (RuntimeException e){
            fileStorageService.delete(imageName);
            log.error("Failed to update profilr image fro userId={} ",user.getId(),e);
            throw e;
        }
        if (oldImage != null) {
            fileStorageService.delete(oldImage);
        }
        log.info("Profile image updated: userId={} ",user1.getId());
        return response(user1);
    }
    public RegisterResponse deleteProfileImage(){
        Authentication authentication =SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        User user = repository.findByEmail(email).orElseThrow(()->new ResourceNotFoundException("Email not found"));
        String oldImage = user.getProfileImage();
        if (oldImage == null || oldImage.isBlank()) {
            throw new IllegalArgumentException("No profile image found");
        }
        user.setProfileImage(null);
        User user1 = repository.save(user);
        try {
            fileStorageService.delete(oldImage);
        }
        catch (RuntimeException e){
            log.error("Failed to delete profile image for userId={}",user1.getId(),e);

        }
        log.info("Profile Image deleted: userId={}", user1.getId());
        return response(user1);
    }
    public void deleteUser(UUID id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        User currentUser = repository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("Email not found"));
        User userToDelete;
        if (id == null) {
            if (currentUser.getRole() == Role.ADMIN) {
                log.warn("Admin attempted self-deletion: userId={}", currentUser.getId());
                throw new IllegalArgumentException("Admin accounts cannot be deleted");
            }
            userToDelete = currentUser;
        }
        else {
            if (currentUser.getRole() != Role.ADMIN) {
                log.warn("Unauthorized user deletion attempt: userId={}", currentUser.getId());
                throw new AccessDeniedException("Only admins can delete other users");
            }
            userToDelete = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
            if (userToDelete.getRole() == Role.ADMIN) {
                log.warn("Attempt to delete admin account: userId={}", id);
                throw new IllegalArgumentException("Admin accounts cannot be deleted");
            }
        }
        String oldImage = userToDelete.getProfileImage();
        repository.delete(userToDelete);
        if (oldImage != null && !oldImage.isBlank()) {
            try {
                fileStorageService.delete(oldImage);
                log.info("User profile image deleted: userId={}", userToDelete.getId());
            } catch (RuntimeException e) {
                log.error("Failed to delete profile image for userId={}",
                        userToDelete.getId(), e);
            }
        }
        log.info("User account deleted: userId={}", userToDelete.getId());
    }

}
