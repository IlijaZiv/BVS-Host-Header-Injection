package com.projekat.hhi.config;

import com.projekat.hhi.model.User;
import com.projekat.hhi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Override
    public void run(String... args) {
        // Kreiranje test korisnika pri pokretanju aplikacije
        userRepository.save(new User("alice",   "alice@example.com", "password123", "USER"));
        userRepository.save(new User("bob",     "bob@example.com",   "password456", "USER"));
        userRepository.save(new User("admin",   "admin@example.com", "admin123",    "ADMIN"));

        System.out.println("=================================================");
        System.out.println("  Aplikacija pokrenuta na: http://localhost:8080  ");
        System.out.println("  Test korisnici:                                 ");
        System.out.println("    alice / password123 (alice@example.com)       ");
        System.out.println("    bob   / password456 (bob@example.com)         ");
        System.out.println("    admin / admin123    (admin@example.com)       ");
        System.out.println("=================================================");
    }
}
