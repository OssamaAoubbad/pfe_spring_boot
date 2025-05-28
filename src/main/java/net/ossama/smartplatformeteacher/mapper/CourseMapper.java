package net.ossama.smartplatformeteacher.mapper;

import java.util.List;
import java.util.stream.Collectors;

import net.ossama.smartplatformeteacher.DTO.CourseDTO;
import net.ossama.smartplatformeteacher.Model.Course.Course;
import net.ossama.smartplatformeteacher.Model.Course.CourseResource;

public class CourseMapper {

    public static CourseDTO toDTO(Course course) {
        if (course == null) return null;

        CourseDTO dto = new CourseDTO();
        dto.setId(course.getId());
        dto.setTitle(course.getTitle());
        dto.setDescription(course.getDescription());
        dto.setAiGeneratedDescription(course.getAiGeneratedDescription());
        dto.setLevel(course.getLevel());
        dto.setAcademicYear(course.getAcademicYear());
        dto.setKeywords(course.getKeywords());
        dto.setLearningObjectives(course.getLearningObjectives());
        dto.setDepartment(course.getDepartment());
        dto.setEstimatedHours(course.getEstimatedHours());
        dto.setPublished(course.isPublished());

        // ➕ Ajoute le mapping des resources ici
        List<CourseDTO.CourseResourceDTO> resourceDTOs = course.getResources()
                .stream()
                .map(resource -> new CourseDTO.CourseResourceDTO(
                        resource.getId(),
                        resource.getName(),
                        resource.getUrl(),
                        resource.getType()
                ))
                .collect(Collectors.toList());

        dto.setResources(resourceDTOs);

        return dto;
    }
}
