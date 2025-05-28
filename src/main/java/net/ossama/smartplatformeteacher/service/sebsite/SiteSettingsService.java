package net.ossama.smartplatformeteacher.service.sebsite;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import net.ossama.smartplatformeteacher.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.extern.slf4j.Slf4j;
import net.ossama.smartplatformeteacher.Model.Site.ColorScheme;
import net.ossama.smartplatformeteacher.Model.Site.FontSizes;
import net.ossama.smartplatformeteacher.Model.Site.Layout;
import net.ossama.smartplatformeteacher.Model.Site.Section;
import net.ossama.smartplatformeteacher.Model.Site.SiteSettings;
import net.ossama.smartplatformeteacher.Model.Site.Typography;
import net.ossama.smartplatformeteacher.Model.User.User;
import net.ossama.smartplatformeteacher.repository.SiteSettingsRepository;

@Service
@Slf4j
public class SiteSettingsService {

    private final SiteSettingsRepository siteSettingsRepository;
    private final UserService userService;

    @Autowired
    public SiteSettingsService(SiteSettingsRepository siteSettingsRepository, UserService userService) {
        this.siteSettingsRepository = siteSettingsRepository;
        this.userService = userService;
    }

    /**
     * Récupère les paramètres du site d'un utilisateur ou crée des paramètres par défaut si inexistants
     */
    @Transactional
    public SiteSettings getSiteSettingsByUserId(Long userId) {
        User user = userService.getUserById(userId);

        return siteSettingsRepository.findByUserId(userId)
                .orElseGet(() -> createDefaultSiteSettings(user));
    }

