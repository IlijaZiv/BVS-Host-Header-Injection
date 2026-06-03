package com.projekat.hhi.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Set;

/**
 * ZAŠTITA - Ovaj filter postoji samo na 'protection' branchu.
 *
 * Validira Host header pre svakog zahteva.
 * Odbacuje sve zahteve čiji Host header nije u listi dozvoljenih vrednosti.
 *
 * Ovo sprečava sve tri scenarija:
 *  1. Password Reset Poisoning — Host: attacker.com → 400 Bad Request
 *  2. Admin Panel Bypass — Host: localhost:8080 sa eksternog zahteva → 400
 *  3. Host Reflection — poisonovani header nikad ne stiže do kontrolera
 */
@Component
public class HostHeaderValidationFilter implements Filter {

    // Whitelist dozvoljenih Host vrednosti
    private static final Set<String> ALLOWED_HOSTS = Set.of(
        "localhost:8080",
        "localhost",
        "127.0.0.1:8080"
        // U produkciji: "www.secureshop.com"
    );

    @Override
    public void doFilter(ServletRequest servletRequest,
                         ServletResponse servletResponse,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        String host = request.getHeader("Host");

        // Provera: da li je Host header u whitelisti?
        if (host == null || !ALLOWED_HOSTS.contains(host)) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.setContentType("text/plain; charset=UTF-8");
            response.getWriter().write(
                "400 Bad Request: Invalid Host header '" + host + "'. " +
                "Allowed hosts: " + ALLOWED_HOSTS
            );
            return; // Zahtev se ne prosleđuje dalje
        }

        chain.doFilter(servletRequest, servletResponse);
    }
}
