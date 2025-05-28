// Implémentation complète de SiteService avec les méthodes manquantes
package net.ossama.smartplatformeteacher.service.sebsite;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import net.ossama.smartplatformeteacher.Model.Course.Course;
import net.ossama.smartplatformeteacher.Model.Publication;
import net.ossama.smartplatformeteacher.mapper.CourseMapper;
import net.ossama.smartplatformeteacher.mapper.PublicationMapper;
import net.ossama.smartplatformeteacher.service.*;
import net.ossama.smartplatformeteacher.service.WebsiteTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import lombok.extern.slf4j.Slf4j;
import net.ossama.smartplatformeteacher.DTO.CourseDTO;
import net.ossama.smartplatformeteacher.DTO.PublicationDTO;
import net.ossama.smartplatformeteacher.DTO.site.SiteSettingsDTO;
import net.ossama.smartplatformeteacher.DTO.site.WebsiteTemplateDTO;
import net.ossama.smartplatformeteacher.Model.Site.ColorScheme;
import net.ossama.smartplatformeteacher.Model.Site.FontSizes;
import net.ossama.smartplatformeteacher.Model.Site.Layout;
import net.ossama.smartplatformeteacher.Model.Site.Section;
import net.ossama.smartplatformeteacher.Model.Site.SiteSettings;
import net.ossama.smartplatformeteacher.Model.Site.Typography;
import net.ossama.smartplatformeteacher.Model.User.User;
import net.ossama.smartplatformeteacher.Model.Site.WebsiteTemplate;
import net.ossama.smartplatformeteacher.mapper.SiteSettingsMapper;

@Service
@Slf4j
public class SiteService {
    protected SiteSettingsService siteSettingsService;
   protected WebsiteTemplateService templateService;
   protected PublicationService publicationService;
    protected CourseService courseService;
    protected StaticSiteGenerator staticSiteGenerator;
    protected ObjectMapper objectMapper;
    protected SiteSettingsMapper mapper;
    protected UserService userService;

    @Autowired
    public SiteService(SiteSettingsService siteSettingsService,
                       WebsiteTemplateService templateService,
                       PublicationService publicationService,
                       CourseService courseService,
                       StaticSiteGenerator staticSiteGenerator,
                       ObjectMapper objectMapper,
                       SiteSettingsMapper mapper, UserService userService) {
        this.siteSettingsService = siteSettingsService;
        this.templateService = templateService;
        this.publicationService = publicationService;
        this.courseService = courseService;
        this.staticSiteGenerator = staticSiteGenerator;
        this.objectMapper = objectMapper;
        this.mapper = mapper;
        this.userService = userService;
    }

    public SiteSettingsDTO getSiteSettingsByUserId(Long userId) {
        log.info("Récupération des paramètres du site pour l'utilisateur ID: {}", userId);

        // Vérifier l'existence de l'utilisateur
        User user = userService.getUserById(userId);

        // Charger ou créer les paramètres du site
        SiteSettings settings = siteSettingsService.getSiteSettingsByUserId(userId);

        return mapper.toDTO(settings);
    }

    @Transactional
    public SiteSettingsDTO saveSiteSettings(Long userId, SiteSettingsDTO settingsDTO) {
        log.info("Sauvegarde des paramètres du site pour l'utilisateur ID: {}", userId);

        // Vérifier l'existence de l'utilisateur
        User user = userService.getUserById(userId);

        // Récupérer les paramètres actuels ou créer une nouvelle instance
        SiteSettings existingSettings = siteSettingsService.getSiteSettingsByUserId(userId);

        // Convertir DTO en entité
        SiteSettings settings = mapper.toEntity(settingsDTO, user);
        settings.setId(existingSettings.getId());

        // Gérer les sections spécifiquement (relations bidirectionnelles)
        mapper.updateSections(settings, settingsDTO.getSections());

        // Améliorer le contenu avec l'IA si demandé
       /* if (settingsDTO.()) {
            enhanceContentWithAI(settings);
        }*/

        // Sauvegarder les paramètres
        SiteSettings savedSettings = siteSettingsService.updateSiteSettings(userId,settings);

        return mapper.toDTO(savedSettings);
    }

    @Transactional
    public String publishWebsite(Long userId) {
        log.info("Publication du site pour l'utilisateur ID: {}", userId);

        // Vérifier l'existence de l'utilisateur et des paramètres
        User user = userService.getUserById(userId);


        SiteSettings settings = siteSettingsService.getSiteSettingsByUserId(userId);


        // Récupérer les données dynamiques (publications, cours, etc.)
        List<Publication> publications = publicationService.getUserPublicationsSite(userId);
        List<Course> courses = courseService.getCoursesByUser(userId);

        List<CourseDTO> coursesDto = courses.stream()
                .map(CourseMapper::toDTO) // appel à la méthode existante qui mappe une seule course
                .toList();

        List<PublicationDTO> publicationsDto = publications.stream()
                .map(PublicationMapper::toDTO) // appel à la méthode existante qui mappe une seule course
                .toList();



        // Générer le site statique
        String siteUrl = staticSiteGenerator.generateAndPublish(user, settings, publicationsDto, coursesDto);

      /*  // Mettre à jour l'URL du site dans les paramètres
        settings.setPublishedUrl(siteUrl);
        settings.setLastPublishedDate(LocalDateTime.now());*/
        siteSettingsService.updateSiteSettings(userId,settings);

        return siteUrl;
    }

