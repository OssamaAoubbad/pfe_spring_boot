package net.ossama.smartplatformeteacher.service;

import net.ossama.smartplatformeteacher.DTO.CV.CvDTO;
import net.ossama.smartplatformeteacher.DTO.CV.EducationDTO;
import net.ossama.smartplatformeteacher.DTO.CV.ExperienceDTO;
import net.ossama.smartplatformeteacher.DTO.CV.SkillDTO;
import net.ossama.smartplatformeteacher.DTO.CV.LanguageDTO;

import java.util.List;
import java.util.Map;

/**
 * Service pour la gestion des CV des enseignants-chercheurs
 */
public interface CVService {

    // ==================== CV CRUD ====================

    /**
     * Récupère le CV d'un utilisateur
     * @param userId ID de l'utilisateur
     * @return DTO du CV
     */
    CvDTO getCvByUserId(Long userId);

    /**
     * Récupère un CV par son ID
     * @param cvId ID du CV
     * @return DTO du CV
     */
    CvDTO getCvById(Long cvId);

    /**
     * Enregistre ou met à jour un CV
     * @param cvDTO DTO contenant les données du CV
     * @param userId ID de l'utilisateur propriétaire du CV
     * @return DTO du CV mis à jour
     */
    CvDTO saveOrUpdateCv(CvDTO cvDTO, Long userId);

    /**
     * Met à jour un CV existant
     * @param cvId ID du CV
     * @param cvDTO DTO contenant les nouvelles données
     * @return DTO du CV mis à jour
     */
    CvDTO updateCv(Long cvId, CvDTO cvDTO);

    /**
     * Supprime un CV
     * @param cvId ID du CV à supprimer
     */
    void deleteCv(Long cvId);

    /**
     * Vérifie si un CV appartient à un utilisateur
     * @param cvId ID du CV
     * @param userId ID de l'utilisateur
     * @return true si le CV appartient à l'utilisateur
     */
    boolean isCvOwnedByUser(Long cvId, Long userId);

    // ==================== EDUCATION SECTION ====================

    /**
     * Ajoute une formation au CV
     * @param cvId ID du CV
     * @param educationDTO DTO de la formation
     * @return DTO de la formation créée
     */
    EducationDTO addEducation(Long cvId, EducationDTO educationDTO);

    /**
     * Met à jour une formation
     * @param educationId ID de la formation
     * @param educationDTO DTO avec les nouvelles données
     * @return DTO de la formation mise à jour
     */
    EducationDTO updateEducation(Long educationId, EducationDTO educationDTO);

    /**
     * Supprime une formation
     * @param educationId ID de la formation à supprimer
     */
    void deleteEducation(Long educationId);

    /**
     * Récupère toutes les formations d'un CV
     * @param cvId ID du CV
     * @return Liste des formations
     */
    List<EducationDTO> getEducationsByCvId(Long cvId);

    // ==================== EXPERIENCE SECTION ====================

    /**
     * Ajoute une expérience au CV
     * @param cvId ID du CV
     * @param experienceDTO DTO de l'expérience
     * @return DTO de l'expérience créée
     */
    ExperienceDTO addExperience(Long cvId, ExperienceDTO experienceDTO);

    /**
     * Met à jour une expérience
     * @param experienceId ID de l'expérience
     * @param experienceDTO DTO avec les nouvelles données
     * @return DTO de l'expérience mise à jour
     */
    ExperienceDTO updateExperience(Long experienceId, ExperienceDTO experienceDTO);

    /**
     * Supprime une expérience
     * @param experienceId ID de l'expérience à supprimer
     */
    void deleteExperience(Long experienceId);

    /**
     * Récupère toutes les expériences d'un CV
     * @param cvId ID du CV
     * @return Liste des expériences
     */
    List<ExperienceDTO> getExperiencesByCvId(Long cvId);

    // ==================== SKILL SECTION ====================

    /**
     * Ajoute une compétence au CV
     * @param cvId ID du CV
     * @param skillDTO DTO de la compétence
     * @return DTO de la compétence créée
     */
    SkillDTO addSkill(Long cvId, SkillDTO skillDTO);

    /**
     * Met à jour une compétence
     * @param skillId ID de la compétence
     * @param skillDTO DTO avec les nouvelles données
     * @return DTO de la compétence mise à jour
     */
    SkillDTO updateSkill(Long skillId, SkillDTO skillDTO);

    /**
     * Supprime une compétence
     * @param skillId ID de la compétence à supprimer
     */
    void deleteSkill(Long skillId);

