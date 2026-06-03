package com.projekat.hhi.controller;

import com.projekat.hhi.model.User;
import com.projekat.hhi.repository.UserRepository;
import com.projekat.hhi.service.PasswordResetService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordResetService passwordResetService;

    // ─── LOGIN ────────────────────────────────────────────────────────────────

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        if (session.getAttribute("user") != null) return "redirect:/dashboard";
        return "login";
    }

    @PostMapping("/login")
    public String processLogin(@RequestParam String username,
                               @RequestParam String password,
                               HttpSession session,
                               Model model) {
        Optional<User> user = userRepository.findByUsername(username);

        if (user.isPresent() && user.get().getPassword().equals(password)) {
            session.setAttribute("user", user.get());
            return "redirect:/dashboard";
        }

        model.addAttribute("error", "Pogrešno korisničko ime ili lozinka.");
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    // ─── FORGOT PASSWORD ──────────────────────────────────────────────────────

    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "forgot-password";
    }

    /**
     * SCENARIO 1 - Password Reset Poisoning
     *
     * Normalan tok:
     *   POST /forgot-password sa email=alice@example.com i Host: localhost:8080
     *   → Generiše link: http://localhost:8080/reset-password?token=UUID
     *
     * Napad:
     *   POST /forgot-password sa email=alice@example.com i Host: attacker.com
     *   → Generiše link: http://attacker.com/reset-password?token=UUID
     *   → Alice klikne na link, token odlazi napadaču
     */
    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam String email,
                                        HttpServletRequest request,
                                        Model model) {
        Optional<User> user = userRepository.findByEmail(email);

        // Generišemo URL koristeći Host header - OVO JE RANJIVOST
        String resetUrl = passwordResetService.generateResetUrl(email, request);

        // Za demonstraciju: prikazujemo sadržaj "emaila" direktno na ekranu
        // U realnoj aplikaciji: resetUrl bi bio poslat emailom žrtvi
        model.addAttribute("resetUrl", resetUrl);
        model.addAttribute("targetEmail", email);
        model.addAttribute("userExists", user.isPresent());
        model.addAttribute("hostHeader", request.getHeader("Host"));

        return "email-preview";
    }

    // ─── RESET PASSWORD ───────────────────────────────────────────────────────

    @GetMapping("/reset-password")
    public String resetPasswordPage(@RequestParam(required = false) String token, Model model) {
        if (token == null || !passwordResetService.validateToken(token)) {
            model.addAttribute("error", "Token nije validan ili je već iskorišćen.");
            return "reset-password";
        }
        model.addAttribute("token", token);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String processResetPassword(@RequestParam String token,
                                       @RequestParam String newPassword,
                                       Model model) {
        boolean success = passwordResetService.resetPassword(token, newPassword);
        if (success) {
            model.addAttribute("success", "Lozinka je uspešno promenjena! Možete se prijaviti.");
        } else {
            model.addAttribute("error", "Token nije validan ili je već iskorišćen.");
        }
        return "reset-password";
    }
}
