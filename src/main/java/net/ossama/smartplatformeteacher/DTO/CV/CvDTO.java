package net.ossama.smartplatformeteacher.DTO.CV;

import lombok.*;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CvDTO {

    private Long id;
    private Long userId;

    // Informations de base
    private String title;
    private String summary;

    // Sections principales
    private List<EducationDTO> educations = new ArrayList<>();
    private List<ExperienceDTO> experiences = new ArrayList<>();
    private List<SkillDTO> skills = new ArrayList<>();
    private List<LanguageDTO> languages = new ArrayList<>();

    // Liens professionnels
    private String websiteUrl;
    private String linkedinUrl;
    private String researchGateUrl;
    private String orcidId;
    private String halId;
    private String googleScholarId;

    // Métadonnées
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastAiUpdate;
    private String status; // DRAFT, PUBLISHED, ARCHIVED
    private String visibility; // PUBLIC, PRIVATE, SHARED

    // Contenu généré par IA
    private String aiGeneratedSummary;
    private List<String> aiSuggestions = new ArrayList<>();
    private Integer completenessScore;

    // Template et style
    private Long templateId;
    private String templateName;
    private String academicField;

    // Statistiques
    //private Integer totalPublications;
    private Integer totalExperienceYears;
    private Integer hIndex;
    private Integer citationCount;

    // Validation
    private Boolean isValid;
    private List<String> validationErrors = new ArrayList<>();
    private List<String> validationWarnings = new ArrayList<>();
}