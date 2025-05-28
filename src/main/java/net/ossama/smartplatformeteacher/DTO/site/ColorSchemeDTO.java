package net.ossama.smartplatformeteacher.DTO.site;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour les paramètres de couleur du site web
 * Utilisé dans SiteSettingsDTO pour transmettre les couleurs personnalisées
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ColorSchemeDTO {
    /**
     * Couleur principale utilisée pour les en-têtes, boutons et liens
     * Format hexadécimal (#RRGGBB)
     */
    private String primary = "#3B82F6";  // blue-500 par défaut

    /**
     * Couleur secondaire utilisée pour les accents et éléments de support
     * Format hexadécimal (#RRGGBB)
     */
    private String secondary = "#10B981"; // emerald-500 par défaut

    /**
     * Couleur d'arrière-plan du site
     * Format hexadécimal (#RRGGBB)
     */
    private String background = "#F9FAFB"; // gray-50 par défaut

    /**
     * Couleur principale du texte
     * Format hexadécimal (#RRGGBB)
     */
    private String text = "#1F2937";      // gray-800 par défaut

    /**
     * Couleur d'accent utilisée pour les éléments de mise en évidence
     * Format hexadécimal (#RRGGBB)
     */
    private String accent = "#8B5CF6";    // violet-500 par défaut

    /**
     * Couleur d'arrière-plan de l'en-tête (headerBg)
     * Si null, utilise la couleur d'arrière-plan principale
     * Format hexadécimal (#RRGGBB)
     */
    private String headerBg;

    /**
     * Couleur d'arrière-plan du pied de page (footerBg)
     * Si null, utilise la couleur primaire
     * Format hexadécimal (#RRGGBB)
     */
    private String footerBg;
}