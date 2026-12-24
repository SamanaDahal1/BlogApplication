
package com.example.BlogApplication.service;

import com.example.BlogApplication.entity.PasswordResetToken;
import com.example.BlogApplication.entity.User;
import com.example.BlogApplication.repository.PasswordResetTokenRepository;
import com.example.BlogApplication.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PasswordResetService {
    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Transactional
    public void requestPasswordReset(String email) {
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isEmpty()) {
            return;
        }
        User user = optionalUser.get();
        List<PasswordResetToken> previousTokens = tokenRepository.findAllByUser_Id(user.getId());
        for (PasswordResetToken token : previousTokens) {
            token.setUsed(true);
        }
        tokenRepository.saveAll(previousTokens);
        String otp = emailService.generateOTP();
        String otpHash = passwordEncoder.encode(otp);
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUser(user);
        resetToken.setOtpHash(otpHash);
        resetToken.setExpiryTime(LocalDateTime.now().plusMinutes(5));
        tokenRepository.save(resetToken);
        emailService.sendEmail(email, "Password Reset OTP", "Your password reset OTP is: " + otp+ "\nThis OTP expires in 5 minutes.");
    }
    @Transactional
    public boolean verifyOTP(String email, String otp) {
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isEmpty()) {
            return false;
        }
        User user = optionalUser.get();
        Optional<PasswordResetToken> valid=tokenRepository.findByUser_IdAndExpiryTimeAfterAndUsedFalse(user.getId(),LocalDateTime.now());
        if(valid.isEmpty()){
            return false;
        }
        PasswordResetToken resetToken = valid.get();
        if (resetToken.isVerified()) {
            return false;
        }
        if (resetToken.getAttempts() >= 5) {
            resetToken.setUsed(true);
            tokenRepository.save(resetToken);
            return false;
        }
        if (!passwordEncoder.matches(otp, resetToken.getOtpHash())) {
            resetToken.setAttempts(resetToken.getAttempts() + 1);
            if (resetToken.getAttempts() >= 5) {
                resetToken.setUsed(true);
            }
            tokenRepository.save(resetToken);
            return false;
        }
        resetToken.setVerified(true);
        tokenRepository.save(resetToken);
        return true;
    }
    @Transactional
    public boolean resetPassword(String email, String newPassword) {
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isEmpty()) {
            return false;
        }
        User user = optionalUser.get();
        Optional<PasswordResetToken> valid=tokenRepository.findByUser_IdAndExpiryTimeAfterAndUsedFalse(user.getId(),LocalDateTime.now());
        if(valid.isEmpty()){
            return false;
        }
        PasswordResetToken resetToken = valid.get();
        if(!resetToken.isVerified()){
            return false;
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        resetToken.setUsed(true);
        tokenRepository.save(resetToken);
        return true;
    }
}
