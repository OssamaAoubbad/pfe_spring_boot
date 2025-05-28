package net.ossama.smartplatformeteacher.controller;

import java.util.List;
import java.util.Map;

import net.ossama.smartplatformeteacher.DTO.site.SiteSettingsDTO;
import net.ossama.smartplatformeteacher.DTO.site.WebsiteTemplateDTO;
import net.ossama.smartplatformeteacher.service.sebsite.EnhancedSiteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

import net.ossama.smartplatformeteacher.service.sebsite.SiteService;

/**
 * Contrôleur REST pour la gestion des sites web personnels des enseignants
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Site Web", description = "API pour la gestion des sites web personnels des enseignants")
@Slf4j
public class SiteController {

    private final EnhancedSiteService enhancedSiteService;
    private final SiteService siteService;


    @Autowired
    public SiteController(EnhancedSiteService enhancedSiteService, SiteService siteService) {
        this.enhancedSiteService = enhancedSiteService;

        this.siteService = siteService;
    }

    /**
     * Récupère les paramètres du site d'un utilisateur
     */
    @GetMapping("/users/{userId}/site-settings")
    @Operation(summary = "Récupérer les paramètres du site d'un utilisateur")
    public ResponseEntity<SiteSettingsDTO> getUserSiteSettings(@PathVariable Long userId) {
        log.debug("REST request to get site settings for user ID: {}", userId);
        return ResponseEntity.ok(enhancedSiteService.getSiteSettingsByUserId(userId));
    }

    /**
     * Met à jour les paramètres du site d'un utilisateur
     */
    @PutMapping("/users/{userId}/site-settings")
    @Operation(summary = "Mettre à jour les paramètres du site d'un utilisateur")
    public ResponseEntity<SiteSettingsDTO> updateUserSiteSettings(
            @PathVariable Long userId,
            @RequestBody SiteSettingsDTO settings) {
        log.debug("REST request to update site settings for user ID: {}", userId);
        return ResponseEntity.ok(enhancedSiteService.saveSiteSettings(userId, settings));
    }

    /**
     * Réinitialise les paramètres du site avec un thème par défaut
     */
    @PostMapping("/users/{userId}/reset-theme")
    @Operation(summary = "Réinitialiser les paramètres du site avec un thème par défaut")
    public ResponseEntity<SiteSettingsDTO> resetTheme(
            @PathVariable Long userId,
            @RequestBody Map<String, Long> requestBody) {
        log.debug("REST request to reset theme for user ID: {} with theme ID: {}", userId, requestBody.get("themeId"));
        Long themeId = requestBody.get("themeId");
        return ResponseEntity.ok(siteService.resetToDefaultTheme(userId, themeId));
    }

    /**
     * Génère une prévisualisation du site d'un utilisateur
     */
    @GetMapping("/users/{userId}/preview")
    @Operation(summary = "Générer une prévisualisation du site d'un utilisateur")
    public ResponseEntity<Map<String, String>> getWebsitePreviewUrl(@PathVariable Long userId) {
        log.debug("REST request to generate preview for user ID: {}", userId);
        String previewUrl = enhancedSiteService.generatePreviewUrl(userId);
        return ResponseEntity.ok(Map.of("url", previewUrl));
    }

    /**
     * Publie le site d'un utilisateur
     */
    @PostMapping("/users/{userId}/site-settings/publish")
    @Operation(summary = "Publier le site d'un utilisateur")
    public ResponseEntity<Map<String, String>> publishWebsite(@PathVariable Long userId) {
        log.debug("REST request to publish website for user ID: {}", userId);
        String url = enhancedSiteService.publishWebsite(userId);
        return ResponseEntity.ok(Map.of("url", url, "status", "published"));
    }

    /**
     * Récupère tous les templates disponibles
     */
    @GetMapping("/websites/templates")
    @Operation(summary = "Récupérer tous les templates disponibles")
    public ResponseEntity<List<WebsiteTemplateDTO>> getAvailableTemplates() {
        log.debug("REST request to get all website templates");
        return ResponseEntity.ok(siteService.getAllTemplates());
    }



    /**
     * Génère automatiquement un site web complet avec IA
     */
    @PostMapping("/users/{userId}/generate-complete-website")
    @Operation(summary = "Générer automatiquement un site web complet avec IA")
    public ResponseEntity<SiteSettingsDTO> generateCompleteWebsite(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "academic") String template,
            @RequestParam(defaultValue = "true") boolean enhanceWithAI) {

        SiteSettingsDTO result = enhancedSiteService.generateCompleteWebsite(userId, template, enhanceWithAI);
        return ResponseEntity.ok(result);
    }

    /**
     * Régénère une section spécifique avec l'IA
     */
    @PostMapping("/users/{userId}/regenerate-section/{sectionType}")
    @Operation(summary = "Régénérer une section spécifique avec l'IA")
    public ResponseEntity<SiteSettingsDTO> regenerateSection(
            @PathVariable Long userId,
            @PathVariable String sectionType) {

        SiteSettingsDTO result = enhancedSiteService.regenerateSection(userId, sectionType);
        return ResponseEntity.ok(result);
    }

    /**
     * Prévisualise le contenu généré par IA avant sauvegarde
     */
    @PostMapping("/users/{userId}/preview-ai-content/{sectionType}")
    @Operation(summary = "Prévisualiser le contenu généré par IA")
    public ResponseEntity<Map<String, String>> previewAIContent(
            @PathVariable Long userId,
            @PathVariable String sectionType) {

        String previewContent = enhancedSiteService.previewSectionContent(userId, sectionType);
        return ResponseEntity.ok(Map.of("content", previewContent));
    }
}