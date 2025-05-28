package net.ossama.smartplatformeteacher.mapper;

import net.ossama.smartplatformeteacher.DTO.*;
import net.ossama.smartplatformeteacher.DTO.CV.*;
import net.ossama.smartplatformeteacher.Model.Cv.*;
import net.ossama.smartplatformeteacher.Model.User.User;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper pour la conversion entre entités CV et DTOs
 */
@Component
public class CvMapper {

    // ==================== CV MAPPING ====================

    /**
     * Convertit une entité Cv en CvDTO
     * @param cv Entité Cv
     * @return CvDTO
     */
    public CvDTO toDTO(Cv cv) {
        if (cv == null) {
            return null;
        }

        CvDTO dto = CvDTO.builder()
                .id(cv.getId())
                .userId(cv.getUser() != null ? cv.getUser().getId() : null)
                .title(cv.getTitle())
                .summary(cv.getSummary())
                .websiteUrl(cv.getWebsiteUrl())
                .linkedinUrl(cv.getLinkedinUrl())
                .researchGateUrl(cv.getResearchGateUrl())
                .orcidId(cv.getOrcidId())
                //.createdAt(cv.getCreatedAt())
                //.updatedAt(cv.getUpdatedAt())
                .build();

        // Mapper les collections
        if (cv.getEducations() != null) {
            dto.setEducations(cv.getEducations().stream()
                    .map(this::educationToDTO)
                    .collect(Collectors.toList()));
        }

        if (cv.getExperiences() != null) {
            dto.setExperiences(cv.getExperiences().stream()
                    .map(this::experienceToDTO)
                    .collect(Collectors.toList()));
        }

        if (cv.getSkills() != null) {
            dto.setSkills(cv.getSkills().stream()
                    .map(this::skillToDTO)
                    .collect(Collectors.toList()));
        }

        if (cv.getLanguages() != null) {
            dto.setLanguages(cv.getLanguages().stream()
                    .map(this::languageToDTO)
                    .collect(Collectors.toList()));
        }

        // Calculer les statistiques
       // dto.setTotalPublications(cv.getPublications() != null ? cv.getPublications().size() : 0);
        //dto.setCompletenessScore(calculateCompletenessScore(dto));

        return dto;
    }

    /**
     * Convertit un CvDTO en entité Cv
     * @param dto CvDTO
     * @return Entité Cv
     */
    public Cv toEntity(CvDTO dto) {
        if (dto == null) {
            return null;
        }

        Cv cv = new Cv();
        cv.setId(dto.getId());
        cv.setTitle(dto.getTitle());
        cv.setSummary(dto.getSummary());
        cv.setWebsiteUrl(dto.getWebsiteUrl());
        cv.setLinkedinUrl(dto.getLinkedinUrl());
        cv.setResearchGateUrl(dto.getResearchGateUrl());
        cv.setOrcidId(dto.getOrcidId());
        //cv.setCreatedAt(dto.getCreatedAt() != null ? dto.getCreatedAt() : LocalDateTime.now());
        //cv.setUpdatedAt(LocalDateTime.now());

        // Mapper les collections
        if (dto.getEducations() != null) {
            cv.setEducations(dto.getEducations().stream()
                    .map(this::educationToEntity)
                    .collect(Collectors.toList()));
        }

        if (dto.getExperiences() != null) {
            cv.setExperiences(dto.getExperiences().stream()
                    .map(this::experienceToEntity)
                    .collect(Collectors.toList()));
        }

        if (dto.getSkills() != null) {
            cv.setSkills(dto.getSkills().stream()
                    .map(this::skillToEntity)
                    .collect(Collectors.toList()));
        }

        if (dto.getLanguages() != null) {
            cv.setLanguages(dto.getLanguages().stream()
                    .map(this::languageToEntity)
                    .collect(Collectors.toList()));
        }

        return cv;
    }

    // ==================== EDUCATION MAPPING ====================

