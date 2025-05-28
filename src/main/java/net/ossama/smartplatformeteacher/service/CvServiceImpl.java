package net.ossama.smartplatformeteacher.service;

import net.ossama.smartplatformeteacher.DTO.*;
import net.ossama.smartplatformeteacher.DTO.CV.*;
import net.ossama.smartplatformeteacher.Model.Cv.Cv;
import net.ossama.smartplatformeteacher.Model.Cv.Education;
import net.ossama.smartplatformeteacher.Model.Cv.Experience;
import net.ossama.smartplatformeteacher.Model.Cv.Skill;
import net.ossama.smartplatformeteacher.Model.Cv.Language;
import net.ossama.smartplatformeteacher.Model.User.User;
import net.ossama.smartplatformeteacher.repository.CV.CVRepository;
import net.ossama.smartplatformeteacher.repository.UserRepository;
import net.ossama.smartplatformeteacher.repository.PublicationRepository;
import net.ossama.smartplatformeteacher.repository.CV.EducationRepository;
import net.ossama.smartplatformeteacher.repository.CV.ExperienceRepository;
import net.ossama.smartplatformeteacher.repository.CV.SkillRepository;
import net.ossama.smartplatformeteacher.repository.CV.LanguageRepository;
//import net.ossama.smartplatformeteacher.service.ExternalApiService;
import net.ossama.smartplatformeteacher.mapper.CvMapper;

import net.ossama.smartplatformeteacher.service.CVService;


