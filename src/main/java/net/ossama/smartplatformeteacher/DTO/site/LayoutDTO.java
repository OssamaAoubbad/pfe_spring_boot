package net.ossama.smartplatformeteacher.DTO.site;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour les paramètres de mise en page du site web
 * Utilisé dans SiteSettingsDTO pour transmettre les options de structure du site
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LayoutDTO {
    /**
     * Largeur du conteneur principal
     * Valeurs compatibles avec TailwindCSS: "max-w-4xl", "max-w-5xl", "max-w-6xl", "max-w-7xl"
     */
    private String containerWidth = "max-w-6xl";

    /**
     * Style de l'en-tête du site
     * Valeurs possibles: "sticky", "standard", "minimal", "prominent"
     */
    private String headerStyle = "standard";

    /**
     * Style du pied de page
     * Valeurs possibles: "simple", "detailed", "minimal"
     */
    private String footerStyle = "simple";

    /**
     * Position de la navigation principale
     * Valeurs possibles: "top", "left", "right"
     */
    private String navigationPosition = "top";

    /**
     * Position de la barre latérale (si activée)
     * Valeurs possibles: "left", "right"
     */
    private String sidebarPosition = "right";

    /**
     * Indique si la barre latérale doit être affichée
     */
    private boolean showSidebar = false;

    /**
     * Constructeur avec les paramètres principaux
     */
    public LayoutDTO(String containerWidth, String headerStyle, String footerStyle, String navigationPosition) {
        this.containerWidth = containerWidth;
        this.headerStyle = headerStyle;
        this.footerStyle = footerStyle;
        this.navigationPosition = navigationPosition;
        this.sidebarPosition = "right";
        this.showSidebar = false;
    }
}