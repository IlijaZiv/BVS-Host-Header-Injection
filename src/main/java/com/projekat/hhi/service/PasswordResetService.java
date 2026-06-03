package com.projekat.hhi.service;

import com.projekat.hhi.model.PasswordResetToken;
import com.projekat.hhi.model.User;
import com.projekat.hhi.repository.PasswordResetTokenRepository;
import com.projekat.hhi.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class PasswordResetService {

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * RANJIVA METODA - Scenario 1: Password Reset Poisoning
     *
     * Problem: Aplikacija koristi vrednost Host headera iz HTTP zahteva
     * za generisanje reset linka. Napadač može da izmeni Host header
     * i preusmeri žrtvu na sopstveni server, čime krade reset token.
     *
     * Primer napada:
     *   Normalan zahtev:  Host: localhost:8080
     *   → Reset link: http://localhost:8080/reset-password?token=abc123
     *
     *   Napad:           Host: attacker.com
     *   → Reset link: http://attacker.com/reset-password?token=abc123
     *   → Žrtva klikne na link, token odlazi napadaču
     */
    public String generateResetUrl(String email, HttpServletRequest request) {
        String token = UUID.randomUUID().toString();

        PasswordResetToken resetToken = new PasswordResetToken(token, email);
        tokenRepository.save(resetToken);

        // ============================================================
        // RANJIVOST: Host header se koristi direktno bez ikakve validacije!
        // Napadač kontroliše ovaj header i može ga postaviti na bilo šta.
        // ============================================================
        String host = request.getHeader("Host");
        return "http://" + host + "/reset-password?token=" + token;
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
            // Napomena: u realnoj aplikaciji lozinka bi bila hashirana (BCrypt itd.)
            user.setPassword(newPassword);
            userRepository.save(user);
        });

        rt.setUsed(true);
        tokenRepository.save(rt);
        return true;
    }
}
