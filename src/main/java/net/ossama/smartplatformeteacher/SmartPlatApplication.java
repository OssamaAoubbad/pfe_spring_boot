package net.ossama.smartplatformeteacher;
import net.ossama.smartplatformeteacher.Model.User.Role;
import net.ossama.smartplatformeteacher.Model.User.User;
import net.ossama.smartplatformeteacher.repository.RoleRepository;
import net.ossama.smartplatformeteacher.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;

@SpringBootApplication
public class SmartPlatApplication implements CommandLineRunner {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private RoleRepository roleRepository;

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder.build();
    }
    public static void main(String[] args) {
        SpringApplication.run(SmartPlatApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {


        // Générer une clé secrète pour HS512
        /*
        Key key = Keys.secretKeyFor(io.jsonwebtoken.SignatureAlgorithm.HS512);
        String base64Key = java.util.Base64.getEncoder().encodeToString(key.getEncoded());
        System.out.println("Generated Base64 Secret Key: " + base64Key);
*/
        roleRepository.findByName("USER").orElseGet(() -> {
                    Role userRole = new Role();
                    userRole.setName("USER");
                    userRole.setDescription("Utilisateur normal");
                    return roleRepository.save(userRole);

                });
        String email = "amine@gmail.com";

        if (!userRepository.existsByEmail(email)) {
            User user = new User();
            user.setFullName("Amine Aoubbad");
            user.setEmail(email);

            user.setPassword(passwordEncoder.encode("12345678"));
            user.setInstitution("Université Ibn Zohr");
            user.setDepartment("Informatique");
            user.setPosition("Enseignant chercheur");
            user.setPhoneNumber("+212600000000");
            user.setOfficeAddress("Bureau 101, Bloc C, FS Agadir");
            user.setBio("Docteur en informatique, spécialiste en IA et systèmes intelligents.");
            user.setProfilePictureUrl("https://example.com/images/ossama.jpg");

         /*   user.setWebsiteTheme("dark");
            user.setCustomCss("body { font-family: 'Roboto', sans-serif; }");
            user.setSiteTitle("Ossama Aoubbad - Enseignant Chercheur");
            user.setSiteDescription("Bienvenue sur mon site académique personnel.");*/

            // Attribuer un rôle existant (ici USER)
            Role role = roleRepository.findByName("USER")
                    .orElseThrow(() -> new RuntimeException("Role USER not found"));
            user.setRoles(Collections.singleton(role));

            // Initialiser les listes vides pour éviter les erreurs
            user.setPublications(Collections.emptyList());
            user.setCourses(Collections.emptyList());
            user.setExternalProfiles(Collections.emptyList());

            userRepository.save(user);
            System.out.println("✅ Utilisateur ajouté avec succès : " + user.getFullName());
        } else {
            System.out.println("ℹ️ L'utilisateur avec l'email " + email + " existe déjà.");
        }
    }

}
