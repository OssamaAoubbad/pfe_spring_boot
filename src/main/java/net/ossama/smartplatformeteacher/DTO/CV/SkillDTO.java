package net.ossama.smartplatformeteacher.DTO.CV;

import lombok.*;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SkillDTO {

    private Long id;

    @NotBlank(message = "Le nom de la compétence est obligatoire")
    private String name;

    @NotNull(message = "Le niveau est obligatoire")
    @Min(value = 1, message = "Le niveau doit être entre 1 et 5")
    @Max(value = 5, message = "Le niveau doit être entre 1 et 5")
    private Integer level;

    private String category;

    @NotNull(message = "L'ordre d'affichage est obligatoire")
    private Integer displayOrder;

    // Champs supplémentaires pour le contexte académique
    private String subcategory;
    private String description;
    private Integer yearsOfExperience;
    private String proficiencyLevel; // Beginner, Intermediate, Advanced, Expert
    private String certification;
    private String lastUsed;
    private Boolean endorsed;
    private Integer endorsementCount;

    // Pour les compétences techniques spécifiques
    private String version; // Pour les langages/frameworks
    private String context; // Research, Teaching, Industry
}