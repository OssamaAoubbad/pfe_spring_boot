package net.ossama.smartplatformeteacher.service;



import jakarta.transaction.Transactional;
import net.ossama.smartplatformeteacher.Model.User.ConfirmationToken;
import net.ossama.smartplatformeteacher.Model.User.Role;
import net.ossama.smartplatformeteacher.Model.User.User;
import net.ossama.smartplatformeteacher.repository.RoleRepository;
import net.ossama.smartplatformeteacher.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ConfirmationTokenService confirmationTokenService;

    @Autowired
    private EmailService emailService;

    public User registerUser(User user) {
        // Encoder le mot de passe
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setEnabled(false); // compte inactif par défaut

        // Rôle par défaut : USER
        Set<Role> roles = new HashSet<>();
        roles.add(roleRepository.findByName("USER").orElseThrow(() -> new RuntimeException("Role USER not found")));
        user.setRoles(roles);

        // Sauvegarder l'utilisateur
        User savedUser = userRepository.save(user);

        // Générer le token de confirmation
        String token = java.util.UUID.randomUUID().toString();

        ConfirmationToken confirmationToken = new ConfirmationToken(
                token,
                LocalDateTime.now(),
                LocalDateTime.now().plusMinutes(15),
                savedUser
        );
        confirmationTokenService.saveConfirmationToken(confirmationToken);

        try {
            // Envoyer l'e-mail de confirmation
            String emailBody = emailService.buildConfirmationEmail(user.getFullName(), token);
            emailService.sendEmail(user.getEmail(), "Confirmation de votre compte", emailBody);
        } catch (Exception e) {
            // Supprimer l'utilisateur si l'envoi de l'email échoue
            userRepository.delete(savedUser);
            throw new RuntimeException("Échec de l'envoi de l'email de confirmation", e);
        }

        return savedUser;
    }

    public User updateUser(User user) {
        return userRepository.save(user);
    }

    public void deleteUser(Long userId) {
        userRepository.deleteById(userId);
    }

    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
    }
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
    }
    // Méthode optimisée pour récupérer un utilisateur avec ses publications
    public User getUserWithPublications(Long userId) {
        return userRepository.findByIdWithPublications(userId);
    }



   /* // Récupérer un utilisateur avec toutes ses données associées
    public User getUserWithAllData(Long userId) {
        return userRepository.findByIdWithAllData(userId);
    }*/




    @Transactional
    public boolean verifyUserToken(String token) {
        var optionalToken = confirmationTokenService.getToken(token);

        if (optionalToken.isEmpty()) {
            return false;
        }

        ConfirmationToken confirmationToken = optionalToken.get();

        if (confirmationToken.getConfirmedAt() != null) {
            // Token déjà utilisé
            return false;
        }

        if (confirmationToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            // Token expiré
            return false;
        }

        // On valide le token
        confirmationTokenService.setConfirmedAt(token);

        // On active l'utilisateur
        User user = confirmationToken.getUser();
        user.setEnabled(true);
        userRepository.save(user);

        return true;
    }
}

