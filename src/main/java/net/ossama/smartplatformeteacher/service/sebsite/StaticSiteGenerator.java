package net.ossama.smartplatformeteacher.service.sebsite;

import org.thymeleaf.context.Context;
import net.ossama.smartplatformeteacher.DTO.CourseDTO;
import net.ossama.smartplatformeteacher.DTO.PublicationDTO;
import net.ossama.smartplatformeteacher.Model.Site.SiteSettings;
import net.ossama.smartplatformeteacher.Model.User.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class StaticSiteGenerator {

    @Value("${site.static.baseDir}")
    private String baseDirectory;

    @Value("${site.static.baseUrl}")
    private String baseUrl;

    private final TemplateEngine templateEngine;

    @Autowired
    public StaticSiteGenerator(TemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
    }

    public String generateAndPublish(User user, SiteSettings settings,
                                     List<PublicationDTO> publications,
                                     List<CourseDTO> courses) {

        // Préparer les données pour les templates
        Map<String, Object> templateData = prepareTemplateData(user, settings, publications, courses);

        // Générer les fichiers HTML
        generateSiteFiles(String.valueOf(user.getId()), settings.getTemplate(), templateData);

        // Retourner l'URL du site publié
        return baseUrl + "/" + generateSitePrefix(user);
    }

    public String generatePreview(User user, SiteSettings settings,
                                  List<PublicationDTO> publications,
                                  List<CourseDTO> courses) {

        // Similaire à generateAndPublish mais dans un dossier temporaire pour prévisualisation
        Map<String, Object> templateData = prepareTemplateData(user, settings, publications, courses);

        // Générer dans un dossier de prévisualisation
        String previewPath = "preview_" + user.getId() + "_" + System.currentTimeMillis();
        generateSiteFiles(previewPath, settings.getTemplate(), templateData);

        return baseUrl + "/preview/" + previewPath;
    }

    private Map<String, Object> prepareTemplateData(User user, SiteSettings settings,
                                                    List<PublicationDTO> publications,
                                                    List<CourseDTO> courses) {
        Map<String, Object> data = new HashMap<>();

        // Ajouter les informations de l'utilisateur
        data.put("user", user);

        // Ajouter les paramètres du site
        data.put("settings", settings);

        // Ajouter les données dynamiques
        data.put("publications", publications);
        data.put("courses", courses);

        // Ajouter les sections configurées
        data.put("sections", settings.getSections());

        // Préparer les styles CSS personnalisés
        data.put("customStyles", generateCustomCss(settings));

        return data;
    }

    private void generateSiteFiles(String sitePrefix, String template, Map<String, Object> data) {
        // Construire le chemin du répertoire de destination
        String siteDirectory = baseDirectory + "/" + sitePrefix;

        try {
            // Créer les répertoires nécessaires
            Files.createDirectories(Paths.get(siteDirectory));
            Files.createDirectories(Paths.get(siteDirectory + "/css"));
            Files.createDirectories(Paths.get(siteDirectory + "/js"));
            Files.createDirectories(Paths.get(siteDirectory + "/assets"));

            // Générer index.html
            String indexHtml = templateEngine.process(template + "/index", new Context(Locale.getDefault(), data));
            Files.write(Paths.get(siteDirectory + "/index.html"), indexHtml.getBytes());

            // Générer les fichiers CSS
            String cssContent = templateEngine.process(template + "/styles", new Context(Locale.getDefault(), data));
            Files.write(Paths.get(siteDirectory + "/css/styles.css"), cssContent.getBytes());

            // Copier les assets statiques du template
            copyTemplateAssets(template, siteDirectory);

        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la génération du site", e);
        }
    }

    private String generateSitePrefix(User user) {
        // Générer un préfixe unique pour le site de l'utilisateur
        return user.getId() + "-" +
                (user.getFullName())
                        .toLowerCase()
                        .replaceAll("\\s+", "-")
                        .replaceAll("[^a-z0-9-]", "");
    }

    private String generateCustomCss(SiteSettings settings) {
        // Générer le CSS personnalisé basé sur les paramètres utilisateur
        StringBuilder css = new StringBuilder();

        // Ajouter les variables CSS pour les couleurs
        css.append(":root {\n");
        css.append("  --primary-color: ").append(settings.getColorScheme().getPrimaryColor()).append(";\n");
        css.append("  --secondary-color: ").append(settings.getColorScheme().getSecondaryColor()).append(";\n");
        css.append("  --background-color: ").append(settings.getColorScheme().getBackground()).append(";\n");
        css.append("  --text-color: ").append(settings.getColorScheme().getText()).append(";\n");
        css.append("  --accent-color: ").append(settings.getColorScheme().getAccent()).append(";\n");
        css.append("}\n\n");

        // Ajouter les styles de typographie
        css.append("body {\n");
        css.append("  font-family: ").append(settings.getTypography().getBodyFont()).append(";\n");
        css.append("  font-size: ").append(settings.getTypography().getFontSizes().getBodySize()).append("px;\n");
        css.append("}\n\n");

        css.append("h1, h2, h3, h4, h5, h6 {\n");
        css.append("  font-family: ").append(settings.getTypography().getHeadingFont()).append(";\n");
        css.append("  font-weight: ").append(settings.getTypography().getHeadingWeight()).append(";\n");
        css.append("}\n\n");

        // Ajouter le CSS personnalisé de l'utilisateur
        if (settings.getCustomCss() != null && !settings.getCustomCss().isEmpty()) {
            css.append(settings.getCustomCss());
        }

        return css.toString();
    }

    private void copyTemplateAssets(String templateName, String destinationDir) throws IOException {
        // Copier les fichiers statiques du template vers le dossier de destination
        Path sourcePath = Paths.get("templates", templateName, "assets");
        Path destPath = Paths.get(destinationDir, "assets");

        Files.walkFileTree(sourcePath, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Path targetPath = destPath.resolve(sourcePath.relativize(file));
                Files.copy(file, targetPath, StandardCopyOption.REPLACE_EXISTING);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                Path targetDir = destPath.resolve(sourcePath.relativize(dir));
                Files.createDirectories(targetDir);
                return FileVisitResult.CONTINUE;
            }
        });
    }
}