package net.ossama.smartplatformeteacher.DTO.site;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour les paramètres de typographie du site web
 * Utilisé dans SiteSettingsDTO pour transmettre les styles de texte personnalisés
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TypographyDTO {
    /**
     * Police utilisée pour les titres et en-têtes
     * Valeurs possibles: "font-serif", "font-sans", "font-mono", "font-PlayfairDisplay", etc.
     */
    private String headingFont = "font-serif";

    /**
     * Police utilisée pour le texte principal du corps
     * Valeurs possibles: "font-sans", "font-serif", "font-mono", "font-OpenSans", etc.
     */
    private String bodyFont = "font-sans";

    /**
     * Poids de police pour les titres
     * Valeurs possibles: "font-normal", "font-medium", "font-semibold", "font-bold"
     */
    private String headingWeight = "font-bold";

    /**
     * Tailles de police pour différents éléments du site
     * Contient les tailles pour titres et corps de texte
     */
    private FontSizesDTO fontSizes = new FontSizesDTO();

    /**
     * Constructeur avec valeurs par défaut pour les tailles
     */
    public TypographyDTO(String headingFont, String bodyFont, String headingWeight) {
        this.headingFont = headingFont;
        this.bodyFont = bodyFont;
        this.headingWeight = headingWeight;
        this.fontSizes = new FontSizesDTO("28", "16");
    }

    /**
     * DTO imbriqué pour les tailles de police
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FontSizesDTO {
        /**
         * Taille des titres en pixels
         */
        private String headingSize = "28";

        /**
         * Taille du texte principal en pixels
         */
        private String bodySize = "16";
    }
}
