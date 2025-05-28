/*
package net.ossama.smartplatformeteacher.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CvDTO {
    private Long id;
    private Long userId; // Pour lier au User

    private String title;
    private String summary;

    // On inclut directement les listes d'objets associés
    private List<EducationDTO> educations = new ArrayList<>();
    private List<ExperienceDTO> experiences = new ArrayList<>();
    private List<SkillDTO> skills = new ArrayList<>();
    private List<LanguageDTO> languages = new ArrayList<>();

    // IDs des publications pour éviter la récursion
    private List<Long> publicationIds = new ArrayList<>();

    private String websiteUrl;
    private String linkedinUrl;
    private String researchGateUrl;
    private String orcidId;

    // DTO imbriqués
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EducationDTO {
        private Long id;
        private String degree;
        private String institution;
        private String department;
        private String location;
        private String startDate;
        private String endDate;
        private String description;
        private Integer displayOrder;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExperienceDTO {
        private Long id;
        private String position;
        private String company;
        private String location;
        private String startDate;
        private String endDate;
        private Boolean current;
        private String description;
        private List<String> responsibilities = new ArrayList<>();
        private Integer displayOrder;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SkillDTO {
        private Long id;
        private String name;
        private Integer level;
        private String category;
        private Integer displayOrder;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LanguageDTO {
        private Long id;
        private String name;
        private String level;
        private Integer displayOrder;
    }
}*/
