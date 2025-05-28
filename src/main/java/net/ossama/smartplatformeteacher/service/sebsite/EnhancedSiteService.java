package net.ossama.smartplatformeteacher.service.sebsite;

import net.ossama.smartplatformeteacher.service.CourseService;
import net.ossama.smartplatformeteacher.service.PublicationService;
import net.ossama.smartplatformeteacher.service.UserService;
import net.ossama.smartplatformeteacher.service.WebsiteTemplateService;
import net.ossama.smartplatformeteacher.service.ai.AIContentGenerationServiceImpl;
import net.ossama.smartplatformeteacher.service.sebsite.WebsiteContentGeneratorService;
import net.ossama.smartplatformeteacher.DTO.site.SiteSettingsDTO;
import net.ossama.smartplatformeteacher.Model.User.User;
import net.ossama.smartplatformeteacher.Model.Site.SiteSettings;
import net.ossama.smartplatformeteacher.Model.Site.Section;
import net.ossama.smartplatformeteacher.Model.Site.WebsiteTemplate;
import net.ossama.smartplatformeteacher.Model.Publication;
import net.ossama.smartplatformeteacher.Model.Course.Course;
import net.ossama.smartplatformeteacher.mapper.SiteSettingsMapper;
import net.ossama.smartplatformeteacher.service.sebsite.StaticSiteGenerator;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
@Slf4j
public class EnhancedSiteService {

    private final SiteSettingsService siteSettingsService;
    private final WebsiteTemplateService templateService;
    private final PublicationService publicationService;
    private final CourseService courseService;
    private final StaticSiteGenerator staticSiteGenerator;
    private final ObjectMapper objectMapper;
    private final SiteSettingsMapper mapper;
    private final UserService userService;
    private final AIContentGenerationServiceImpl aiContentService;
    private final WebsiteContentGeneratorService websiteContentGenerator;

    @Autowired
    public EnhancedSiteService(SiteSettingsService siteSettingsService,
                               WebsiteTemplateService templateService,
                               PublicationService publicationService,
                               CourseService courseService,
                               StaticSiteGenerator staticSiteGenerator,
                               ObjectMapper objectMapper,
                               SiteSettingsMapper mapper,
                               UserService userService,
                               AIContentGenerationServiceImpl aiContentService,
                               WebsiteContentGeneratorService websiteContentGenerator) {
        this.siteSettingsService = siteSettingsService;
        this.templateService = templateService;
        this.publicationService = publicationService;
        this.courseService = courseService;
        this.staticSiteGenerator = staticSiteGenerator;
        this.objectMapper = objectMapper;
        this.mapper = mapper;
        this.userService = userService;
        this.aiContentService = aiContentService;
        this.websiteContentGenerator = websiteContentGenerator;
    }

    /**
     * Génère automatiquement un site web complet avec contenu IA
     */
    @Transactional
    public SiteSettingsDTO generateCompleteWebsite(Long userId, String templateName, boolean enhanceWithAI) {
        log.info("Génération complète de site web pour utilisateur {}", userId);

        // 1. Récupérer l'utilisateur et ses données
        User user = userService.getUserById(userId);
        List<Publication> publications = publicationService.getUserPublicationsSite(userId);
        List<Course> courses = courseService.getCoursesByUser(userId);

        // 2. Créer ou récupérer les paramètres de site
        SiteSettings settings = createOrUpdateSiteSettings(userId, templateName, enhanceWithAI);

        // 3. Générer le contenu intelligent si demandé
        if (enhanceWithAI) {
            enhanceAllSectionsWithAI(settings, user, publications, courses);
        }

        // 4. Sauvegarder les paramètres
        SiteSettings savedSettings = siteSettingsService.updateSiteSettings(userId, settings);

        log.info("Site web complet généré avec succès pour utilisateur {}", userId);
        return mapper.toDTO(savedSettings);
    }

    /**
     * Crée ou met à jour les paramètres de site avec le template spécifié
     */
    private SiteSettings createOrUpdateSiteSettings(Long userId, String templateName, boolean enhanceWithAI) {
        log.info("Création/mise à jour des paramètres de site pour utilisateur {}", userId);

        // Récupérer l'utilisateur
        User user = userService.getUserById(userId);

        // Récupérer les paramètres existants ou créer nouveaux
        SiteSettings settings = siteSettingsService.getSiteSettingsByUserId(userId);

        // Appliquer le template si spécifié
        if (templateName != null && !templateName.isEmpty()) {
            applyTemplate(settings, templateName);
        }

        // Définir si l'IA doit être utilisée
        settings.setEnhanceWithAI(enhanceWithAI);

        // S'assurer que les informations de base sont présentes
        if (settings.getSiteTitle() == null || settings.getSiteTitle().isEmpty()) {
            settings.setSiteTitle(user.getFullName() + " - Enseignant-Chercheur");
        }

        if (settings.getSiteDescription() == null || settings.getSiteDescription().isEmpty()) {
            settings.setSiteDescription("Site académique de " + user.getFullName());
        }

        return settings;
    }