    /**
     * Convertit une entité Education en EducationDTO
     * @param education Entité Education
     * @return EducationDTO
     */
    public EducationDTO educationToDTO(Education education) {
        if (education == null) {
            return null;
        }

        return EducationDTO.builder()
                .id(education.getId())
                .degree(education.getDegree())
                .institution(education.getInstitution())
                .department(education.getDepartment())
                .location(education.getLocation())
                .startDate(education.getStartDate())
                .endDate(education.getEndDate())
                .description(education.getDescription())
                .displayOrder(education.getDisplayOrder())
                .build();
    }

    /**
     * Convertit un EducationDTO en entité Education
     * @param dto EducationDTO
     * @return Entité Education
     */
    public Education educationToEntity(EducationDTO dto) {
        if (dto == null) {
            return null;
        }

        Education education = new Education();
        education.setId(dto.getId());
        education.setDegree(dto.getDegree());
        education.setInstitution(dto.getInstitution());
        education.setDepartment(dto.getDepartment());
        education.setLocation(dto.getLocation());
        education.setStartDate(dto.getStartDate());
        education.setEndDate(dto.getEndDate());
        education.setDescription(dto.getDescription());
        education.setDisplayOrder(dto.getDisplayOrder());

        return education;
    }

    // ==================== EXPERIENCE MAPPING ====================

    /**
     * Convertit une entité Experience en ExperienceDTO
     * @param experience Entité Experience
     * @return ExperienceDTO
     */
    public ExperienceDTO experienceToDTO(Experience experience) {
        if (experience == null) {
            return null;
        }

        return ExperienceDTO.builder()
                .id(experience.getId())
                .position(experience.getPosition())
                .company(experience.getCompany())
                .location(experience.getLocation())
                .startDate(experience.getStartDate())
                .endDate(experience.getEndDate())
                .current(experience.getCurrent())
                .description(experience.getDescription())
                .responsibilities(experience.getResponsibilities())
                .displayOrder(experience.getDisplayOrder())
                .build();
    }

    /**
     * Convertit un ExperienceDTO en entité Experience
     * @param dto ExperienceDTO
     * @return Entité Experience
     */
    public Experience experienceToEntity(ExperienceDTO dto) {
        if (dto == null) {
            return null;
        }

        Experience experience = new Experience();
        experience.setId(dto.getId());
        experience.setPosition(dto.getPosition());
        experience.setCompany(dto.getCompany());
        experience.setLocation(dto.getLocation());
        experience.setStartDate(dto.getStartDate());
        experience.setEndDate(dto.getEndDate());
        experience.setCurrent(dto.getCurrent());
        experience.setDescription(dto.getDescription());
        experience.setResponsibilities(dto.getResponsibilities());
        experience.setDisplayOrder(dto.getDisplayOrder());

        return experience;
    }

    // ==================== SKILL MAPPING ====================

    /**
     * Convertit une entité Skill en SkillDTO
     * @param skill Entité Skill
     * @return SkillDTO
     */
    public SkillDTO skillToDTO(Skill skill) {
        if (skill == null) {
            return null;
        }

        return SkillDTO.builder()
                .id(skill.getId())
                .name(skill.getName())
                .level(skill.getLevel())
                .category(skill.getCategory())
                .displayOrder(skill.getDisplayOrder())
                .build();
    }

    /**
     * Convertit un SkillDTO en entité Skill
     * @param dto SkillDTO
     * @return Entité Skill
     */
    public Skill skillToEntity(SkillDTO dto) {
        if (dto == null) {
            return null;
        }

        Skill skill = new Skill();
        skill.setId(dto.getId());
        skill.setName(dto.getName());
        skill.setLevel(dto.getLevel());
        skill.setCategory(dto.getCategory());
        skill.setDisplayOrder(dto.getDisplayOrder());

        return skill;
    }

    // ==================== LANGUAGE MAPPING ====================

    /**
     * Convertit une entité Language en LanguageDTO
     * @param language Entité Language
     * @return LanguageDTO
     */
    public LanguageDTO languageToDTO(Language language) {
        if (language == null) {
            return null;
        }

        return LanguageDTO.builder()
                .id(language.getId())
                .name(language.getName())
                .level(language.getLevel())
                .displayOrder(language.getDisplayOrder())
                .build();
    }

