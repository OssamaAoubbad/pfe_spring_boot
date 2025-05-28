package net.ossama.smartplatformeteacher.DTO.CV;

import lombok.*;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.ArrayList;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExperienceDTO {

    private Long id;

    @NotBlank(message = "Le poste est obligatoire")
    private String position;

    @NotBlank(message = "L'entreprise/organisation est obligatoire")
    private String company;

    private String location;

    @NotBlank(message = "La date de début est obligatoire")
    private String startDate;

    private String endDate;

    private Boolean current;

    private String description;

    private List<String> responsibilities = new ArrayList<>();

    @NotNull(message = "L'ordre d'affichage est obligatoire")
    private Integer displayOrder;

    // Champs supplémentaires pour le contexte académique
    private String experienceType; // Teaching, Research, Administrative, Industry
    private String department;
    private String faculty;
    private List<String> achievements = new ArrayList<>();
    private List<String> publications = new ArrayList<>();
    private List<String> projects = new ArrayList<>();
    private String contractType; // CDI, CDD, Vacation, etc.
    private Integer hoursPerWeek;
}