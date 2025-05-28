package net.ossama.smartplatformeteacher.service.sebsite;


import net.ossama.smartplatformeteacher.Model.User.User;
import net.ossama.smartplatformeteacher.Model.Publication;
import net.ossama.smartplatformeteacher.Model.Course.Course;

import java.util.List;

public interface AIContentGenerationService {

    /**
     * Améliore une description de profil existante
     */
    String enhanceProfileDescription(String originalDescription);

    /**
     * Génère un résumé de CV basé sur le profil utilisateur
     */
    String generateCVSummary(User user);

    /**
     * Traduit du contenu dans une langue cible
     */
    String translateContent(String content, String targetLanguage);

    /**
     * Génère un résumé pour une publication
     */
    String generatePublicationSummary(Publication publication);

    /**
     * Extrait des mots-clés d'une publication
     */
    List<String> extractKeywords(Publication publication);

    /**
     * Génère une description pour un cours
     */
    String generateCourseDescription(Course course);

    /**
     * Génère la section "À propos" pour un site web
     */
    String generateWebsiteAboutSection(User user);

    /**
     * Génère la section "Intérêts de recherche"
     */
    String generateResearchInterestsSection(User user);
}