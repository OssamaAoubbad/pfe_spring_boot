package net.ossama.smartplatformeteacher.service;


import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.from}")
    private String fromEmail;

    public void sendEmail(String to, String subject, String body) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(fromEmail);  // ✅ Utilise la valeur du properties
        mail.setTo(to);
        mail.setSubject(subject);
        mail.setText(body);

        mailSender.send(mail);
    }
    public String buildConfirmationEmail(String name, String token) {
        String confirmLink = "http://localhost:8080/api/auth/confirm?token=" + token;
        return "Bonjour " + name + ",\n\n"
                + "Merci de vous être inscrit sur notre plateforme.\n"
                + "Veuillez cliquer sur le lien ci-dessous pour activer votre compte :\n"
                + confirmLink + "\n\n"
                + "Cordialement,\nL’équipe Smart Plateforme Enseignant";
    }
}
