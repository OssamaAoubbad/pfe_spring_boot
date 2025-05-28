package net.ossama.smartplatformeteacher.config;

import net.ossama.smartplatformeteacher.Model.Course.Course;
import net.ossama.smartplatformeteacher.Model.Course.CourseLevel;
import net.ossama.smartplatformeteacher.Model.Course.CourseResource;
import net.ossama.smartplatformeteacher.Model.Course.ResourceType;
import net.ossama.smartplatformeteacher.Model.User.Role;
import net.ossama.smartplatformeteacher.Model.User.User;
import net.ossama.smartplatformeteacher.repository.CourseRepository;
import net.ossama.smartplatformeteacher.repository.RoleRepository;
import net.ossama.smartplatformeteacher.repository.UserRepository;
import net.ossama.smartplatformeteacher.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CourseService courseService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // Initialisation des rôles
        initRoles();

        // Initialisation des utilisateurs
        User user = initUser();

        // Initialisation des cours
        initCourses(user);
    }

    private void initRoles() {
        roleRepository.findByName("USER").orElseGet(() -> {
            net.ossama.smartplatformeteacher.Model.User.Role userRole = new Role();
            userRole.setName("USER");
            userRole.setDescription("Utilisateur normal");
            return roleRepository.save(userRole);
        });

        System.out.println("✅ Rôles initialisés");
    }

    private User initUser() {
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

/* user.setWebsiteTheme("dark");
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

            user = userRepository.save(user);
            System.out.println("✅ Utilisateur ajouté avec succès : " + user.getFullName());
            return user;
        } else {
            System.out.println("ℹ️ L'utilisateur avec l'email " + email + " existe déjà.");
            return userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        }
    }

    private void initCourses(User user) {
        // Vérifier si des cours existent déjà pour cet utilisateur
        List<Course> existingCourses = courseRepository.findByUserId(user.getId());

        if (!existingCourses.isEmpty()) {
            System.out.println("ℹ️ Des cours existent déjà pour cet utilisateur. Nombre de cours: " + existingCourses.size());
            return;
        }

        // Créer un premier cours
        Course course1 = new Course();
        course1.setTitle("Introduction à la Programmation en Java");
        course1.setDescription("Ce cours fournit une introduction complète à la programmation en Java, couvrant les concepts fondamentaux tels que les variables, les structures de contrôle, les classes et les objets.");
        course1.setLevel(CourseLevel.UNDERGRADUATE);
        course1.setDepartment("Informatique");
        course1.setAcademicYear("2024-2025");
        course1.setUser(user);
        course1.setLearningObjectives(Arrays.asList(
                "Comprendre les principes fondamentaux de la programmation orientée objet",
                "Maîtriser la syntaxe de base du langage Java",
                "Développer des applications simples en Java",
                "Appliquer les concepts de l'héritage et du polymorphisme"
        ));
        course1.setKeywords(Arrays.asList(
                "Java", "Programmation", "POO", "Débutant"
        ));

        // Ajouter des ressources au cours
        CourseResource resource1 = new CourseResource();
        resource1.setName("Support de cours (PDF)");
        resource1.setUrl("https://example.com/resources/java-intro.pdf");
        resource1.setType(ResourceType.DOCUMENT);

        CourseResource resource2 = new CourseResource();
        resource2.setName("Tutoriel vidéo - Installation de l'environnement Java");
        resource2.setUrl("https://example.com/resources/java-setup.mp4");
        resource2.setType(ResourceType.VIDEO);

        course1.addResource(resource1);
        course1.addResource(resource2);

        // Créer un second cours
        Course course2 = new Course();
        course2.setTitle("Intelligence Artificielle et Apprentissage Machine");
        course2.setDescription("Ce cours avancé explore les principes et les applications de l'intelligence artificielle et de l'apprentissage machine, avec une attention particulière aux réseaux de neurones et à l'apprentissage profond.");
        course2.setLevel(CourseLevel.GRADUATE);
        course2.setDepartment("Informatique");
        course2.setAcademicYear("2024-2025");
        course2.setUser(user);
        course2.setLearningObjectives(Arrays.asList(
                "Comprendre les fondements théoriques de l'apprentissage machine",
                "Implémenter et évaluer des algorithmes d'IA",
                "Appliquer les techniques d'apprentissage profond à des problèmes réels",
                "Développer des modèles de prédiction et de classification"
        ));
        course2.setKeywords(Arrays.asList(
                "Intelligence Artificielle", "Machine Learning", "Deep Learning", "Réseaux de neurones"
        ));

        // Ajouter des ressources au second cours
        CourseResource resource3 = new CourseResource();
        resource3.setName("Manuel de référence IA");
        resource3.setUrl("https://example.com/resources/ai-handbook.pdf");
        resource3.setType(ResourceType.DOCUMENT);

        CourseResource resource4 = new CourseResource();
        resource4.setName("TP: Implémentation d'un réseau de neurones");
        resource4.setUrl("https://github.com/example/neural-network-lab");
        resource4.setType(ResourceType.EXTERNAL_LINK);

        course2.addResource(resource3);
        course2.addResource(resource4);

        // Enregistrer les cours dans la base de données avec le service
        try {
            Course savedCourse1 = courseService.createCourse(course1);
            Course savedCourse2 = courseService.createCourse(course2);

            System.out.println("✅ Cours ajoutés avec succès:");
            System.out.println("  - " + savedCourse1.getTitle());
            System.out.println("  - " + savedCourse2.getTitle());
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'ajout des cours: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