    /**
     * Applique un template spécifique aux paramètres du site
     */
    private void applyTemplate(SiteSettings settings, String templateName) {
        log.info("Application du template: {}", templateName);

        try {
            // S'assurer que les templates par défaut existent
            templateService.createDefaultTemplates();

            // Essayer de récupérer le template depuis la base de données
            WebsiteTemplate template = templateService.getTemplateByCode(templateName);
            if (template != null) {
                settings.setTemplate(template.getCode());
                if (template.getDefaultColorScheme() != null) {
                    settings.setColorScheme(template.getDefaultColorScheme());
                }
                if (template.getDefaultTypography() != null) {
                    settings.setTypography(template.getDefaultTypography());
                }
                if (template.getDefaultLayout() != null) {
                    settings.setLayout(template.getDefaultLayout());
                }
                log.info("Template '{}' appliqué avec succès", templateName);
            } else {
                // Fallback avec template par défaut
                log.warn("Template {} non trouvé, utilisation du template par défaut", templateName);
                settings.setTemplate(templateName);
                applyDefaultTemplate(settings, templateName);
            }
        } catch (Exception e) {
            log.error("Erreur lors de l'application du template", e);
            applyDefaultTemplate(settings, templateName);
        }
    }

    /**
     * Applique un template par défaut basé sur le nom
     */
    private void applyDefaultTemplate(SiteSettings settings, String templateName) {
        settings.setTemplate(templateName);

        // Appliquer des styles par défaut selon le template
        switch (templateName.toLowerCase()) {
            case "modern":
                applyModernTemplate(settings);
                break;
            case "minimal":
                applyMinimalTemplate(settings);
                break;
            case "professional":
                applyProfessionalTemplate(settings);
                break;
            default:
                applyAcademicTemplate(settings);
                break;
        }
    }

    /**
     * Améliore toutes les sections avec l'IA
     */
    private void enhanceAllSectionsWithAI(SiteSettings settings, User user,
                                          List<Publication> publications, List<Course> courses) {

        log.info("Amélioration du contenu avec IA pour {} sections", settings.getSections().size());

        for (Section section : settings.getSections()) {
            if (section.isVisible()) {
                try {
                    String enhancedContent = generateSectionContent(section, user, publications, courses);
                    if (enhancedContent != null && !enhancedContent.trim().isEmpty()) {
                        section.setContent(enhancedContent);
                        log.debug("Section {} améliorée avec IA", section.getType());
                    }
                } catch (Exception e) {
                    log.error("Erreur lors de l'amélioration IA de la section {}", section.getType(), e);
                    // Continuer avec les autres sections
                }
            }
        }
    }

    /**
     * Génère le contenu d'une section spécifique avec l'IA
     */
    private String generateSectionContent(Section section, User user,
                                          List<Publication> publications, List<Course> courses) {

        try {
            switch (section.getType()) {
                case "hero":
                    return websiteContentGenerator.generateHeroSection(user);
                case "about":
                    return websiteContentGenerator.generateAboutSection(user);
                case "publications":
                    return websiteContentGenerator.generatePublicationsSection(user, publications);
                case "courses":
                    return websiteContentGenerator.generateCoursesSection(user, courses);
                case "research":
                    return websiteContentGenerator.generateResearchSection(user, publications);
                case "contact":
                    return websiteContentGenerator.generateContactSection(user);
                default:
                    log.warn("Type de section non supporté pour l'IA: {}", section.getType());
                    return section.getContent(); // Garder le contenu existant
            }
        } catch (Exception e) {
            log.error("Erreur lors de la génération de contenu IA pour section {}", section.getType(), e);
            return section.getContent(); // Fallback au contenu existant
        }
    }

    /**
     * Régénère une section spécifique avec l'IA
     */
    @Transactional
    public SiteSettingsDTO regenerateSection(Long userId, String sectionType) {
        log.info("Régénération de la section {} pour utilisateur {}", sectionType, userId);

        User user = userService.getUserById(userId);
        SiteSettings settings = siteSettingsService.getSiteSettingsByUserId(userId);

        // Trouver la section à régénérer
        Section targetSection = settings.getSections().stream()
                .filter(section -> section.getType().equals(sectionType))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Section non trouvée: " + sectionType));

        // Régénérer le contenu
        List<Publication> publications = publicationService.getUserPublicationsSite(userId);
        List<Course> courses = courseService.getCoursesByUser(userId);

        String newContent = generateSectionContent(targetSection, user, publications, courses);
        if (newContent != null && !newContent.trim().isEmpty()) {
            targetSection.setContent(newContent);
        }

        // Sauvegarder
        SiteSettings savedSettings = siteSettingsService.updateSiteSettings(userId, settings);

        return mapper.toDTO(savedSettings);
    }

    /**
     * Prévisualise le contenu d'une section sans le sauvegarder
     */
    public String previewSectionContent(Long userId, String sectionType) {
        log.info("Prévisualisation du contenu IA pour section {} utilisateur {}", sectionType, userId);

        User user = userService.getUserById(userId);
        List<Publication> publications = publicationService.getUserPublicationsSite(userId);
        List<Course> courses = courseService.getCoursesByUser(userId);

        // Créer une section temporaire pour la génération
        Section tempSection = new Section();
        tempSection.setType(sectionType);

        return generateSectionContent(tempSection, user, publications, courses);
    }