    /**
     * Récupère toutes les compétences d'un CV
     * @param cvId ID du CV
     * @return Liste des compétences
     */
    List<SkillDTO> getSkillsByCvId(Long cvId);

    // ==================== LANGUAGE SECTION ====================

    /**
     * Ajoute une langue au CV
     * @param cvId ID du CV
     * @param languageDTO DTO de la langue
     * @return DTO de la langue créée
     */
    LanguageDTO addLanguage(Long cvId, LanguageDTO languageDTO);

    /**
     * Met à jour une langue
     * @param languageId ID de la langue
     * @param languageDTO DTO avec les nouvelles données
     * @return DTO de la langue mise à jour
     */
    LanguageDTO updateLanguage(Long languageId, LanguageDTO languageDTO);

    /**
     * Supprime une langue
     * @param languageId ID de la langue à supprimer
     */
    void deleteLanguage(Long languageId);

    /**
     * Récupère toutes les langues d'un CV
     * @param cvId ID du CV
     * @return Liste des langues
     */
    List<LanguageDTO> getLanguagesByCvId(Long cvId);

    // ==================== IMPORT/EXPORT ====================

    /**
     * Importe des données depuis une source externe
     * @param userId ID de l'utilisateur
     * @param source Source d'import (HAL, ORCID, ResearchGate)
     * @param identifier Identifiant dans la source externe
     * @return CV mis à jour avec les données importées
     */
    CvDTO importFromExternalSource(Long userId, String source, String identifier);

    /**
     * Importe les publications depuis HAL
     * @param cvId ID du CV
     * @param halId Identifiant HAL
     * @return Nombre de publications importées
     */
    int importFromHAL(Long cvId, String halId);

    /**
     * Importe le profil depuis ORCID
     * @param cvId ID du CV
     * @param orcidId Identifiant ORCID
     * @return CV mis à jour
     */
    CvDTO importFromORCID(Long cvId, String orcidId);

    /**
     * Importe le profil depuis ResearchGate
     * @param cvId ID du CV
     * @param researchGateId Identifiant ResearchGate
     * @return CV mis à jour
     */
    CvDTO importFromResearchGate(Long cvId, String researchGateId);

    /**
     * Exporte le CV vers différents formats
     * @param cvId ID du CV
     * @param format Format d'export (PDF, DOCX, HTML)
     * @return Données du fichier exporté
     */
    byte[] exportCV(Long cvId, String format);

    /**
     * Exporte le CV en PDF
     * @param cvId ID du CV
     * @return Données PDF
     */
    byte[] exportToPDF(Long cvId);

    /**
     * Exporte le CV en DOCX
     * @param cvId ID du CV
     * @return Données DOCX
     */
    byte[] exportToDOCX(Long cvId);

    /**
     * Exporte le CV en HTML
     * @param cvId ID du CV
     * @return Code HTML
     */
    String exportToHTML(Long cvId);

    // ==================== IA FEATURES ====================

    /**
     * Génère un résumé de CV avec l'IA
     * @param cvId ID du CV
     * @return Résumé généré
     */
    String generateAISummary(Long cvId);

    /**
     * Améliore le contenu d'une section avec l'IA
     * @param cvId ID du CV
     * @param section Section à améliorer
     * @param content Contenu original
     * @return Contenu amélioré
     */
    String enhanceContent(Long cvId, String section, String content);

    /**
     * Génère automatiquement la description d'une expérience
     * @param experienceId ID de l'expérience
     * @return Description générée
     */
    String generateExperienceDescription(Long experienceId);

    /**
     * Génère automatiquement la description d'une formation
     * @param educationId ID de la formation
     * @return Description générée
     */
    String generateEducationDescription(Long educationId);

    /**
     * Obtient des suggestions d'amélioration pour le CV
     * @param cvId ID du CV
     * @return Liste de suggestions
     */
    List<String> getSuggestions(Long cvId);

    /**
     * Génère des mots-clés pertinents pour le CV
     * @param cvId ID du CV
     * @return Liste de mots-clés
     */
    List<String> generateKeywords(Long cvId);

    /**
     * Calcule un score de complétude du CV
     * @param cvId ID du CV
     * @return Score entre 0 et 100
     */
    int calculateCompletenessScore(Long cvId);

    // ==================== TEMPLATES ====================

    /**
     * Récupère tous les templates disponibles
     * @return Liste des templates
     */
    List<Map<String, Object>> getAvailableTemplates();

