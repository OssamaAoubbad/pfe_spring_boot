package net.ossama.smartplatformeteacher.service.ai;

import net.ossama.smartplatformeteacher.Model.User.User;
import net.ossama.smartplatformeteacher.Model.Publication;
import net.ossama.smartplatformeteacher.Model.Course.Course;
import net.ossama.smartplatformeteacher.service.LlmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AIContentGenerationServiceImpl implements AIContentGenerationService {

    @Autowired
    private LlmService llmService;


    @Override
    public String enhanceProfileDescription(String originalDescription) {
        // Validation des entrées
        if (!StringUtils.hasText(originalDescription)) {
            originalDescription = "Professionnel passionné par la recherche et l'enseignement.";
        }

        // Prompt pour améliorer la description
        String prompt = String.format(
                "Améliore professionnellement cette description de profil académique : '%s'\n" +
                        "Directives :\n" +
                        "- Langage académique élégant\n" +
                        "- Mets en valeur les compétences et réalisations\n" +
                        "- Garde l'essence du texte original\n" +
                        "- Longueur : 250-300 mots\n" +
                        "- Style : professionnel et inspirant",
                originalDescription
        );

        // Génération avec contrôle de la température et des tokens
        return llmService.generateContent(prompt, 0.3, 300);
    }

    @Override
    public String generateCVSummary(User user) {
        // Validation de l'utilisateur
        if (user == null) {
            return "Impossible de générer un résumé de CV : utilisateur non défini.";
        }

        // Préparation des informations professionnelles
        StringBuilder cvDetails = new StringBuilder();

        // Informations de base
        cvDetails.append(String.format("Profil Professionnel : %s\n",
                user.getFullName()));

        // Informations professionnelles
        if (StringUtils.hasText(user.getPosition()) &&
                StringUtils.hasText(user.getInstitution())) {
            cvDetails.append(String.format("Poste : %s\nInstitution : %s\n",
                    user.getPosition(),
                    user.getInstitution()));
        }

        // Département
        if (StringUtils.hasText(user.getDepartment())) {
            cvDetails.append(String.format("Département : %s\n\n", user.getDepartment()));
        }

        // Publications
        String publicationsSummary = generatePublicationsSummary(user);
        if (StringUtils.hasText(publicationsSummary)) {
            cvDetails.append("Contributions Académiques :\n")
                    .append(publicationsSummary)
                    .append("\n\n");
        }

        // Cours
        String coursesSummary = generateCoursesSummary(user);
        if (StringUtils.hasText(coursesSummary)) {
            cvDetails.append("Enseignement :\n")
                    .append(coursesSummary)
                    .append("\n");
        }

        // Génération finale avec l'IA
        String prompt = String.format(
                "Transforme ces informations en un résumé de CV professionnel et percutant. " +
                        "Crée un récit convaincant qui met en valeur l'expertise et les réalisations :\n%s",
                cvDetails.toString()
        );

        return llmService.generateContent(prompt, 0.4, 400);
    }

    // Méthode utilitaire pour générer le résumé des publications
    private String generatePublicationsSummary(User user) {
        if (user.getPublications() == null || user.getPublications().isEmpty()) {
            return "Aucune publication récente.";
        }

        return user.getPublications().stream()
                .limit(5)
                .map(pub -> String.format("- %s (Publiée le %s)",
                        pub.getTitle(),
                        pub.getPublicationDate() != null ? pub.getPublicationDate() : "Date non spécifiée"))
                .collect(Collectors.joining("\n"));
    }

    // Méthode utilitaire pour générer le résumé des cours
    private String generateCoursesSummary(User user) {
        if (user.getCourses() == null || user.getCourses().isEmpty()) {
            return "Aucun cours dispensé actuellement.";
        }

        return user.getCourses().stream()
                .limit(3)
                .map(course -> String.format("- %s (Année : %s)",
                        course.getTitle(),
                        course.getAcademicYear() != null ? course.getAcademicYear() : "Non spécifiée"))
                .collect(Collectors.joining("\n"));
    }

    @Override
    public String translateContent(String content, String targetLanguage) {
        // Validation des entrées
        if (!StringUtils.hasText(content)) {
            return "Erreur : Contenu à traduire vide.";
        }

        if (!StringUtils.hasText(targetLanguage)) {
            return "Erreur : Langue cible non spécifiée.";
        }

        // Prompt de traduction avec contexte académique
        String prompt = String.format(
                "Traduis ce texte académique en %s. " +
                        "Préserve le ton professionnel, la précision technique et le style académique. " +
                        "Texte à traduire : %s",
                targetLanguage, content
        );

        // Génération avec une température basse pour garantir la fidélité
        return llmService.generateContent(prompt, 0.2, 300);
    }

    // Méthodes supplémentaires spécifiques au site web

    public String generateWebsiteAboutSection(User user) {
        // Validation de l'utilisateur
        if (user == null) {
            return "Impossible de générer la section 'À propos' : utilisateur non défini.";
        }

        // Préparation des informations
        String prompt = String.format(
                "Crée une section 'À propos' professionnelle et engageante pour un site web académique.\n" +
                        "Informations de base :\n" +
                        "- Nom : %s\n" +
                        "- Poste : %s\n" +
                        "- Institution : %s\n" +
                        "- Département : %s\n" +
                        "- Bio : %s\n\n" +
                        "Directives :\n" +
                        "- Ton professionnel et inspirant\n" +
                        "- Mets en valeur les réalisations et la passion\n" +
                        "- Style narratif captivant\n" +
                        "- Longueur : 250-300 mots",
                user.getFullName(),
                StringUtils.hasText(user.getPosition()) ? user.getPosition() : "Non spécifié",
                StringUtils.hasText(user.getInstitution()) ? user.getInstitution() : "Non spécifiée",
                StringUtils.hasText(user.getDepartment()) ? user.getDepartment() : "Non spécifié",
                StringUtils.hasText(user.getBio()) ? user.getBio() : "Aucune bio disponible"
        );

        return llmService.generateContent(prompt, 0.4, 300);
    }

    public String generateResearchInterestsSection(User user) {
        // Validation de l'utilisateur
        if (user == null) {
            return "Impossible de générer la section 'Intérêts de Recherche' : utilisateur non défini.";
        }

        // Extraction des sujets de publications
        String publicationTopics = user.getPublications() != null ?
                user.getPublications().stream()
                        .map(Publication::getTitle)
                        .limit(5)
                        .collect(Collectors.joining(", "))
                : "Aucune publication récente";

        // Prompt pour générer les intérêts de recherche
        String prompt = String.format(
                "Génère une section 'Intérêts de Recherche' dynamique et engageante.\n" +
                        "Contexte :\n" +
                        "- Publications récentes : %s\n" +
                        "- Département : %s\n\n" +
                        "Directives :\n" +
                        "- Langage académique sophistiqué\n" +
                        "- Explicite et passionnant\n" +
                        "- Met en valeur l'expertise unique\n" +
                        "- Montre l'impact potentiel de la recherche\n" +
                        "- Longueur : 200-250 mots",
                publicationTopics,
                StringUtils.hasText(user.getDepartment()) ? user.getDepartment() : "Non spécifié"
        );

        return llmService.generateContent(prompt, 0.3, 250);
    }



    @Override
    public String generatePublicationSummary(Publication publication) {
        // Create a prompt based on the publication's title and abstract
        String prompt = String.format(
                "Génère un résumé académique percutant de cette publication :\n" +
                        "Titre : %s\n" +
                        "Résumé de l'abstract : %s\n" +
                        "Directives :\n" +
                        "- Style académique\n" +
                        "- Résumé concis et informatif\n" +
                        "- Longueur : 150-200 mots",
                publication.getTitle(),
                publication.getAbstract_() != null ? publication.getAbstract_() : "Abstract non fourni"
        );

        // Use LLM service to generate content
        return llmService.generateContent(prompt, 0.3, 300);
    }

    @Override
    public List<String> extractKeywords(Publication publication) {
        // Create a prompt to extract keywords from the publication abstract and title
        String prompt = String.format(
                "Extrait des mots-clés pertinents de cette publication académique :\n" +
                        "Titre : %s\n" +
                        "Résumé de l'abstract : %s\n" +
                        "Directives :\n" +
                        "- Les mots-clés doivent être directement liés au contenu\n" +
                        "- Un maximum de 5 à 10 mots-clés\n" +
                        "- Chaque mot-clé doit être un seul terme ou une combinaison de mots étroitement liés.",
                publication.getTitle(),
                publication.getAbstract_() != null ? publication.getAbstract_() : "Abstract non fourni"
        );

        // Call the LLM service to extract the keywords
        String keywordsResponse = llmService.generateContent(prompt, 0.3, 200);

        // Split the keywords response into a list and return
        if (keywordsResponse != null && !keywordsResponse.trim().isEmpty()) {
            return Arrays.stream(keywordsResponse.split(","))
                    .map(String::trim)
                    .collect(Collectors.toList());
        }

        return List.of();  // Return empty list if no keywords are extracted
    }










        @Override
        public String generateCourseDescription(Course course) {
            if (course == null) {
                return "Impossible de générer une description de cours : cours non défini.";
            }

            String prompt = String.format(
                    "Génère une description professionnelle et engageante pour un cours académique :\n" +
                            "Titre : %s\n" +
                            "Niveau : %s\n" +
                            "Année académique : %s\n" +
                            "Description existante : %s\n" +
                            "Directives :\n" +
                            "- Langage académique précis\n" +
                            "- Met en valeur les objectifs d'apprentissage\n" +
                            "- Inspirant et informatif\n" +
                            "- Longueur : 200-250 mots",
                    course.getTitle(),
                    course.getLevel(),
                    course.getAcademicYear() != null ? course.getAcademicYear() : "Non spécifiée",
                    course.getDescription() != null ? course.getDescription() : "Aucune description initiale"
            );

            return llmService.generateText(prompt);
        }
    }

