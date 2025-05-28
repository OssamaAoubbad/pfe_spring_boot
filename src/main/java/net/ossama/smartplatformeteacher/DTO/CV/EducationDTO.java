package net.ossama.smartplatformeteacher.DTO.CV;



import lombok.*;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EducationDTO {

    private Long id;

    @NotBlank(message = "Le diplôme est obligatoire")
    private String degree;

    @NotBlank(message = "L'établissement est obligatoire")
    private String institution;

    private String department;

    private String location;

    @NotBlank(message = "La date de début est obligatoire")
    private String startDate;

    private String endDate;

    private String description;

    @NotNull(message = "L'ordre d'affichage est obligatoire")
    private Integer displayOrder;

    // Champs supplémentaires pour le contexte académique
    private String fieldOfStudy;
    private String grade;
    private String honors;
    private String thesis;
    private String supervisor;
    private Boolean current;
}



