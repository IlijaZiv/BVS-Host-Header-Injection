package com.projekat.hhi.controller;

import com.projekat.hhi.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(HttpServletRequest request, HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        model.addAttribute("user", user);

        // SCENARIO 3: Host header se koristi za generisanje absolutnih URL-ova
        // koji se prikazuju na stranici (npr. u linkovima, meta tagovima, itd.)
        // Ovo može dovesti do cache poisoning-a ili phishing-a
        String host = request.getHeader("Host");
        model.addAttribute("siteUrl", "http://" + host);

        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/login";
        model.addAttribute("user", user);
        return "dashboard";
    }
}