import net.ossama.smartplatformeteacher.service.cv.AIContentGenerationCVService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class CvServiceImpl implements CVService {

    @Autowired
    private CVRepository cvRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PublicationRepository publicationRepository;

    @Autowired
    private EducationRepository educationRepository;

    @Autowired
    private ExperienceRepository experienceRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private LanguageRepository languageRepository;

    @Autowired
    private AIContentGenerationCVService aiContentGenerationService;

/*    @Autowired
    private ExternalApiService externalApiService;*/

    @Autowired
    private CvMapper cvMapper;

    // ==================== CV CRUD ====================

    @Override
    @Transactional()
    public CvDTO getCvByUserId(Long userId) {
        Optional<Cv> cvOptional = cvRepository.findByUserId(userId);

        if (cvOptional.isPresent()) {
            return cvMapper.toDTO(cvOptional.get());
        } else {
            // Créer un CV vide si n'existe pas
            return createEmptyCvForUser(userId);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public CvDTO getCvById(Long cvId) {
        Cv cv = cvRepository.findById(cvId)
                .orElseThrow(() -> new RuntimeException("CV non trouvé avec l'ID: " + cvId));
        return cvMapper.toDTO(cv);
    }

    @Override
    @Transactional
    public CvDTO saveOrUpdateCv(CvDTO cvDTO, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Cv cv;
        Optional<Cv> existingCv = cvRepository.findByUserId(userId);

        if (existingCv.isPresent()) {
            cv = existingCv.get();
            // Mettre à jour les champs
            cv.setTitle(cvDTO.getTitle());
            cv.setSummary(cvDTO.getSummary());
            cv.setWebsiteUrl(cvDTO.getWebsiteUrl());
            cv.setLinkedinUrl(cvDTO.getLinkedinUrl());
            cv.setResearchGateUrl(cvDTO.getResearchGateUrl());
            cv.setOrcidId(cvDTO.getOrcidId());
        } else {
            cv = cvMapper.toEntity(cvDTO);
            cv.setUser(user);
        }

        //cv.setUpdatedAt(LocalDateTime.now());
        cv = cvRepository.save(cv);

        return cvMapper.toDTO(cv);
    }

    @Override
    public CvDTO updateCv(Long cvId, CvDTO cvDTO) {
        Cv cv = cvRepository.findById(cvId)
                .orElseThrow(() -> new RuntimeException("CV non trouvé"));

        // Mettre à jour les champs
        cv.setTitle(cvDTO.getTitle());
        cv.setSummary(cvDTO.getSummary());
        cv.setWebsiteUrl(cvDTO.getWebsiteUrl());
        cv.setLinkedinUrl(cvDTO.getLinkedinUrl());
        cv.setResearchGateUrl(cvDTO.getResearchGateUrl());
        cv.setOrcidId(cvDTO.getOrcidId());
        //cv.setUpdatedAt(LocalDateTime.now());

        cv = cvRepository.save(cv);
        return cvMapper.toDTO(cv);
    }

    @Override
    public void deleteCv(Long cvId) {
        if (!cvRepository.existsById(cvId)) {
            throw new RuntimeException("CV non trouvé");
        }
        cvRepository.deleteById(cvId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isCvOwnedByUser(Long cvId, Long userId) {
        return cvRepository.existsByIdAndUserId(cvId, userId);
    }


    // ==================== EDUCATION SECTION ====================

    @Override
    public EducationDTO addEducation(Long cvId, EducationDTO educationDTO) {
        Cv cv = cvRepository.findById(cvId)
                .orElseThrow(() -> new RuntimeException("CV non trouvé"));

        Education education = new Education();
        education.setDegree(educationDTO.getDegree());
        education.setInstitution(educationDTO.getInstitution());
        education.setDepartment(educationDTO.getDepartment());
        education.setLocation(educationDTO.getLocation());
        education.setStartDate(educationDTO.getStartDate());
        education.setEndDate(educationDTO.getEndDate());
        education.setDescription(educationDTO.getDescription());
        education.setDisplayOrder(educationDTO.getDisplayOrder());

        education = educationRepository.save(education);
        cv.getEducations().add(education);
        cvRepository.save(cv);

        return cvMapper.educationToDTO(education);
    }

    @Override
    public EducationDTO updateEducation(Long educationId, EducationDTO educationDTO) {
        Education education = educationRepository.findById(educationId)
                .orElseThrow(() -> new RuntimeException("Formation non trouvée"));

        education.setDegree(educationDTO.getDegree());
        education.setInstitution(educationDTO.getInstitution());
        education.setDepartment(educationDTO.getDepartment());
        education.setLocation(educationDTO.getLocation());
        education.setStartDate(educationDTO.getStartDate());
        education.setEndDate(educationDTO.getEndDate());
        education.setDescription(educationDTO.getDescription());
        education.setDisplayOrder(educationDTO.getDisplayOrder());

        education = educationRepository.save(education);
        return cvMapper.educationToDTO(education);
    }

    @Override
    public void deleteEducation(Long educationId) {
        if (!educationRepository.existsById(educationId)) {
            throw new RuntimeException("Formation non trouvée");
        }
        educationRepository.deleteById(educationId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EducationDTO> getEducationsByCvId(Long cvId) {
        Cv cv = cvRepository.findById(cvId)
                .orElseThrow(() -> new RuntimeException("CV non trouvé"));

        return cv.getEducations().stream()
                .sorted(Comparator.comparing(Education::getDisplayOrder))
                .map(cvMapper::educationToDTO)
                .collect(Collectors.toList());
    }



    // ==================== EXPERIENCE SECTION ====================

    @Override
    public ExperienceDTO addExperience(Long cvId, ExperienceDTO experienceDTO) {
        Cv cv = cvRepository.findById(cvId)
                .orElseThrow(() -> new RuntimeException("CV non trouvé"));

        Experience experience = new Experience();
        experience.setPosition(experienceDTO.getPosition());
        experience.setCompany(experienceDTO.getCompany());
        experience.setLocation(experienceDTO.getLocation());
        experience.setStartDate(experienceDTO.getStartDate());
        experience.setEndDate(experienceDTO.getEndDate());
        experience.setCurrent(experienceDTO.getCurrent());
        experience.setDescription(experienceDTO.getDescription());
        experience.setResponsibilities(experienceDTO.getResponsibilities());
        experience.setDisplayOrder(experienceDTO.getDisplayOrder());

        experience = experienceRepository.save(experience);
        cv.getExperiences().add(experience);
        cvRepository.save(cv);

        return cvMapper.experienceToDTO(experience);
    }

    @Override
    public ExperienceDTO updateExperience(Long experienceId, ExperienceDTO experienceDTO) {
        Experience experience = experienceRepository.findById(experienceId)
                .orElseThrow(() -> new RuntimeException("Expérience non trouvée"));

        experience.setPosition(experienceDTO.getPosition());
        experience.setCompany(experienceDTO.getCompany());
        experience.setLocation(experienceDTO.getLocation());
        experience.setStartDate(experienceDTO.getStartDate());
        experience.setEndDate(experienceDTO.getEndDate());
        experience.setCurrent(experienceDTO.getCurrent());
        experience.setDescription(experienceDTO.getDescription());
        experience.setResponsibilities(experienceDTO.getResponsibilities());
        experience.setDisplayOrder(experienceDTO.getDisplayOrder());

        experience = experienceRepository.save(experience);
        return cvMapper.experienceToDTO(experience);
    }

    @Override
    public void deleteExperience(Long experienceId) {
        if (!experienceRepository.existsById(experienceId)) {
            throw new RuntimeException("Expérience non trouvée");
        }
        experienceRepository.deleteById(experienceId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExperienceDTO> getExperiencesByCvId(Long cvId) {
        Cv cv = cvRepository.findById(cvId)
                .orElseThrow(() -> new RuntimeException("CV non trouvé"));

        return cv.getExperiences().stream()
                .sorted(Comparator.comparing(Experience::getDisplayOrder))
                .map(cvMapper::experienceToDTO)
                .collect(Collectors.toList());
    }


    // ==================== SKILL SECTION ====================

    @Override
    public SkillDTO addSkill(Long cvId, SkillDTO skillDTO) {
        Cv cv = cvRepository.findById(cvId)
                .orElseThrow(() -> new RuntimeException("CV non trouvé"));

        Skill skill = new Skill();
        skill.setName(skillDTO.getName());
        skill.setLevel(skillDTO.getLevel());
        skill.setCategory(skillDTO.getCategory());
        skill.setDisplayOrder(skillDTO.getDisplayOrder());

        skill = skillRepository.save(skill);
        cv.getSkills().add(skill);
        cvRepository.save(cv);

        return cvMapper.skillToDTO(skill);
    }

    @Override
    public SkillDTO updateSkill(Long skillId, SkillDTO skillDTO) {
        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new RuntimeException("Compétence non trouvée"));

        skill.setName(skillDTO.getName());
        skill.setLevel(skillDTO.getLevel());
        skill.setCategory(skillDTO.getCategory());
        skill.setDisplayOrder(skillDTO.getDisplayOrder());

        skill = skillRepository.save(skill);
        return cvMapper.skillToDTO(skill);
    }

    @Override
    public void deleteSkill(Long skillId) {
        if (!skillRepository.existsById(skillId)) {
            throw new RuntimeException("Compétence non trouvée");
        }
        skillRepository.deleteById(skillId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SkillDTO> getSkillsByCvId(Long cvId) {
        Cv cv = cvRepository.findById(cvId)
                .orElseThrow(() -> new RuntimeException("CV non trouvé"));

        return cv.getSkills().stream()
                .sorted(Comparator.comparing(Skill::getDisplayOrder))
                .map(cvMapper::skillToDTO)
                .collect(Collectors.toList());
    }


    // ==================== LANGUAGE SECTION ====================

    @Override
    public LanguageDTO addLanguage(Long cvId, LanguageDTO languageDTO) {
        Cv cv = cvRepository.findById(cvId)
                .orElseThrow(() -> new RuntimeException("CV non trouvé"));

        Language language = new Language();
        language.setName(languageDTO.getName());
        language.setLevel(languageDTO.getLevel());
        language.setDisplayOrder(languageDTO.getDisplayOrder());

        language = languageRepository.save(language);
        cv.getLanguages().add(language);
        cvRepository.save(cv);

        return cvMapper.languageToDTO(language);
    }

    @Override
    public LanguageDTO updateLanguage(Long languageId, LanguageDTO languageDTO) {
        Language language = languageRepository.findById(languageId)
                .orElseThrow(() -> new RuntimeException("Langue non trouvée"));

        language.setName(languageDTO.getName());
        language.setLevel(languageDTO.getLevel());
        language.setDisplayOrder(languageDTO.getDisplayOrder());

        language = languageRepository.save(language);
        return cvMapper.languageToDTO(language);
    }

    @Override
    public void deleteLanguage(Long languageId) {
        if (!languageRepository.existsById(languageId)) {
            throw new RuntimeException("Langue non trouvée");
        }
        languageRepository.deleteById(languageId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LanguageDTO> getLanguagesByCvId(Long cvId) {
        Cv cv = cvRepository.findById(cvId)
                .orElseThrow(() -> new RuntimeException("CV non trouvé"));

        return cv.getLanguages().stream()
                .sorted(Comparator.comparing(Language::getDisplayOrder))
                .map(cvMapper::languageToDTO)
                .collect(Collectors.toList());
    }

    // ==================== IMPORT/EXPORT ====================

    @Override
    public CvDTO importFromExternalSource(Long userId, String source, String identifier) {
        Cv cv = cvRepository.findByUserId(userId)
                .orElseGet(() -> createEmptyCvForUserEntity(userId));

        switch (source.toUpperCase()) {
            case "HAL":
                importFromHAL(cv.getId(), identifier);
                break;
            case "ORCID":
                importFromORCID(cv.getId(), identifier);
                break;
            case "RESEARCHGATE":
                importFromResearchGate(cv.getId(), identifier);
                break;
            default:
                throw new RuntimeException("Source d'import non supportée: " + source);
        }

        return cvMapper.toDTO(cv);
    }

    @Override
    public int importFromHAL(Long cvId, String halId) {
        return 0;
    }

    @Override
    public CvDTO importFromORCID(Long cvId, String orcidId) {
        return null;
    }

    @Override
    public CvDTO importFromResearchGate(Long cvId, String researchGateId) {
        return null;
    }

    @Override
    public byte[] exportCV(Long cvId, String format) {
        return new byte[0];
    }

    /*
        @Override
        public int importFromHAL(Long cvId, String halId) {
            try {
                Map<String, Object> halData = externalApiService.fetchFromHAL(halId);
                // Logique d'import depuis HAL
                return processHalImport(cvId, halData);
            } catch (Exception e) {
                throw new RuntimeException("Erreur lors de l'import HAL: " + e.getMessage());
            }
        }

        @Override
        public CvDTO importFromORCID(Long cvId, String orcidId) {
            try {
                Map<String, Object> orcidData = externalApiService.fetchFromORCID(orcidId);
                processOrcidImport(cvId, orcidData);

                Cv cv = cvRepository.findById(cvId)
                        .orElseThrow(() -> new RuntimeException("CV non trouvé"));
                return cvMapper.toDTO(cv);
            } catch (Exception e) {
                throw new RuntimeException("Erreur lors de l'import ORCID: " + e.getMessage());
            }
        }

        @Override
        public CvDTO importFromResearchGate(Long cvId, String researchGateId) {
            try {
                Map<String, Object> rgData = externalApiService.fetchFromResearchGate(researchGateId);
                processResearchGateImport(cvId, rgData);

                Cv cv = cvRepository.findById(cvId)
                        .orElseThrow(() -> new RuntimeException("CV non trouvé"));
                return cvMapper.toDTO(cv);
            } catch (Exception e) {
                throw new RuntimeException("Erreur lors de l'import ResearchGate: " + e.getMessage());
            }
        }

        @Override
        public byte[] exportCV(Long cvId, String format) {
            switch (format.toLowerCase()) {
                case "pdf":
                    return exportToPDF(cvId);
                case "docx":
                    return exportToDOCX(cvId);
                case "html":
                    return exportToHTML(cvId).getBytes();
                default:
                    throw new RuntimeException("Format d'export non supporté: " + format);
            }
        }
    */
    @Override
    public byte[] exportToPDF(Long cvId) {
        // Implémentation export PDF
        CvDTO cv = getCvById(cvId);
        // Utiliser une bibliothèque comme iText ou Flying Saucer
        return new byte[0]; // Placeholder
    }

    @Override
    public byte[] exportToDOCX(Long cvId) {
        // Implémentation export DOCX
        CvDTO cv = getCvById(cvId);
        // Utiliser Apache POI
        return new byte[0]; // Placeholder
    }

    @Override
    public String exportToHTML(Long cvId) {
        CvDTO cv = getCvById(cvId);
        // Générer HTML à partir du template
        return generateHtmlFromTemplate(cv);
    }

    // ==================== IA FEATURES ====================

    @Override
    public String generateAISummary(Long cvId) {
        CvDTO cv = getCvById(cvId);
        String prompt = buildSummaryPrompt(cv);
        return aiContentGenerationService.generateContent(prompt);
    }

    @Override
    public String enhanceContent(Long cvId, String section, String content) {
        String prompt = buildEnhancementPrompt(section, content);
        return aiContentGenerationService.generateContent(prompt);
    }

    @Override
    public String generateExperienceDescription(Long experienceId) {
        Experience experience = experienceRepository.findById(experienceId)
                .orElseThrow(() -> new RuntimeException("Expérience non trouvée"));

        String prompt = buildExperiencePrompt(experience);
        return aiContentGenerationService.generateContent(prompt);
    }

    @Override
    public String generateEducationDescription(Long educationId) {
        Education education = educationRepository.findById(educationId)
                .orElseThrow(() -> new RuntimeException("Formation non trouvée"));

        String prompt = buildEducationPrompt(education);
        return aiContentGenerationService.generateContent(prompt);
    }

    @Override
    public List<String> getSuggestions(Long cvId) {
        CvDTO cv = getCvById(cvId);
        return generateCvSuggestions(cv);
    }

    @Override
    public List<String> generateKeywords(Long cvId) {
        CvDTO cv = getCvById(cvId);
        String prompt = "Génère des mots-clés pertinents pour ce CV académique: " + cv.getSummary();
        String keywords = aiContentGenerationService.generateContent(prompt);
        return Arrays.asList(keywords.split(","));
    }

    @Override
    public int calculateCompletenessScore(Long cvId) {
        CvDTO cv = getCvById(cvId);
        int score = 0;
        int maxScore = 100;

        // Calculer le score basé sur les sections complétées
        if (cv.getSummary() != null && !cv.getSummary().isEmpty()) score += 20;
        if (cv.getEducations() != null && !cv.getEducations().isEmpty()) score += 20;
        if (cv.getExperiences() != null && !cv.getExperiences().isEmpty()) score += 20;
        if (cv.getSkills() != null && !cv.getSkills().isEmpty()) score += 15;
        if (cv.getLanguages() != null && !cv.getLanguages().isEmpty()) score += 10;
        if (cv.getOrcidId() != null) score += 10;
        if (cv.getWebsiteUrl() != null) score += 5;

        return Math.min(score, maxScore);
    }

    @Override
    public List<Map<String, Object>> getAvailableTemplates() {
        return List.of();
    }

    @Override
    public CvDTO applyTemplate(Long cvId, Long templateId) {
        return null;
    }

    @Override
    public List<Map<String, Object>> getTemplatesByField(String academicField) {
        return List.of();
    }

    // ==================== VALIDATION ====================

    @Override
    public Map<String, Object> validateCV(Long cvId) {
        Map<String, Object> result = new HashMap<>();

        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        errors.addAll(validateDates(cvId));
        warnings.addAll(findMissingInformation(cvId));
        warnings.addAll(checkConsistency(cvId));

        result.put("isValid", errors.isEmpty());
        result.put("errors", errors);
        result.put("warnings", warnings);
        result.put("completenessScore", calculateCompletenessScore(cvId));

        return result;
    }

    @Override
    public List<String> validateDates(Long cvId) {
        List<String> errors = new ArrayList<>();
        CvDTO cv = getCvById(cvId);

        // Valider les dates des formations
        for (EducationDTO education : cv.getEducations()) {
            if (education.getStartDate() != null && education.getEndDate() != null) {
                // Logique de validation des dates
                // if (startDate.isAfter(endDate)) errors.add("Dates incohérentes pour " + education.getDegree());
            }
        }

        return errors;
    }

    @Override
    public List<String> findMissingInformation(Long cvId) {
        List<String> missing = new ArrayList<>();
        CvDTO cv = getCvById(cvId);

        if (cv.getSummary() == null || cv.getSummary().isEmpty()) {
            missing.add("Résumé professionnel manquant");
        }
        if (cv.getEducations().isEmpty()) {
            missing.add("Aucune formation renseignée");
        }
        if (cv.getExperiences().isEmpty()) {
            missing.add("Aucune expérience renseignée");
        }

        return missing;
    }

    @Override
    public List<String> checkConsistency(Long cvId) {
        List<String> issues = new ArrayList<>();
        // Logique de vérification de cohérence
        return issues;
    }

    @Override
    public Map<String, Object> generateStatistics(Long cvId) {
        return Map.of();
    }

    @Override
    public int calculateTotalExperienceYears(Long cvId) {
        return 0;
    }

    @Override
    public Map<String, Integer> countPublicationsByType(Long cvId) {
        return Map.of();
    }

    @Override
    public Map<String, List<String>> searchInCV(Long cvId, String keyword) {
        return Map.of();
    }

    @Override
    public List<ExperienceDTO> filterExperiencesByPeriod(Long cvId, int startYear, int endYear) {
        return List.of();
    }

    @Override
    public List<EducationDTO> filterEducationsByLevel(Long cvId, String level) {
        return List.of();
    }

    @Override
    public void shareCVWithUsers(Long cvId, List<Long> userIds, String permissions) {

    }

    @Override
    public void revokeCVAccess(Long cvId, List<Long> userIds) {

    }

    @Override
    public List<Map<String, Object>> getCVAccessList(Long cvId) {
        return List.of();
    }

    @Override
    public Long createCVBackup(Long cvId) {
        return 0L;
    }

    @Override
    public CvDTO restoreCVFromBackup(Long cvId, Long backupId) {
        return null;
    }

    @Override
    public List<Map<String, Object>> getCVHistory(Long cvId) {
        return List.of();
    }

    @Override
    public Map<String, Object> compareCVVersions(Long cvId, String version1, String version2) {
        return Map.of();
    }

    // ==================== HELPER METHODS ====================

    private CvDTO createEmptyCvForUser(Long userId) {
        Cv cv = createEmptyCvForUserEntity(userId);
        return cvMapper.toDTO(cv);
    }

    private Cv createEmptyCvForUserEntity(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Cv cv = new Cv();
        cv.setUser(user);
        cv.setTitle("CV de " + user.getFullName());
        //cv.setCreatedAt(LocalDateTime.now());
        //cv.setUpdatedAt(LocalDateTime.now());

        return cvRepository.save(cv);
    }

    private String buildSummaryPrompt(CvDTO cv) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Génère un résumé professionnel pour ce CV académique:\n");
        prompt.append("Formations: ").append(cv.getEducations().size()).append("\n");
        prompt.append("Expériences: ").append(cv.getExperiences().size()).append("\n");
        return prompt.toString();
    }

    private String buildEnhancementPrompt(String section, String content) {
        return String.format("Améliore le contenu suivant de la section %s:\n%s", section, content);
    }

    private String buildExperiencePrompt(Experience experience) {
        return String.format("Génère une description professionnelle pour ce poste: %s chez %s",
                experience.getPosition(), experience.getCompany());
    }

    private String buildEducationPrompt(Education education) {
        return String.format("Génère une description pour cette formation: %s à %s",
                education.getDegree(), education.getInstitution());
    }

    private List<String> generateCvSuggestions(CvDTO cv) {
        List<String> suggestions = new ArrayList<>();

        if (cv.getSummary() == null || cv.getSummary().length() < 100) {
            suggestions.add("Développez votre résumé professionnel");
        }
        if (cv.getSkills().size() < 5) {
            suggestions.add("Ajoutez plus de compétences techniques");
        }

        return suggestions;
    }

    private String generateHtmlFromTemplate(CvDTO cv) {
        // Template HTML basique
        return "<html><body><h1>" + cv.getTitle() + "</h1><p>" + cv.getSummary() + "</p></body></html>";
    }

    private int processHalImport(Long cvId, Map<String, Object> halData) {
        // Traiter les données HAL et les intégrer au CV
        return 0; // Nombre de publications importées
    }

    private void processOrcidImport(Long cvId, Map<String, Object> orcidData) {
        // Traiter les données ORCID
    }

    private void processResearchGateImport(Long cvId, Map<String, Object> rgData) {
        // Traiter les données ResearchGate
    }
}