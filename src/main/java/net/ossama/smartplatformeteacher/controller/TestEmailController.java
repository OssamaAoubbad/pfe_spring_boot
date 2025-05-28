package net.ossama.smartplatformeteacher.controller;

import net.ossama.smartplatformeteacher.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class TestEmailController {

    @Autowired
    private EmailService emailService;

    @GetMapping("/send-email")
    public ResponseEntity<String> testSendEmail() {
        try {
            emailService.sendEmail(
                    "oussamaaoubbad11@gmail.com",
                    "Sujet du test",
                    "Ceci est un email de test envoyé depuis votre plateforme."
            );
            return ResponseEntity.ok("Email envoyé avec succès !");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erreur lors de l'envoi de l'email : " + e.getMessage());
        }
    }
}