    public String generatePreviewUrl(Long userId) {
        log.info("Génération de prévisualisation pour l'utilisateur ID: {}", userId);

        // Similaire à publishWebsite mais génère une version temporaire/prévisualisable
        User user = userService.getUserById(userId);

        SiteSettings settings = siteSettingsService.getSiteSettingsByUserId(userId);

        List<Publication> publications = publicationService.getUserPublicationsSite(userId);
        List<Course> courses = courseService.getCoursesByUser(userId);
        List<CourseDTO> coursesDto = courses.stream()
                .map(CourseMapper::toDTO) // appel à la méthode existante qui mappe une seule course
                .toList();

        List<PublicationDTO> publicationsDto = publications.stream()
                .map(PublicationMapper::toDTO) // appel à la méthode existante qui mappe une seule course
                .toList();


        return staticSiteGenerator.generatePreview(user, settings, publicationsDto, coursesDto);
    }

    public List<WebsiteTemplateDTO> getAllTemplates() {
        log.info("Récupération de tous les templates disponibles");
        return templateService.getAllTemplates().stream()
                .filter(WebsiteTemplate::isActive)
                .map(mapper::toTemplateDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public SiteSettingsDTO resetToDefaultTheme(Long userId, Long themeId) {
        log.info("Réinitialisation des paramètres avec le thème ID: {} pour l'utilisateur ID: {}", themeId, userId);

        User user = userService.getUserById(userId);
        WebsiteTemplate template = templateService.getTemplateById(themeId)
                .orElseThrow(() -> new IllegalArgumentException("Template non trouvé avec l'ID : " + themeId));

        SiteSettings settings = siteSettingsService.getSiteSettingsByUserId(userId);
        if (settings == null) {
            settings = createDefaultSettings(user);
        }

        settings.setUser(user);
        settings.setTemplate(template.getCode());
        settings.setColorScheme(template.getDefaultColorScheme());
        settings.setTypography(template.getDefaultTypography());
        settings.setLayout(template.getDefaultLayout());

        if (settings.getSiteTitle() == null || settings.getSiteTitle().isEmpty()) {
            settings.setSiteTitle(user.getFullName() + " - Enseignant-Chercheur");
        }

        if (settings.getSiteDescription() == null || settings.getSiteDescription().isEmpty()) {
            settings.setSiteDescription("Site académique de " + user.getFullName());
        }

        if (settings.getSections() == null || settings.getSections().isEmpty()) {
            settings.setSections(getDefaultSections(user));
        }

        SiteSettings savedSettings = siteSettingsService.updateSiteSettings(userId,settings);
        return mapper.toDTO(savedSettings);
    }

    // Méthodes privées auxiliaires
    private SiteSettings createDefaultSettings(User user) {
        log.info("Création des paramètres par défaut pour l'utilisateur ID: {}", user.getId());

        SiteSettings settings = new SiteSettings();
        settings.setUser(user);
        settings.setTemplate("academic");
        settings.setColorScheme(getDefaultColorScheme());
        settings.setTypography(getDefaultTypography());
        settings.setLayout(getDefaultLayout());

        // Créer et ajouter les sections par défaut
        List<Section> defaultSections = getDefaultSections(user);
        defaultSections.forEach(section -> section.setSiteSettings(settings));
       settings.setSections(defaultSections);

        settings.setSiteTitle(user.getFullName()+" - Enseignant-Chercheur");
        settings.setSiteDescription("Site académique de " + user.getFullName());

        return siteSettingsService.updateSiteSettings(user.getId(), settings);
    }

    /*// Méthode pour améliorer le contenu avec l'IA
    private void enhanceContentWithAI(SiteSettings settings) {
        log.info("Amélioration du contenu avec l'IA pour l'utilisateur ID: {}", settings.getUser().getId());

        settings.g().forEach(section -> {
            if (section.getContent() != null && !section.getContent().isEmpty()) {
                try {
                    JsonNode contentNode = objectMapper.readTree(section.getContent());

                    // Amélioration spécifique selon le type de section
                    if (section.getType().equals("about") && contentNode.has("bio")) {
                        String bio = contentNode.get("bio").asText();
                        // Ici on améliorerait le contenu avec un appel à un service IA
                        // Par exemple: String enhancedBio = llmService.enhanceText(bio);

                        // Pour l'exemple, on ne fait qu'une modification simple
                        String enhancedBio = bio + " [Contenu enrichi par IA]";

                        ((ObjectNode) contentNode).put("bio", enhancedBio);
                        section.setContent(objectMapper.writeValueAsString(contentNode));
                    }

                } catch (JsonProcessingException e) {
                    log.error("Erreur lors du traitement JSON pour l'amélioration IA", e);
                }
            }
        });*/

    // Méthodes pour obtenir les valeurs par défaut
    private ColorScheme getDefaultColorScheme() {
        ColorScheme colorScheme = new ColorScheme();
        colorScheme.setPrimaryColor("#3B82F6");  // blue-500
        colorScheme.setSecondaryColor("#10B981"); // emerald-500
        colorScheme.setBackground("#F9FAFB"); // gray-50
        colorScheme.setText("#1F2937");      // gray-800
        colorScheme.setAccent("#8B5CF6");    // violet-500
        return colorScheme;
    }

    private Typography getDefaultTypography() {
        Typography typography = new Typography();
        typography.setHeadingFont("font-serif");
        typography.setBodyFont("font-sans");
        typography.setHeadingWeight("font-bold");

        FontSizes fontSizes = new FontSizes();
        fontSizes.setHeadingSize("28");
        fontSizes.setBodySize("16");
        typography.setFontSizes(fontSizes);

        return typography;
    }

    private Layout getDefaultLayout() {
        Layout layout = new Layout();
        layout.setContainerWidth("max-w-6xl");
        layout.setHeaderStyle("standard");
        layout.setFooterStyle("simple");
        layout.setNavigationPosition("top");
        //layout.setSidebarPosition("right");
        //layout.setShowSidebar(false);
        return layout;
    }

    private List<Section> getDefaultSections(User user) {
        List<Section> sections = new ArrayList<>();

        try {
            // Section Hero
            Section heroSection = new Section();
            heroSection.setType("hero");
            heroSection.setTitle("Accueil");
            heroSection.setPriority(1);
            heroSection.setVisible(true);

            // Contenu JSON pour le hero
            ObjectNode heroContent = objectMapper.createObjectNode();
            heroContent.put("title", user.getFullName());
            heroContent.put("subtitle", "Enseignant-Chercheur à l'Université Cadi Ayyad");
            heroContent.put("description", "Spécialiste en informatique et technologies éducatives");
            heroContent.put("buttonText", "Voir mes publications");
            heroContent.put("buttonLink", "#publications");

            heroSection.setContent(objectMapper.writeValueAsString(heroContent));
            sections.add(heroSection);

            // Section À propos
            Section aboutSection = new Section();
            aboutSection.setType("about");
            aboutSection.setTitle("À propos");
            aboutSection.setPriority(2);
            aboutSection.setVisible(true);

            // Contenu JSON pour À propos
            ObjectNode aboutContent = objectMapper.createObjectNode();
            aboutContent.put("bio", "Je suis enseignant-chercheur spécialisé dans le domaine de l'informatique et des technologies éducatives. Mes recherches portent principalement sur...");

            ObjectNode contactInfo = objectMapper.createObjectNode();
            contactInfo.put("email", user.getEmail());
            contactInfo.put("office", "Département Informatique, Université Cadi Ayyad");
            contactInfo.put("phone", "À renseigner");

            aboutContent.set("contactInfo", contactInfo);
            aboutSection.setContent(objectMapper.writeValueAsString(aboutContent));
            sections.add(aboutSection);

            // Section Publications
            Section publicationsSection = new Section();
            publicationsSection.setType("publications");
            publicationsSection.setTitle("Publications");
            publicationsSection.setPriority(3);
            publicationsSection.setVisible(true);

            // Contenu JSON pour Publications
            ObjectNode publicationsContent = objectMapper.createObjectNode();
            publicationsContent.put("displayMode", "list");
            publicationsContent.put("groupBy", "year");
            publicationsContent.put("maxItems", 10);
            publicationsContent.put("showAbstract", true);

            publicationsSection.setContent(objectMapper.writeValueAsString(publicationsContent));
            sections.add(publicationsSection);

            // Section Cours
            Section coursesSection = new Section();
            coursesSection.setType("courses");
            coursesSection.setTitle("Cours");
            coursesSection.setPriority(4);
            coursesSection.setVisible(true);

            // Contenu JSON pour Cours
            ObjectNode coursesContent = objectMapper.createObjectNode();
            coursesContent.put("displayMode", "grid");
            coursesContent.put("showDescription", true);
            coursesContent.put("maxItems", 6);

            coursesSection.setContent(objectMapper.writeValueAsString(coursesContent));
            sections.add(coursesSection);

        } catch (JsonProcessingException e) {
            log.error("Erreur lors de la création des sections par défaut", e);
            // Créer des sections basiques en cas d'erreur
            Section basicSection = new Section();
            basicSection.setType("custom");
            basicSection.setTitle("À propos");
            basicSection.setPriority(1);
            basicSection.setVisible(true);
            basicSection.setContent("{}");
            sections.add(basicSection);
        }

        return sections;
    }
}