    /**
     * Met à jour les paramètres du site d'un utilisateur.
     * Si aucun paramètre existant, crée un nouveau.
     */
    @Transactional
    public SiteSettings updateSiteSettings(Long userId, SiteSettings updatedSettings) {
        User user = userService.getUserById(userId);

        Optional<SiteSettings> existingSettingsOpt = siteSettingsRepository.findByUserId(userId);

        if (existingSettingsOpt.isPresent()) {
            SiteSettings existingSettings = existingSettingsOpt.get();

            // Mise à jour des propriétés de base
            if (updatedSettings.getTemplate() != null) {
                existingSettings.setTemplate(updatedSettings.getTemplate());
            }

            if (updatedSettings.getSiteTitle() != null) {
                existingSettings.setSiteTitle(updatedSettings.getSiteTitle());
            }

            if (updatedSettings.getSiteDescription() != null) {
                existingSettings.setSiteDescription(updatedSettings.getSiteDescription());
            }

            if (updatedSettings.getCustomCss() != null) {
                existingSettings.setCustomCss(updatedSettings.getCustomCss());
            }

            // Mise à jour du schéma de couleurs
            if (updatedSettings.getColorScheme() != null) {
                if (existingSettings.getColorScheme() == null) {
                    existingSettings.setColorScheme(new ColorScheme());
                }

                ColorScheme existingColors = existingSettings.getColorScheme();
                ColorScheme updatedColors = updatedSettings.getColorScheme();

                if (updatedColors.getPrimaryColor() != null) existingColors.setSecondaryColor(updatedColors.getPrimaryColor());
                if (updatedColors.getSecondaryColor() != null) existingColors.setSecondaryColor(updatedColors.getSecondaryColor());
                if (updatedColors.getBackground() != null) existingColors.setBackground(updatedColors.getBackground());
                if (updatedColors.getText() != null) existingColors.setText(updatedColors.getText());
                if (updatedColors.getAccent() != null) existingColors.setAccent(updatedColors.getAccent());
                if (updatedColors.getHeaderBg() != null) existingColors.setHeaderBg(updatedColors.getHeaderBg());
                if (updatedColors.getFooterBg() != null) existingColors.setFooterBg(updatedColors.getFooterBg());
            }

            // Mise à jour de la typographie
            if (updatedSettings.getTypography() != null) {
                if (existingSettings.getTypography() == null) {
                    existingSettings.setTypography(new Typography());
                }

                Typography existingTypography = existingSettings.getTypography();
                Typography updatedTypography = updatedSettings.getTypography();

                if (updatedTypography.getHeadingFont() != null) existingTypography.setHeadingFont(updatedTypography.getHeadingFont());
                if (updatedTypography.getBodyFont() != null) existingTypography.setBodyFont(updatedTypography.getBodyFont());
                if (updatedTypography.getHeadingWeight() != null) existingTypography.setHeadingWeight(updatedTypography.getHeadingWeight());

                // Mise à jour des tailles de police
                if (updatedTypography.getFontSizes() != null) {
                    if (existingTypography.getFontSizes() == null) {
                        existingTypography.setFontSizes(new FontSizes());
                    }

                    FontSizes existingSizes = existingTypography.getFontSizes();
                    FontSizes updatedSizes = updatedTypography.getFontSizes();

                    if (updatedSizes.getHeadingSize() != null) existingSizes.setHeadingSize(updatedSizes.getHeadingSize());
                    if (updatedSizes.getBodySize() != null) existingSizes.setBodySize(updatedSizes.getBodySize());
                }
            }

            // Mise à jour de la mise en page
            if (updatedSettings.getLayout() != null) {
                if (existingSettings.getLayout() == null) {
                    existingSettings.setLayout(new Layout());
                }

                Layout existingLayout = existingSettings.getLayout();
                Layout updatedLayout = updatedSettings.getLayout();

                if (updatedLayout.getContainerWidth() != null) existingLayout.setContainerWidth(updatedLayout.getContainerWidth());
                if (updatedLayout.getHeaderStyle() != null) existingLayout.setHeaderStyle(updatedLayout.getHeaderStyle());
                if (updatedLayout.getFooterStyle() != null) existingLayout.setFooterStyle(updatedLayout.getFooterStyle());
                if (updatedLayout.getNavigationPosition() != null) existingLayout.setNavigationPosition(updatedLayout.getNavigationPosition());

                //existingLayout.setShowSidebar(updatedLayout.isShowSidebar());

                //if (updatedLayout.getSidebarPosition() != null) existingLayout.setSidebarPosition(updatedLayout.getSidebarPosition());
            }

            // Mise à jour des langues supportées
            if (updatedSettings.getSupportedLanguages() != null && !updatedSettings.getSupportedLanguages().isEmpty()) {
                existingSettings.setSupportedLanguages(updatedSettings.getSupportedLanguages());
            }

            if (updatedSettings.getDefaultLanguage() != null) {
                existingSettings.setDefaultLanguage(updatedSettings.getDefaultLanguage());
            }

            existingSettings.setEnhanceWithAI(updatedSettings.isEnhanceWithAI());

            // Mise à jour des sections
            if (updatedSettings.getSections() != null && !updatedSettings.getSections().isEmpty()) {
                // On supprime les sections existantes et on ajoute les nouvelles
                existingSettings.getSections().clear();

                for (Section section : updatedSettings.getSections()) {
                    section.setSiteSettings(existingSettings);
                    existingSettings.getSections().add(section);
                }
            }

            return siteSettingsRepository.save(existingSettings);
        } else {
            // Pas de paramètres existants, on crée un nouveau avec l'utilisateur défini
            updatedSettings.setUser(user);

            // S'assurer que les relations sont correctement établies
            if (updatedSettings.getSections() != null) {
                for (Section section : updatedSettings.getSections()) {
                    section.setSiteSettings(updatedSettings);
                }
            }

            return siteSettingsRepository.save(updatedSettings);
        }
    }

    /**
     * Crée et sauvegarde des paramètres de site par défaut pour un utilisateur donné
     */
    private SiteSettings createDefaultSiteSettings(User user) {
        SiteSettings defaultSettings = new SiteSettings();
        defaultSettings.setUser(user);
        defaultSettings.setTemplate("academic");
        defaultSettings.setSiteTitle(user.getFullName()+ " - Enseignant-Chercheur");
        defaultSettings.setSiteDescription("Site académique de " + user.getFullName());

        // Couleurs par défaut
        ColorScheme colorScheme = new ColorScheme();
        colorScheme.setPrimaryColor("#3B82F6");  // blue-500
        colorScheme.setSecondaryColor("#10B981"); // emerald-500
        colorScheme.setBackground("#F9FAFB"); // gray-50
        colorScheme.setText("#1F2937");      // gray-800
        colorScheme.setAccent("#8B5CF6");    // violet-500
        defaultSettings.setColorScheme(colorScheme);

        // Typographie par défaut
        Typography typography = new Typography();
        typography.setHeadingFont("font-serif");
        typography.setBodyFont("font-sans");
        typography.setHeadingWeight("font-bold");

        FontSizes fontSizes = new FontSizes();
        fontSizes.setHeadingSize("28");
        fontSizes.setBodySize("16");
        typography.setFontSizes(fontSizes);

        defaultSettings.setTypography(typography);

        // Mise en page par défaut
        Layout layout = new Layout();
        layout.setContainerWidth("max-w-6xl");
        layout.setHeaderStyle("standard");
        layout.setFooterStyle("simple");
        layout.setNavigationPosition("top");
       // layout.setSidebarPosition("right");
       // layout.setShowSidebar(false);
        defaultSettings.setLayout(layout);

        // Sections par défaut
        List<Section> defaultSections = createDefaultSections(defaultSettings);
        defaultSettings.setSections(defaultSections);

        // Langues supportées
        defaultSettings.setSupportedLanguages(Collections.singleton("fr"));
        defaultSettings.setDefaultLanguage("fr");
        defaultSettings.setEnhanceWithAI(false);

        return siteSettingsRepository.save(defaultSettings);
    }

