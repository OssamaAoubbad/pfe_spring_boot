package net.ossama.smartplatformeteacher.service.cv;


import net.ossama.smartplatformeteacher.DTO.CV.CvDTO;
import net.ossama.smartplatformeteacher.DTO.CV.EducationDTO;
import net.ossama.smartplatformeteacher.DTO.CV.ExperienceDTO;

import java.util.List;

/**
 * Service pour la génération de contenu IA spécialisé dans les CV académiques
 */
public interface AIContentGenerationCVService {

    /**
     * Génère du contenu générique
     * @param prompt Prompt à envoyer à l'IA
     * @return Contenu généré
     */
    String generateContent(String prompt);

    /**
     * Génère un résumé professionnel pour un CV
     * @param cvData Données du CV
     * @return Résumé généré
     */
    String generateCvSummary(CvDTO cvData);

    /**
     * Génère une description pour une expérience professionnelle
     * @param experience Expérience à décrire
     * @return Description générée
     */
    String generateExperienceDescription(ExperienceDTO experience);

    /**
     * Génère une description pour une formation
     * @param education Formation à décrire
     * @return Description générée
     */
    String generateEducationDescription(EducationDTO education);

    /**
     * Améliore un texte existant
     * @param section Type de section (experience, education, summary, etc.)
     * @param originalContent Contenu original
     * @return Contenu amélioré
     */
    String enhanceContent(String section, String originalContent);

    /**
     * Génère des suggestions d'amélioration pour un CV
     * @param cvData Données du CV
     * @return Liste de suggestions
     */
    List<String> generateCvSuggestions(CvDTO cvData);

    /**
     * Génère des mots-clés pertinents pour un CV
     * @param cvData Données du CV
     * @return Liste de mots-clés
     */
    List<String> generateKeywords(CvDTO cvData);

    /**
     * Traduit le contenu d'un CV
     * @param content Contenu à traduire
     * @param targetLanguage Langue cible (français, anglais, arabe)
     * @return Contenu traduit
     */
    String translateCvContent(String content, String targetLanguage);

    /**
     * Génère une lettre de motivation basée sur un CV et une offre
     * @param cvData CV du candidat
     * @param jobDescription Description du poste
     * @return Lettre de motivation générée
     */
    String generateCoverLetter(CvDTO cvData, String jobDescription);

    /**
     * Optimise un CV pour un domaine spécifique
     * @param cvData CV à optimiser
     * @param academicField Domaine académique cible
     * @return Suggestions d'optimisation
     */
    List<String> optimizeForField(CvDTO cvData, String academicField);
}

