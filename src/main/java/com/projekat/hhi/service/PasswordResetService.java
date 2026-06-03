package com.projekat.hhi.service;

import com.projekat.hhi.model.PasswordResetToken;
import com.projekat.hhi.model.User;
import com.projekat.hhi.repository.PasswordResetTokenRepository;
import com.projekat.hhi.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class PasswordResetService {

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Autowired
    private UserRepository userRepository;

    // ZASTITA: koristimo fiksni URL iz konfiguracije, ne Host header
    @Value("${app.base-url}")
    private String baseUrl;

    public String generateResetUrl(String email, HttpServletRequest request) {
        String token = UUID.randomUUID().toString();

        PasswordResetToken resetToken = new PasswordResetToken(token, email);
        tokenRepository.save(resetToken);

        // ZASTITA: baseUrl je fiksna vrednost iz application.properties
        // Napadac ne moze da utice na ovu vrednost menjanjem Host headera
        return baseUrl + "/reset-password?token=" + token;
    }

    public boolean validateToken(String token) {
        return tokenRepository.findByToken(token)
                .map(t -> !t.isUsed())
                .orElse(false);
    }

    public boolean resetPassword(String token, String newPassword) {
        Optional<PasswordResetToken> resetToken = tokenRepository.findByToken(token);
        if (resetToken.isEmpty() || resetToken.get().isUsed()) {
            return false;
        }

        PasswordResetToken rt = resetToken.get();
        userRepository.findByEmail(rt.getEmail()).ifPresent(user -> {
            user.setPassword(newPassword);
            userRepository.save(user);
        });

        rt.setUsed(true);
        tokenRepository.save(rt);
        return true;
    }
}
