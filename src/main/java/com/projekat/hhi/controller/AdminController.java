package com.projekat.hhi.controller;

import com.projekat.hhi.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    /**
     * SCENARIO 2 - Admin Panel Bypass putem Host Header-a
     *
     * Ranjivost: Aplikacija proverava Host header da bi odlučila
     * da li je zahtev stigao sa "interne" mreže. Napadač može lako
     * da falsifikuje ovaj header i dobije pristup admin panelu.
     *
     * Normalan zahtev:
     *   GET /admin sa Host: localhost:8080  →  PRISTUP DOZVOLJEN
     *   GET /admin sa Host: mojsajt.com    →  403 FORBIDDEN
     *
     * Napad:
     *   GET /admin sa Host: localhost:8080  →  403 FORBIDDEN (sa eksterne mreže)
     *   ← ali napadač može da pošalje: Host: localhost:8080 i dobije pristup!
     *
     * Realan scenario: Reverse proxy (nginx) propušta Host header do backend-a.
     * Backend veruje da ako Host kaže "localhost" da zahtev dolazi interno.
     */
    @GetMapping("/admin")
    public String adminPanel(HttpServletRequest request, Model model) {
        String host = request.getHeader("Host");
        model.addAttribute("hostHeader", host);

        // ============================================================
        // RANJIVOST: Pristupna kontrola zasnovana na Host headeru!
        // Napadač samo postavi Host: localhost:8080 i dobija pristup.
        // ============================================================
        // Simulacija: admin panel je dostupan samo sa interne adrese admin.internal.com
        // U realnom scenariju ovo bi bio interni hostname kompanije
        boolean isInternal = host != null && host.equals("admin.internal.com");

        if (isInternal) {
            model.addAttribute("users", userRepository.findAll());
            return "admin";
        }

        model.addAttribute("blockedHost", host);
        return "error/403";
    }
}
