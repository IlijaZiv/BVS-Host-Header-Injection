package com.projekat.hhi.controller;

import com.projekat.hhi.model.User;
import com.projekat.hhi.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    // ZASTITA: pristup admin panelu se proverava na osnovu sesije
    // Ne koristi se Host header uopste
    @GetMapping("/admin")
    public String adminPanel(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");

        // Proveravamo ko si, ne odakle kazes da dolazis
        if (user == null || !user.getRole().equals("ADMIN")) {
            return "error/403";
        }

        model.addAttribute("users", userRepository.findAll());
        return "admin";
    }
}
