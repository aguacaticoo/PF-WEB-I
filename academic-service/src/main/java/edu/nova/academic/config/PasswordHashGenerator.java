package edu.nova.academic.config;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordHashGenerator {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String[] passwords = {
            "NovaAdmin2026!",
            "NovaStudent2026!",
            "NovaTeacher2026!"
        };

        for (String password : passwords) {
            System.out.println("Contraseña: " + password);
            System.out.println("Hash: " + encoder.encode(password));
            System.out.println("--------------------------------");
        }
    }
}