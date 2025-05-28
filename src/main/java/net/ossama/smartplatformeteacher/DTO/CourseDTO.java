package net.ossama.smartplatformeteacher.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.ossama.smartplatformeteacher.Model.Course.CourseLevel;
import net.ossama.smartplatformeteacher.Model.Course.ResourceType;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO pour la création et la mise à jour d'un cours,
 * évitant les références circulaires lors de la sérialisation JSON
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseDTO {
    private Long id;
    private String title;
    private String description;
    private CourseLevel level;
    private String department;
    private String academicYear;
    private Integer estimatedHours;
    private List<String> learningObjectives = new ArrayList<>();
    private List<String> keywords = new ArrayList<>();
    private boolean published;
    private List<CourseResourceDTO> resources = new ArrayList<>();
    private  String aiGeneratedDescription;

    /**
     * DTO imbriqué pour les ressources du cours
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CourseResourceDTO {
        private Long id;
        private String name;
        private String url;
        private ResourceType type;
    }
}