    // Méthodes pour appliquer des templates par défaut
    private void applyAcademicTemplate(SiteSettings settings) {
        // Configuration par défaut académique - déjà implémentée dans votre code existant
    }

    private void applyModernTemplate(SiteSettings settings) {
        if (settings.getColorScheme() != null) {
            settings.getColorScheme().setPrimaryColor("#4F46E5"); // indigo-600
            settings.getColorScheme().setSecondaryColor("#0EA5E9"); // sky-500
            settings.getColorScheme().setAccent("#F59E0B"); // amber-500
        }

        if (settings.getTypography() != null) {
            settings.getTypography().setHeadingFont("font-sans");
            settings.getTypography().setBodyFont("font-sans");
        }
    }

    private void applyMinimalTemplate(SiteSettings settings) {
        if (settings.getColorScheme() != null) {
            settings.getColorScheme().setPrimaryColor("#18181B"); // zinc-900
            settings.getColorScheme().setSecondaryColor("#71717A"); // zinc-500
            settings.getColorScheme().setBackground("#FFFFFF");
            settings.getColorScheme().setText("#09090B"); // zinc-950
        }

        if (settings.getTypography() != null) {
            settings.getTypography().setHeadingFont("font-sans");
            settings.getTypography().setBodyFont("font-sans");
        }
    }

    private void applyProfessionalTemplate(SiteSettings settings) {
        if (settings.getColorScheme() != null) {
            settings.getColorScheme().setPrimaryColor("#1E40AF"); // blue-800
            settings.getColorScheme().setSecondaryColor("#374151"); // gray-700
            settings.getColorScheme().setAccent("#DC2626"); // red-600
        }

        if (settings.getTypography() != null) {
            settings.getTypography().setHeadingFont("font-serif");
            settings.getTypography().setBodyFont("font-sans");
        }
    }

    // Méthodes existantes de SiteService si nécessaire
    public SiteSettingsDTO getSiteSettingsByUserId(Long userId) {
        User user = userService.getUserById(userId);
        SiteSettings settings = siteSettingsService.getSiteSettingsByUserId(userId);
        return mapper.toDTO(settings);
    }

    @Transactional
    public SiteSettingsDTO saveSiteSettings(Long userId, SiteSettingsDTO settingsDTO) {
        User user = userService.getUserById(userId);
        SiteSettings existingSettings = siteSettingsService.getSiteSettingsByUserId(userId);

        SiteSettings settings = mapper.toEntity(settingsDTO, user);
        settings.setId(existingSettings.getId());

        mapper.updateSections(settings, settingsDTO.getSections());

        SiteSettings savedSettings = siteSettingsService.updateSiteSettings(userId, settings);
        return mapper.toDTO(savedSettings);
    }

    @Transactional
    public String publishWebsite(Long userId) {
        log.info("Publication du site pour l'utilisateur ID: {}", userId);

        User user = userService.getUserById(userId);
        SiteSettings settings = siteSettingsService.getSiteSettingsByUserId(userId);

        List<Publication> publications = publicationService.getUserPublicationsSite(userId);
        List<Course> courses = courseService.getCoursesByUser(userId);

        // Convertir en DTO pour le générateur statique
        List<net.ossama.smartplatformeteacher.DTO.CourseDTO> coursesDto = courses.stream()
                .map(net.ossama.smartplatformeteacher.mapper.CourseMapper::toDTO)
                .toList();

        List<net.ossama.smartplatformeteacher.DTO.PublicationDTO> publicationsDto = publications.stream()
                .map(net.ossama.smartplatformeteacher.mapper.PublicationMapper::toDTO)
                .toList();

        String siteUrl = staticSiteGenerator.generateAndPublish(user, settings, publicationsDto, coursesDto);

        siteSettingsService.updateSiteSettings(userId, settings);

        return siteUrl;
    }

    public String generatePreviewUrl(Long userId) {
        log.info("Génération de prévisualisation pour l'utilisateur ID: {}", userId);

        User user = userService.getUserById(userId);
        SiteSettings settings = siteSettingsService.getSiteSettingsByUserId(userId);

        List<Publication> publications = publicationService.getUserPublicationsSite(userId);
        List<Course> courses = courseService.getCoursesByUser(userId);

        List<net.ossama.smartplatformeteacher.DTO.CourseDTO> coursesDto = courses.stream()
                .map(net.ossama.smartplatformeteacher.mapper.CourseMapper::toDTO)
                .toList();

        List<net.ossama.smartplatformeteacher.DTO.PublicationDTO> publicationsDto = publications.stream()
                .map(net.ossama.smartplatformeteacher.mapper.PublicationMapper::toDTO)
                .toList();

        return staticSiteGenerator.generatePreview(user, settings, publicationsDto, coursesDto);
    }
}