package net.ossama.smartplatformeteacher.service.sebsite;


import net.ossama.smartplatformeteacher.Model.User.User;
import net.ossama.smartplatformeteacher.Model.Publication;
import net.ossama.smartplatformeteacher.Model.Course.Course;
import net.ossama.smartplatformeteacher.service.LlmService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import net.ossama.smartplatformeteacher.service.ai.AIContentGenerationServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class WebsiteContentGeneratorService {

    private final LlmService llmService;
    private final ObjectMapper objectMapper;
    private final AIContentGenerationServiceImpl aiContentService;

    @Autowired
    public WebsiteContentGeneratorService(LlmService llmService,
                                          ObjectMapper objectMapper,
                                          AIContentGenerationServiceImpl aiContentService) {
        this.llmService = llmService;
        this.objectMapper = objectMapper;
        this.aiContentService = aiContentService;
    }

    /**
     * Génère la section Hero avec contenu JSON
     */
    public String generateHeroSection(User user) {
        try {
            // Prompt pour générer un titre et sous-titre accrocheurs
            String prompt = String.format(
                    "Crée un titre principal et un sous-titre accrocheurs pour la page d'accueil du site web de %s, " +
                            "enseignant-chercheur%s à %s. Le titre doit être impactant et professionnel. " +
                            "Format de réponse : TITRE | SOUS-TITRE",
                    user.getFullName(),
                    user.getDepartment() != null ? " en " + user.getDepartment() : "",
                    user.getInstitution() != null ? user.getInstitution() : "l'université"
            );

            String aiResponse = llmService.generateContent(prompt, 0.7, 200);

            // Parser la réponse
            String[] parts = aiResponse != null ? aiResponse.split("\\|") : new String[]{user.getFullName()};
            String title = parts.length > 0 ? parts[0].trim() : user.getFullName();
            String subtitle = parts.length > 1 ? parts[1].trim() : "Enseignant-Chercheur";

            // Créer le JSON pour la section hero
            ObjectNode heroContent = objectMapper.createObjectNode();
            heroContent.put("title", title);
            heroContent.put("subtitle", subtitle);

            // Générer une description courte
            String descPrompt = String.format(
                    "Écris une phrase d'accroche de 2-3 lignes pour présenter %s sur son site web. " +
                            "Mets l'accent sur sa passion pour l'enseignement et la recherche.",
                    user.getFullName()
            );

            String description = llmService.generateContent(descPrompt, 0.6, 150);
            heroContent.put("description", description != null ? description : "Passionné par l'enseignement et la recherche");

            heroContent.put("buttonText", "Découvrir mes travaux");
            heroContent.put("buttonLink", "#publications");
            heroContent.put("showProfileImage", true);
            heroContent.put("backgroundStyle", "gradient");

            return objectMapper.writeValueAsString(heroContent);

        } catch (Exception e) {
            log.error("Erreur lors de la génération de la section hero", e);
            return createDefaultHeroContent(user);
        }
    }

    /**
     * Génère la section À propos avec contenu JSON
     */
    public String generateAboutSection(User user) {
        try {
            // Générer la bio avec l'IA
            String enhancedBio = generateAboutBio(user);

            ObjectNode aboutContent = objectMapper.createObjectNode();
            aboutContent.put("bio", enhancedBio);

            // Informations de contact
            ObjectNode contactInfo = objectMapper.createObjectNode();
            contactInfo.put("email", user.getEmail());
            contactInfo.put("office", user.getInstitution() != null ?
                    user.getDepartment() + ", " + user.getInstitution() : "À renseigner");
            contactInfo.put("phone", "À renseigner");

            aboutContent.set("contactInfo", contactInfo);

            // Compétences/Expertises
            if (user.getPublications() != null && !user.getPublications().isEmpty()) {
                String expertisePrompt = String.format(
                        "Basé sur ces publications : %s, liste 5 domaines d'expertise de %s. " +
                                "Format: expertise1, expertise2, expertise3, expertise4, expertise5",
                        user.getPublications().stream()
                                .limit(3)
                                .map(Publication::getTitle)
                                .collect(Collectors.joining(", ")),
                        user.getFullName()
                );

                String expertiseResponse = llmService.generateContent(expertisePrompt, 0.5, 100);
                if (expertiseResponse != null) {
                    aboutContent.put("expertise", expertiseResponse);
                }
            }

            return objectMapper.writeValueAsString(aboutContent);

        } catch (Exception e) {
            log.error("Erreur lors de la génération de la section à propos", e);
            return createDefaultAboutContent(user);
        }
    }

    /**
     * Génère une biographie pour la section À propos
     */
    private String generateAboutBio(User user) {
        try {
            // Utiliser le service IA existant ou générer directement
            if (aiContentService != null) {
                return aiContentService.generateWebsiteAboutSection(user);
            } else {
                // Fallback : générer directement avec LlmService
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
                        user.getPosition() != null ? user.getPosition() : "Non spécifié",
                        user.getInstitution() != null ? user.getInstitution() : "Non spécifiée",
                        user.getDepartment() != null ? user.getDepartment() : "Non spécifié",
                        user.getBio() != null ? user.getBio() : "Aucune bio disponible"
                );

                return llmService.generateContent(prompt, 0.4, 300);
            }
        } catch (Exception e) {
            log.error("Erreur lors de la génération de la bio", e);
            return "Enseignant-chercheur passionné par la transmission du savoir et l'innovation pédagogique.";
        }
    }

    /**
     * Génère la section Publications avec contenu JSON
     */
    public String generatePublicationsSection(User user, List<Publication> publications) {
        try {
            ObjectNode publicationsContent = objectMapper.createObjectNode();

            // Générer une introduction
            if (!publications.isEmpty()) {
                String introPrompt = String.format(
                        "Écris une introduction de 2-3 lignes pour présenter les publications de %s. " +
                                "Ses dernières publications incluent : %s",
                        user.getFullName(),
                        publications.stream()
                                .limit(3)
                                .map(Publication::getTitle)
                                .collect(Collectors.joining(", "))
                );

                String introduction = llmService.generateContent(introPrompt, 0.6, 150);
                publicationsContent.put("introduction", introduction != null ? introduction :
                        "Découvrez mes contributions à la recherche académique");
            } else {
                publicationsContent.put("introduction", "Découvrez mes contributions à la recherche académique");
            }

            // Configuration d'affichage
            publicationsContent.put("displayMode", "timeline");
            publicationsContent.put("groupBy", "year");
            publicationsContent.put("maxItems", 20);
            publicationsContent.put("showAbstract", true);
            publicationsContent.put("showKeywords", true);
            publicationsContent.put("allowFilter", true);

            return objectMapper.writeValueAsString(publicationsContent);

        } catch (Exception e) {
            log.error("Erreur lors de la génération de la section publications", e);
            return createDefaultPublicationsContent();
        }
    }

    /**
     * Génère la section Cours avec contenu JSON
     */
    public String generateCoursesSection(User user, List<Course> courses) {
        try {
            ObjectNode coursesContent = objectMapper.createObjectNode();

            // Générer une introduction
            if (!courses.isEmpty()) {
                String introPrompt = String.format(
                        "Écris une introduction de 2-3 lignes pour présenter l'approche pédagogique de %s. " +
                                "Il/Elle enseigne des cours comme : %s",
                        user.getFullName(),
                        courses.stream()
                                .limit(3)
                                .map(Course::getTitle)
                                .collect(Collectors.joining(", "))
                );

                String introduction = llmService.generateContent(introPrompt, 0.6, 150);
                coursesContent.put("introduction", introduction != null ? introduction :
                        "Découvrez mes enseignements et ma philosophie pédagogique");
            } else {
                coursesContent.put("introduction", "Découvrez mes enseignements et ma philosophie pédagogique");
            }

            // Configuration d'affichage
            coursesContent.put("displayMode", "cards");
            coursesContent.put("showDescription", true);
            coursesContent.put("showLevel", true);
            coursesContent.put("maxItems", 12);
            coursesContent.put("groupBy", "level");

            return objectMapper.writeValueAsString(coursesContent);

        } catch (Exception e) {
            log.error("Erreur lors de la génération de la section cours", e);
            return createDefaultCoursesContent();
        }
    }

    /**
     * Génère la section Recherche avec contenu JSON
     */
    public String generateResearchSection(User user, List<Publication> publications) {
        try {
            ObjectNode researchContent = objectMapper.createObjectNode();

            // Générer le contenu de recherche
            String researchDescription = generateResearchDescription(user, publications);
            researchContent.put("description", researchDescription);

            // Axes de recherche basés sur les publications
            if (!publications.isEmpty()) {
                String axesPrompt = String.format(
                        "Basé sur ces publications : %s, identifie 3-4 axes de recherche principaux de %s. " +
                                "Format : axe1 | axe2 | axe3 | axe4",
                        publications.stream()
                                .limit(5)
                                .map(Publication::getTitle)
                                .collect(Collectors.joining(", ")),
                        user.getFullName()
                );

                String axesResponse = llmService.generateContent(axesPrompt, 0.5, 200);
                if (axesResponse != null) {
                    researchContent.put("researchAxes", axesResponse.replace(" | ", ", "));
                }
            }

            researchContent.put("showPublications", true);
            researchContent.put("showCollaborations", false);

            return objectMapper.writeValueAsString(researchContent);

        } catch (Exception e) {
            log.error("Erreur lors de la génération de la section recherche", e);
            return createDefaultResearchContent(user);
        }
    }

    /**
     * Génère la description de recherche
     */
    private String generateResearchDescription(User user, List<Publication> publications) {
        try {
            // Utiliser le service IA existant si disponible
            if (aiContentService != null) {
                return aiContentService.generateResearchInterestsSection(user);
            } else {
                // Fallback : générer directement
                String publicationTopics = publications != null && !publications.isEmpty() ?
                        publications.stream()
                                .map(Publication::getTitle)
                                .limit(5)
                                .collect(Collectors.joining(", "))
                        : "Aucune publication récente";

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
                        user.getDepartment() != null ? user.getDepartment() : "Non spécifié"
                );

                return llmService.generateContent(prompt, 0.3, 250);
            }
        } catch (Exception e) {
            log.error("Erreur lors de la génération de la description de recherche", e);
            return "Mes recherches s'articulent autour de problématiques contemporaines avec une approche interdisciplinaire.";
        }
    }

    /**
     * Génère la section Contact avec contenu JSON
     */
    public String generateContactSection(User user) {
        try {
            ObjectNode contactContent = objectMapper.createObjectNode();

            // Message d'invitation au contact
            String contactPrompt = String.format(
                    "Écris un message chaleureux de 2-3 lignes pour inviter à prendre contact avec %s, " +
                            "enseignant-chercheur. Le message doit être professionnel mais accueillant.",
                    user.getFullName()
            );

            String contactMessage = llmService.generateContent(contactPrompt, 0.7, 150);
            contactContent.put("message", contactMessage != null ? contactMessage :
                    "N'hésitez pas à me contacter pour toute collaboration ou question");

            // Informations de contact
            ObjectNode contactInfo = objectMapper.createObjectNode();
            contactInfo.put("email", user.getEmail());
            contactInfo.put("office", user.getInstitution() != null ?
                    user.getDepartment() + ", " + user.getInstitution() : "À préciser");
            contactInfo.put("phone", "À renseigner");

            contactContent.set("contactInfo", contactInfo);
            contactContent.put("showContactForm", true);
            contactContent.put("showSocialLinks", true);

            return objectMapper.writeValueAsString(contactContent);

        } catch (Exception e) {
            log.error("Erreur lors de la génération de la section contact", e);
            return createDefaultContactContent(user);
        }
    }

    // Méthodes pour créer du contenu par défaut en cas d'erreur
    private String createDefaultHeroContent(User user) {
        try {
            ObjectNode heroContent = objectMapper.createObjectNode();
            heroContent.put("title", user.getFullName());
            heroContent.put("subtitle", "Enseignant-Chercheur");
            heroContent.put("description", "Passionné par l'enseignement et la recherche");
            heroContent.put("buttonText", "Découvrir mes travaux");
            heroContent.put("buttonLink", "#publications");
            heroContent.put("showProfileImage", true);
            heroContent.put("backgroundStyle", "gradient");
            return objectMapper.writeValueAsString(heroContent);
        } catch (Exception e) {
            log.error("Erreur création contenu hero par défaut", e);
            return "{}";
        }
    }

    private String createDefaultAboutContent(User user) {
        try {
            ObjectNode aboutContent = objectMapper.createObjectNode();
            aboutContent.put("bio", "Enseignant-chercheur passionné par la transmission du savoir et l'innovation pédagogique.");

            ObjectNode contactInfo = objectMapper.createObjectNode();
            contactInfo.put("email", user.getEmail());
            contactInfo.put("office", "À renseigner");
            contactInfo.put("phone", "À renseigner");

            aboutContent.set("contactInfo", contactInfo);
            return objectMapper.writeValueAsString(aboutContent);
        } catch (Exception e) {
            log.error("Erreur création contenu about par défaut", e);
            return "{}";
        }
    }

    private String createDefaultPublicationsContent() {
        try {
            ObjectNode publicationsContent = objectMapper.createObjectNode();
            publicationsContent.put("introduction", "Découvrez mes contributions à la recherche académique");
            publicationsContent.put("displayMode", "list");
            publicationsContent.put("groupBy", "year");
            publicationsContent.put("maxItems", 10);
            publicationsContent.put("showAbstract", true);
            return objectMapper.writeValueAsString(publicationsContent);
        } catch (Exception e) {
            log.error("Erreur création contenu publications par défaut", e);
            return "{}";
        }
    }

    private String createDefaultCoursesContent() {
        try {
            ObjectNode coursesContent = objectMapper.createObjectNode();
            coursesContent.put("introduction", "Découvrez mes enseignements et ma philosophie pédagogique");
            coursesContent.put("displayMode", "grid");
            coursesContent.put("showDescription", true);
            coursesContent.put("maxItems", 6);
            return objectMapper.writeValueAsString(coursesContent);
        } catch (Exception e) {
            log.error("Erreur création contenu courses par défaut", e);
            return "{}";
        }
    }

    private String createDefaultResearchContent(User user) {
        try {
            ObjectNode researchContent = objectMapper.createObjectNode();
            researchContent.put("description", "Mes recherches s'articulent autour de problématiques contemporaines avec une approche interdisciplinaire.");
            researchContent.put("showPublications", true);
            return objectMapper.writeValueAsString(researchContent);
        } catch (Exception e) {
            log.error("Erreur création contenu research par défaut", e);
            return "{}";
        }
    }

    private String createDefaultContactContent(User user) {
        try {
            ObjectNode contactContent = objectMapper.createObjectNode();
            contactContent.put("message", "N'hésitez pas à me contacter pour toute collaboration ou question");

            ObjectNode contactInfo = objectMapper.createObjectNode();
            contactInfo.put("email", user.getEmail());
            contactInfo.put("office", "À renseigner");
            contactInfo.put("phone", "À renseigner");

            contactContent.set("contactInfo", contactInfo);
            contactContent.put("showContactForm", true);
            return objectMapper.writeValueAsString(contactContent);
        } catch (Exception e) {
            log.error("Erreur création contenu contact par défaut", e);
            return "{}";
        }
    }
}