    /**
     * Convertit un LanguageDTO en entité Language
     * @param dto LanguageDTO
     * @return Entité Language
     */
    public Language languageToEntity(LanguageDTO dto) {
        if (dto == null) {
            return null;
        }

        Language language = new Language();
        language.setId(dto.getId());
        language.setName(dto.getName());
        language.setLevel(dto.getLevel());
        language.setDisplayOrder(dto.getDisplayOrder());

        return language;
    }

    // ==================== COLLECTIONS MAPPING ====================

    /**
     * Convertit une liste d'entités Education en liste de DTOs
     * @param educations Liste d'entités
     * @return Liste de DTOs
     */
    public List<EducationDTO> educationsToDTOs(List<Education> educations) {
        if (educations == null) {
            return null;
        }
        return educations.stream()
                .map(this::educationToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Convertit une liste de DTOs Education en liste d'entités
     * @param educationDTOs Liste de DTOs
     * @return Liste d'entités
     */
    public List<Education> educationsToEntities(List<EducationDTO> educationDTOs) {
        if (educationDTOs == null) {
            return null;
        }
        return educationDTOs.stream()
                .map(this::educationToEntity)
                .collect(Collectors.toList());
    }

    /**
     * Convertit une liste d'entités Experience en liste de DTOs
     * @param experiences Liste d'entités
     * @return Liste de DTOs
     */
    public List<ExperienceDTO> experiencesToDTOs(List<Experience> experiences) {
        if (experiences == null) {
            return null;
        }
        return experiences.stream()
                .map(this::experienceToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Convertit une liste de DTOs Experience en liste d'entités
     * @param experienceDTOs Liste de DTOs
     * @return Liste d'entités
     */
    public List<Experience> experiencesToEntities(List<ExperienceDTO> experienceDTOs) {
        if (experienceDTOs == null) {
            return null;
        }
        return experienceDTOs.stream()
                .map(this::experienceToEntity)
                .collect(Collectors.toList());
    }

    /**
     * Convertit une liste d'entités Skill en liste de DTOs
     * @param skills Liste d'entités
     * @return Liste de DTOs
     */
    public List<SkillDTO> skillsToDTOs(List<Skill> skills) {
        if (skills == null) {
            return null;
        }
        return skills.stream()
                .map(this::skillToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Convertit une liste de DTOs Skill en liste d'entités
     * @param skillDTOs Liste de DTOs
     * @return Liste d'entités
     */
    public List<Skill> skillsToEntities(List<SkillDTO> skillDTOs) {
        if (skillDTOs == null) {
            return null;
        }
        return skillDTOs.stream()
                .map(this::skillToEntity)
                .collect(Collectors.toList());
    }

    /**
     * Convertit une liste d'entités Language en liste de DTOs
     * @param languages Liste d'entités
     * @return Liste de DTOs
     */
    public List<LanguageDTO> languagesToDTOs(List<Language> languages) {
        if (languages == null) {
            return null;
        }
        return languages.stream()
                .map(this::languageToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Convertit une liste de DTOs Language en liste d'entités
     * @param languageDTOs Liste de DTOs
     * @return Liste d'entités
     */
    public List<Language> languagesToEntities(List<LanguageDTO> languageDTOs) {
        if (languageDTOs == null) {
            return null;
        }
        return languageDTOs.stream()
                .map(this::languageToEntity)
                .collect(Collectors.toList());
    }

    // ==================== UTILITY METHODS ====================

    /**
     * Met à jour une entité CV avec les données d'un DTO
     * @param cv Entité à mettre à jour
     * @param dto DTO source
     */
    public void updateCvFromDTO(Cv cv, CvDTO dto) {
        if (cv == null || dto == null) {
            return;
        }

        cv.setTitle(dto.getTitle());
        cv.setSummary(dto.getSummary());
        cv.setWebsiteUrl(dto.getWebsiteUrl());
        cv.setLinkedinUrl(dto.getLinkedinUrl());
        cv.setResearchGateUrl(dto.getResearchGateUrl());
        cv.setOrcidId(dto.getOrcidId());
        //cv.setUpdatedAt(LocalDateTime.now());
    }

    /**
     * Met à jour une entité Education avec les données d'un DTO
     * @param education Entité à mettre à jour
     * @param dto DTO source
     */
    public void updateEducationFromDTO(Education education, EducationDTO dto) {
        if (education == null || dto == null) {
            return;
        }

        education.setDegree(dto.getDegree());
        education.setInstitution(dto.getInstitution());
        education.setDepartment(dto.getDepartment());
        education.setLocation(dto.getLocation());
        education.setStartDate(dto.getStartDate());
        education.setEndDate(dto.getEndDate());
        education.setDescription(dto.getDescription());
        education.setDisplayOrder(dto.getDisplayOrder());
    }

    /**
     * Met à jour une entité Experience avec les données d'un DTO
     * @param experience Entité à mettre à jour
     * @param dto DTO source
     */
    public void updateExperienceFromDTO(Experience experience, ExperienceDTO dto) {
        if (experience == null || dto == null) {
            return;
        }

        experience.setPosition(dto.getPosition());
        experience.setCompany(dto.getCompany());
        experience.setLocation(dto.getLocation());
        experience.setStartDate(dto.getStartDate());
        experience.setEndDate(dto.getEndDate());
        experience.setCurrent(dto.getCurrent());
        experience.setDescription(dto.getDescription());
        experience.setResponsibilities(dto.getResponsibilities());
        experience.setDisplayOrder(dto.getDisplayOrder());
    }

    /**
     * Met à jour une entité Skill avec les données d'un DTO
     * @param skill Entité à mettre à jour
     * @param dto DTO source
     */
    public void updateSkillFromDTO(Skill skill, SkillDTO dto) {
        if (skill == null || dto == null) {
            return;
        }

        skill.setName(dto.getName());
        skill.setLevel(dto.getLevel());
        skill.setCategory(dto.getCategory());
        skill.setDisplayOrder(dto.getDisplayOrder());
    }

    /**
     * Met à jour une entité Language avec les données d'un DTO
     * @param language Entité à mettre à jour
     * @param dto DTO source
     */
    public void updateLanguageFromDTO(Language language, LanguageDTO dto) {
        if (language == null || dto == null) {
            return;
        }

        language.setName(dto.getName());
        language.setLevel(dto.getLevel());
        language.setDisplayOrder(dto.getDisplayOrder());
    }

    /**
     * Calcule le score de complétude d'un CV
     * @param cv CV à évaluer
     * @return Score entre 0 et 100
     */
    private int calculateCompletenessScore(CvDTO cv) {
        int score = 0;
        int maxScore = 100;

        // Informations de base (40 points)
        if (cv.getTitle() != null && !cv.getTitle().trim().isEmpty()) score += 10;
        if (cv.getSummary() != null && cv.getSummary().length() > 50) score += 30;

        // Sections principales (50 points)
        if (cv.getEducations() != null && !cv.getEducations().isEmpty()) score += 15;
        if (cv.getExperiences() != null && !cv.getExperiences().isEmpty()) score += 20;
        if (cv.getSkills() != null && !cv.getSkills().isEmpty()) score += 10;
        if (cv.getLanguages() != null && !cv.getLanguages().isEmpty()) score += 5;

        // Liens professionnels (10 points)
        if (cv.getOrcidId() != null && !cv.getOrcidId().trim().isEmpty()) score += 5;
        if (cv.getWebsiteUrl() != null && !cv.getWebsiteUrl().trim().isEmpty()) score += 3;
        if (cv.getLinkedinUrl() != null && !cv.getLinkedinUrl().trim().isEmpty()) score += 2;

        return Math.min(score, maxScore);
    }

    /**
     * Valide la cohérence des données d'un CV
     * @param cv CV à valider
     * @return Liste des erreurs trouvées
     */
    public List<String> validateCvData(CvDTO cv) {
        List<String> errors = new ArrayList<>();

        if (cv == null) {
            errors.add("CV ne peut pas être null");
            return errors;
        }

        // Validation des informations de base
        if (cv.getTitle() == null || cv.getTitle().trim().isEmpty()) {
            errors.add("Le titre du CV est obligatoire");
        }

        // Validation des formations
        if (cv.getEducations() != null) {
            for (int i = 0; i < cv.getEducations().size(); i++) {
                EducationDTO education = cv.getEducations().get(i);
                validateEducation(education, i, errors);
            }
        }

        // Validation des expériences
        if (cv.getExperiences() != null) {
            for (int i = 0; i < cv.getExperiences().size(); i++) {
                ExperienceDTO experience = cv.getExperiences().get(i);
                validateExperience(experience, i, errors);
            }
        }

        // Validation des compétences
        if (cv.getSkills() != null) {
            for (int i = 0; i < cv.getSkills().size(); i++) {
                SkillDTO skill = cv.getSkills().get(i);
                validateSkill(skill, i, errors);
            }
        }

        // Validation des langues
        if (cv.getLanguages() != null) {
            for (int i = 0; i < cv.getLanguages().size(); i++) {
                LanguageDTO language = cv.getLanguages().get(i);
                validateLanguage(language, i, errors);
            }
        }

        return errors;
    }

    /**
     * Valide une formation
     * @param education Formation à valider
     * @param index Index dans la liste
     * @param errors Liste des erreurs
     */
    private void validateEducation(EducationDTO education, int index, List<String> errors) {
        String prefix = "Formation #" + (index + 1) + ": ";

        if (education.getDegree() == null || education.getDegree().trim().isEmpty()) {
            errors.add(prefix + "Le diplôme est obligatoire");
        }

        if (education.getInstitution() == null || education.getInstitution().trim().isEmpty()) {
            errors.add(prefix + "L'établissement est obligatoire");
        }

        if (education.getStartDate() == null || education.getStartDate().trim().isEmpty()) {
            errors.add(prefix + "La date de début est obligatoire");
        }

        if (education.getDisplayOrder() == null || education.getDisplayOrder() < 0) {
            errors.add(prefix + "L'ordre d'affichage doit être un nombre positif");
        }
    }

    /**
     * Valide une expérience
     * @param experience Expérience à valider
     * @param index Index dans la liste
     * @param errors Liste des erreurs
     */
    private void validateExperience(ExperienceDTO experience, int index, List<String> errors) {
        String prefix = "Expérience #" + (index + 1) + ": ";

        if (experience.getPosition() == null || experience.getPosition().trim().isEmpty()) {
            errors.add(prefix + "Le poste est obligatoire");
        }

        if (experience.getCompany() == null || experience.getCompany().trim().isEmpty()) {
            errors.add(prefix + "L'entreprise/organisation est obligatoire");
        }

        if (experience.getStartDate() == null || experience.getStartDate().trim().isEmpty()) {
            errors.add(prefix + "La date de début est obligatoire");
        }

        if (experience.getDisplayOrder() == null || experience.getDisplayOrder() < 0) {
            errors.add(prefix + "L'ordre d'affichage doit être un nombre positif");
        }

        // Vérifier cohérence date de fin si pas en cours
        if (Boolean.FALSE.equals(experience.getCurrent()) &&
                (experience.getEndDate() == null || experience.getEndDate().trim().isEmpty())) {
            errors.add(prefix + "La date de fin est obligatoire si l'expérience n'est pas en cours");
        }
    }

    /**
     * Valide une compétence
     * @param skill Compétence à valider
     * @param index Index dans la liste
     * @param errors Liste des erreurs
     */
    private void validateSkill(SkillDTO skill, int index, List<String> errors) {
        String prefix = "Compétence #" + (index + 1) + ": ";

        if (skill.getName() == null || skill.getName().trim().isEmpty()) {
            errors.add(prefix + "Le nom de la compétence est obligatoire");
        }

        if (skill.getLevel() == null || skill.getLevel() < 1 || skill.getLevel() > 5) {
            errors.add(prefix + "Le niveau doit être compris entre 1 et 5");
        }

        if (skill.getDisplayOrder() == null || skill.getDisplayOrder() < 0) {
            errors.add(prefix + "L'ordre d'affichage doit être un nombre positif");
        }
    }

    /**
     * Valide une langue
     * @param language Langue à valider
     * @param index Index dans la liste
     * @param errors Liste des erreurs
     */
    private void validateLanguage(LanguageDTO language, int index, List<String> errors) {
        String prefix = "Langue #" + (index + 1) + ": ";

        if (language.getName() == null || language.getName().trim().isEmpty()) {
            errors.add(prefix + "Le nom de la langue est obligatoire");
        }

        if (language.getLevel() == null || language.getLevel().trim().isEmpty()) {
            errors.add(prefix + "Le niveau est obligatoire");
        } else {
            String level = language.getLevel().toUpperCase();
            if (!Arrays.asList("A1", "A2", "B1", "B2", "C1", "C2").contains(level)) {
                errors.add(prefix + "Le niveau doit être A1, A2, B1, B2, C1 ou C2");
            }
        }

        if (language.getDisplayOrder() == null || language.getDisplayOrder() < 0) {
            errors.add(prefix + "L'ordre d'affichage doit être un nombre positif");
        }
    }

    /**
     * Clone un CV DTO (copie profonde)
     * @param source CV source
     * @return Copie du CV
     */
    public CvDTO cloneCvDTO(CvDTO source) {
        if (source == null) {
            return null;
        }

        CvDTO clone = CvDTO.builder()
                .title(source.getTitle())
                .summary(source.getSummary())
                .websiteUrl(source.getWebsiteUrl())
                .linkedinUrl(source.getLinkedinUrl())
                .researchGateUrl(source.getResearchGateUrl())
                .orcidId(source.getOrcidId())
                .build();

        // Cloner les collections
        if (source.getEducations() != null) {
            clone.setEducations(source.getEducations().stream()
                    .map(this::cloneEducationDTO)
                    .collect(Collectors.toList()));
        }

        if (source.getExperiences() != null) {
            clone.setExperiences(source.getExperiences().stream()
                    .map(this::cloneExperienceDTO)
                    .collect(Collectors.toList()));
        }

        if (source.getSkills() != null) {
            clone.setSkills(source.getSkills().stream()
                    .map(this::cloneSkillDTO)
                    .collect(Collectors.toList()));
        }

        if (source.getLanguages() != null) {
            clone.setLanguages(source.getLanguages().stream()
                    .map(this::cloneLanguageDTO)
                    .collect(Collectors.toList()));
        }

        return clone;
    }

    /**
     * Clone un EducationDTO
     */
    private EducationDTO cloneEducationDTO(EducationDTO source) {
        return EducationDTO.builder()
                .degree(source.getDegree())
                .institution(source.getInstitution())
                .department(source.getDepartment())
                .location(source.getLocation())
                .startDate(source.getStartDate())
                .endDate(source.getEndDate())
                .description(source.getDescription())
                .displayOrder(source.getDisplayOrder())
                .build();
    }

    /**
     * Clone un ExperienceDTO
     */
    private ExperienceDTO cloneExperienceDTO(ExperienceDTO source) {
        return ExperienceDTO.builder()
                .position(source.getPosition())
                .company(source.getCompany())
                .location(source.getLocation())
                .startDate(source.getStartDate())
                .endDate(source.getEndDate())
                .current(source.getCurrent())
                .description(source.getDescription())
                .responsibilities(source.getResponsibilities() != null ?
                        new ArrayList<>(source.getResponsibilities()) : null)
                .displayOrder(source.getDisplayOrder())
                .build();
    }

    /**
     * Clone un SkillDTO
     */
    private SkillDTO cloneSkillDTO(SkillDTO source) {
        return SkillDTO.builder()
                .name(source.getName())
                .level(source.getLevel())
                .category(source.getCategory())
                .displayOrder(source.getDisplayOrder())
                .build();
    }

    /**
     * Clone un LanguageDTO
     */
    private LanguageDTO cloneLanguageDTO(LanguageDTO source) {
        return LanguageDTO.builder()
                .name(source.getName())
                .level(source.getLevel())
                .displayOrder(source.getDisplayOrder())
                .build();
    }
}