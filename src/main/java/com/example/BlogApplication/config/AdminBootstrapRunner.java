package com.example.BlogApplication.config;

import com.example.BlogApplication.entity.Role;
import com.example.BlogApplication.repository.UserRepository;
import com.example.BlogApplication.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;



@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.bootstrap-admin",name="enabled",havingValue ="true")
public class AdminBootstrapRunner implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapRunner.class);
    private final UserRepository userRepository;
    private final UserService userService;
    @Value("${BOOTSTRAP_ADMIN_NAME}")
    private String name;
    @Value("${BOOTSTRAP_ADMIN_EMAIL}")
    private String email;
    @Value("${BOOTSTRAP_ADMIN_PASSWORD}")
    private String password;

    @Override
    public void run(String... args) {
        long adminCount=userRepository.countByRole(Role.ADMIN);
        if(adminCount==1){
            log.info("Admin already exists.");

        } else if (adminCount==0) {
            userService.createInitialAdmin(name, email, password);
            log.info("Initial ADMIN created successfully.");
        }else {
            throw  new IllegalStateException("Admin need to be 1 but more admin is there");
        }

        }
}