    /**
     * Applique un template au CV
     * @param cvId ID du CV
     * @param templateId ID du template
     * @return CV mis à jour avec le template
     */
    CvDTO applyTemplate(Long cvId, Long templateId);

    /**
     * Récupère les templates par domaine académique
     * @param academicField Domaine académique
     * @return Liste des templates adaptés
     */
    List<Map<String, Object>> getTemplatesByField(String academicField);

    // ==================== VALIDATION ====================

    /**
     * Valide la complétude et la cohérence du CV
     * @param cvId ID du CV
     * @return Résultat de la validation avec erreurs et avertissements
     */
    Map<String, Object> validateCV(Long cvId);

    /**
     * Vérifie la cohérence des dates du CV
     * @param cvId ID du CV
     * @return Liste des incohérences détectées
     */
    List<String> validateDates(Long cvId);

    /**
     * Vérifie les informations manquantes
     * @param cvId ID du CV
     * @return Liste des champs manquants
     */
    List<String> findMissingInformation(Long cvId);

    /**
     * Vérifie la cohérence des informations
     * @param cvId ID du CV
     * @return Liste des incohérences détectées
     */
    List<String> checkConsistency(Long cvId);

    // ==================== STATISTICS ====================

    /**
     * Génère des statistiques sur le CV
     * @param cvId ID du CV
     * @return Statistiques (nombre de publications, années d'expérience, etc.)
     */
    Map<String, Object> generateStatistics(Long cvId);

    /**
     * Calcule les années d'expérience totales
     * @param cvId ID du CV
     * @return Nombre d'années d'expérience
     */
    int calculateTotalExperienceYears(Long cvId);

    /**
     * Compte le nombre de publications par type
     * @param cvId ID du CV
     * @return Map avec les types et nombres de publications
     */
    Map<String, Integer> countPublicationsByType(Long cvId);

    // ==================== SEARCH & FILTER ====================

    /**
     * Recherche dans le contenu du CV
     * @param cvId ID du CV
     * @param keyword Mot-clé à rechercher
     * @return Sections contenant le mot-clé
     */
    Map<String, List<String>> searchInCV(Long cvId, String keyword);

    /**
     * Filtre les expériences par période
     * @param cvId ID du CV
     * @param startYear Année de début
     * @param endYear Année de fin
     * @return Liste des expériences dans la période
     */
    List<ExperienceDTO> filterExperiencesByPeriod(Long cvId, int startYear, int endYear);

    /**
     * Filtre les formations par niveau
     * @param cvId ID du CV
     * @param level Niveau de formation (Licence, Master, Doctorat, etc.)
     * @return Liste des formations du niveau spécifié
     */
    List<EducationDTO> filterEducationsByLevel(Long cvId, String level);

    // ==================== COLLABORATION ====================

    /**
     * Partage le CV avec d'autres utilisateurs
     * @param cvId ID du CV
     * @param userIds IDs des utilisateurs avec qui partager
     * @param permissions Permissions accordées (lecture, modification)
     */
    void shareCVWithUsers(Long cvId, List<Long> userIds, String permissions);

    /**
     * Révoque l'accès au CV pour des utilisateurs
     * @param cvId ID du CV
     * @param userIds IDs des utilisateurs dont révoquer l'accès
     */
    void revokeCVAccess(Long cvId, List<Long> userIds);

    /**
     * Récupère la liste des utilisateurs ayant accès au CV
     * @param cvId ID du CV
     * @return Liste des utilisateurs et leurs permissions
     */
    List<Map<String, Object>> getCVAccessList(Long cvId);

    // ==================== BACKUP & HISTORY ====================

    /**
     * Crée une sauvegarde du CV
     * @param cvId ID du CV
     * @return ID de la sauvegarde créée
     */
    Long createCVBackup(Long cvId);

    /**
     * Restaure le CV depuis une sauvegarde
     * @param cvId ID du CV
     * @param backupId ID de la sauvegarde
     * @return CV restauré
     */
    CvDTO restoreCVFromBackup(Long cvId, Long backupId);

    /**
     * Récupère l'historique des modifications du CV
     * @param cvId ID du CV
     * @return Liste des modifications avec dates et auteurs
     */
    List<Map<String, Object>> getCVHistory(Long cvId);

    /**
     * Compare deux versions du CV
     * @param cvId ID du CV
     * @param version1 Version 1
     * @param version2 Version 2
     * @return Différences entre les versions
     */
    Map<String, Object> compareCVVersions(Long cvId, String version1, String version2);
}