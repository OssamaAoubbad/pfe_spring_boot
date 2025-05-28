package net.ossama.smartplatformeteacher.DTO.CV;
import lombok.*;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LanguageDTO {

    private Long id;

    @NotBlank(message = "Le nom de la langue est obligatoire")
    private String name;

    @NotBlank(message = "Le niveau est obligatoire")
    @Pattern(regexp = "^(A1|A2|B1|B2|C1|C2)$", message = "Le niveau doit être A1, A2, B1, B2, C1 ou C2")
    private String level;

    @NotNull(message = "L'ordre d'affichage est obligatoire")
    private Integer displayOrder;

    // Champs supplémentaires pour le contexte académique
    private String nativeLanguage; // Langue maternelle
    private String speakingLevel;
    private String listeningLevel;
    private String readingLevel;
    private String writingLevel;

    // Certifications linguistiques
    private String certification; // TOEFL, IELTS, DELF, etc.
    private String certificationScore;
    private String certificationDate;
    private String certificationValidUntil;

    // Contexte d'utilisation
    private String usageContext; // Academic, Professional, Personal
    private Boolean canTeachIn; // Peut enseigner dans cette langue
    private Boolean canResearchIn; // Peut faire de la recherche dans cette langue
    private Boolean canPublishIn; // Peut publier dans cette langue

    // Expérience internationale
    private String countriesLivedIn;
    private Integer monthsAbroad;
    private String academicExchanges;
}