    /**
     * Crée les sections par défaut pour un site
     */
    private List<Section> createDefaultSections(SiteSettings siteSettings) {
        List<Section> sections = new ArrayList<>();

        // Section Accueil/Hero
        Section heroSection = new Section();
        heroSection.setType("hero");
        heroSection.setTitle("Accueil");
        heroSection.setPriority(1);
        heroSection.setVisible(true);
        heroSection.setSiteSettings(siteSettings);
        sections.add(heroSection);

        // Section À propos
        Section aboutSection = new Section();
        aboutSection.setType("about");
        aboutSection.setTitle("À propos");
        aboutSection.setPriority(

                2);
        aboutSection.setVisible(true);
        aboutSection.setSiteSettings(siteSettings);
        sections.add(aboutSection);

        // Section Publications
        Section publicationsSection = new Section();
        publicationsSection.setType("publications");
        publicationsSection.setTitle("Publications");
        publicationsSection.setPriority(3);
        publicationsSection.setVisible(true);
        publicationsSection.setSiteSettings(siteSettings);
        sections.add(publicationsSection);

        // Section Cours
        Section coursesSection = new Section();
        coursesSection.setType("courses");
        coursesSection.setTitle("Cours");
        coursesSection.setPriority(4);
        coursesSection.setVisible(true);
        coursesSection.setSiteSettings(siteSettings);
        sections.add(coursesSection);

        return sections;
    }

    /**
     * Réinitialise les paramètres du site avec un thème spécifique
     */
    @Transactional
    public SiteSettings resetTheme(Long userId, String templateName) {
        User user = userService.getUserById(userId);

        // Supprime les paramètres existants s'il y en a
        siteSettingsRepository.findByUserId(userId).ifPresent(siteSettingsRepository::delete);

        // Crée de nouveaux paramètres par défaut
        SiteSettings settings = createDefaultSiteSettings(user);

        // Applique le template demandé s'il est différent du défaut
        if (templateName != null && !templateName.equals("academic")) {
            settings.setTemplate(templateName);

            // Ici, on pourrait ajouter une logique pour adapter les couleurs/typo selon le template
            // Par exemple, un thème "modern" pourrait avoir d'autres couleurs par défaut
            if (templateName.equals("modern")) {
                settings.getColorScheme().setPrimaryColor("#4F46E5"); // indigo-600
                settings.getColorScheme().setSecondaryColor("#0EA5E9"); // sky-500
            } else if (templateName.equals("minimal")) {
                settings.getColorScheme().setPrimaryColor("#18181B"); // zinc-900
                settings.getColorScheme().setSecondaryColor("#71717A"); // zinc-500
                settings.getTypography().setHeadingFont("font-sans");
            }
        }

        return siteSettingsRepository.save(settings);
    }

    /**
     * Publie le site (met à jour l'URL et la date de publication)
     */
    @Transactional
    public SiteSettings publishSite(Long userId, String url) {
        // User user = userService.getUserById(userId);

        Optional<SiteSettings> settingsOpt = siteSettingsRepository.findByUserId(userId);

        // Vérifier si les paramètres existent
        if (!settingsOpt.isPresent()) {
            //throw new ResourceNotFoundException("Paramètres de site non trouvés pour l'utilisateur ID: " + userId);
        }

        // Récupérer les paramètres
        SiteSettings settings = settingsOpt.get();

        // Mettre à jour les paramètres
        settings.setPublishedUrl(url);
        settings.setLastPublishedDate(LocalDateTime.now());

        // Sauvegarder et retourner les paramètres
        return siteSettingsRepository.save(settings);
    }
}