package net.ossama.smartplatformeteacher.service;

import net.ossama.smartplatformeteacher.Model.Site.WebsiteTemplate;
import net.ossama.smartplatformeteacher.repository.WebsiteTemplateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class WebsiteTemplateService {

    private final WebsiteTemplateRepository templateRepository;

    @Autowired
    public WebsiteTemplateService(WebsiteTemplateRepository templateRepository) {
        this.templateRepository = templateRepository;
    }

    /**
     * Récupère tous les templates actifs
     */
    public List<WebsiteTemplate> getAllTemplates() {
        return templateRepository.findByActiveTrue();
    }

    /**
     * Récupère un template par son ID
     */
    public Optional<WebsiteTemplate> getTemplateById(Long id) {
        return templateRepository.findById(id);
    }

    /**
     * Récupère un template par son code
     */
    public WebsiteTemplate getTemplateByCode(String code) {
        log.debug("Recherche du template avec le code: {}", code);

        Optional<WebsiteTemplate> template = templateRepository.findByCodeAndActiveTrue(code);

        if (template.isPresent()) {
            log.debug("Template trouvé: {}", template.get().getName());
            return template.get();
        } else {
            log.warn("Template avec le code '{}' non trouvé", code);
            return null;
        }
    }

    /**
     * Récupère un template par son nom
     */
    public Optional<WebsiteTemplate> getTemplateByName(String name) {
        return templateRepository.findByNameAndActiveTrue(name);
    }

    /**
     * Sauvegarde un template
     */
    public WebsiteTemplate saveTemplate(WebsiteTemplate template) {
        return templateRepository.save(template);
    }

    /**
     * Supprime un template (désactive plutôt que supprimer)
     */
    public void deleteTemplate(Long id) {
        Optional<WebsiteTemplate> template = templateRepository.findById(id);
        if (template.isPresent()) {
            WebsiteTemplate t = template.get();
            t.setActive(false);
            templateRepository.save(t);
        }
    }

    /**
     * Crée les templates par défaut s'ils n'existent pas
     */
    public void createDefaultTemplates() {
        log.info("Création des templates par défaut");

        // Template Académique Classique
        if (!templateRepository.findByCodeAndActiveTrue("academic").isPresent()) {
            WebsiteTemplate academic = new WebsiteTemplate();
            academic.setName("Académique Classique");
            academic.setCode("academic");
            academic.setDescription("Template traditionnel et élégant pour l'académique");
            academic.setActive(true);
            academic.setSortOrder(1);

            // Couleurs par défaut
            if (academic.getDefaultColorScheme() == null) {
                academic.setDefaultColorScheme(createDefaultAcademicColors());
            }

            templateRepository.save(academic);
            log.info("Template 'academic' créé");
        }

        // Template Moderne
        if (!templateRepository.findByCodeAndActiveTrue("modern").isPresent()) {
            WebsiteTemplate modern = new WebsiteTemplate();
            modern.setName("Moderne Recherche");
            modern.setCode("modern");
            modern.setDescription("Interface moderne axée sur la recherche");
            modern.setActive(true);
            modern.setSortOrder(2);

            if (modern.getDefaultColorScheme() == null) {
                modern.setDefaultColorScheme(createDefaultModernColors());
            }

            templateRepository.save(modern);
            log.info("Template 'modern' créé");
        }

        // Template Minimaliste
        if (!templateRepository.findByCodeAndActiveTrue("minimal").isPresent()) {
            WebsiteTemplate minimal = new WebsiteTemplate();
            minimal.setName("Minimaliste");
            minimal.setCode("minimal");
            minimal.setDescription("Design épuré et professionnel");
            minimal.setActive(true);
            minimal.setSortOrder(3);

            if (minimal.getDefaultColorScheme() == null) {
                minimal.setDefaultColorScheme(createDefaultMinimalColors());
            }

            templateRepository.save(minimal);
            log.info("Template 'minimal' créé");
        }

        // Template Professionnel
        if (!templateRepository.findByCodeAndActiveTrue("professional").isPresent()) {
            WebsiteTemplate professional = new WebsiteTemplate();
            professional.setName("Professionnel");
            professional.setCode("professional");
            professional.setDescription("Mise en page business et corporate");
            professional.setActive(true);
            professional.setSortOrder(4);

            if (professional.getDefaultColorScheme() == null) {
                professional.setDefaultColorScheme(createDefaultProfessionalColors());
            }

            templateRepository.save(professional);
            log.info("Template 'professional' créé");
        }
    }

    // Méthodes privées pour créer les couleurs par défaut
    private net.ossama.smartplatformeteacher.Model.Site.ColorScheme createDefaultAcademicColors() {
        net.ossama.smartplatformeteacher.Model.Site.ColorScheme colors =
                new net.ossama.smartplatformeteacher.Model.Site.ColorScheme();
        colors.setPrimaryColor("#1E40AF"); // blue-800
        colors.setSecondaryColor("#6B7280"); // gray-500
        colors.setBackground("#F9FAFB"); // gray-50
        colors.setText("#1F2937"); // gray-800
        colors.setAccent("#059669"); // emerald-600
        colors.setHeaderBg("#FFFFFF");
        colors.setFooterBg("#F3F4F6");
        return colors;
    }

    private net.ossama.smartplatformeteacher.Model.Site.ColorScheme createDefaultModernColors() {
        net.ossama.smartplatformeteacher.Model.Site.ColorScheme colors =
                new net.ossama.smartplatformeteacher.Model.Site.ColorScheme();
        colors.setPrimaryColor("#4F46E5"); // indigo-600
        colors.setSecondaryColor("#0EA5E9"); // sky-500
        colors.setBackground("#FFFFFF");
        colors.setText("#1F2937"); // gray-800
        colors.setAccent("#F59E0B"); // amber-500
        colors.setHeaderBg("#FFFFFF");
        colors.setFooterBg("#F8FAFC");
        return colors;
    }

    private net.ossama.smartplatformeteacher.Model.Site.ColorScheme createDefaultMinimalColors() {
        net.ossama.smartplatformeteacher.Model.Site.ColorScheme colors =
                new net.ossama.smartplatformeteacher.Model.Site.ColorScheme();
        colors.setPrimaryColor("#18181B"); // zinc-900
        colors.setSecondaryColor("#71717A"); // zinc-500
        colors.setBackground("#FFFFFF");
        colors.setText("#09090B"); // zinc-950
        colors.setAccent("#EF4444"); // red-500
        colors.setHeaderBg("#FFFFFF");
        colors.setFooterBg("#FAFAFA");
        return colors;
    }

    private net.ossama.smartplatformeteacher.Model.Site.ColorScheme createDefaultProfessionalColors() {
        net.ossama.smartplatformeteacher.Model.Site.ColorScheme colors =
                new net.ossama.smartplatformeteacher.Model.Site.ColorScheme();
        colors.setPrimaryColor("#1E40AF"); // blue-800
        colors.setSecondaryColor("#374151"); // gray-700
        colors.setBackground("#F9FAFB"); // gray-50
        colors.setText("#111827"); // gray-900
        colors.setAccent("#DC2626"); // red-600
        colors.setHeaderBg("#FFFFFF");
        colors.setFooterBg("#E5E7EB");
        return colors;
    }
}