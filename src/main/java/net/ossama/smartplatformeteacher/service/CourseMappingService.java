package net.ossama.smartplatformeteacher.service;

import net.ossama.smartplatformeteacher.Model.Course.Course;
import net.ossama.smartplatformeteacher.Model.Course.CourseResource;
import net.ossama.smartplatformeteacher.DTO.CourseDTO;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

/**
 * Service pour convertir entre les entités Course et les DTOs CourseDTO
 */
@Service
public class CourseMappingService {

    /**
     * Convertit un DTO en entité Course pour la persistance
     */
    public Course dtoToEntity(CourseDTO dto) {
        Course course = new Course();

        // Mapper les propriétés simples
        course.setId(dto.getId()); // null pour les nouveaux cours
        course.setTitle(dto.getTitle());
        course.setDescription(dto.getDescription());
        course.setLevel(dto.getLevel());
        course.setDepartment(dto.getDepartment());
        course.setAcademicYear(dto.getAcademicYear());
        course.setLearningObjectives(dto.getLearningObjectives());
        course.setKeywords(dto.getKeywords());
        course.setPublished(dto.isPublished());
        course.setEstimatedHours(dto.getEstimatedHours());
        course.setAiGeneratedDescription(dto.getAiGeneratedDescription());

        // Convertir les ressources
        if (dto.getResources() != null) {
            dto.getResources().forEach(resourceDTO -> {
                CourseResource resource = new CourseResource();
                resource.setName(resourceDTO.getName());
                resource.setUrl(resourceDTO.getUrl());
                resource.setType(resourceDTO.getType());

                // Établir la relation bidirectionnelle correctement
                course.addResource(resource);
            });
        }

        return course;
    }

    /**
     * Convertit une entité Course en DTO pour l'envoi au frontend
     */
    public CourseDTO entityToDto(Course course) {
        CourseDTO dto = new CourseDTO();

        // Mapper les propriétés simples
        dto.setId(course.getId());
        dto.setTitle(course.getTitle());
        dto.setDescription(course.getDescription());
        dto.setLevel(course.getLevel());
        dto.setDepartment(course.getDepartment());
        dto.setAcademicYear(course.getAcademicYear());
        dto.setLearningObjectives(course.getLearningObjectives());
        dto.setKeywords(course.getKeywords());
        dto.setPublished(course.isPublished());
        dto.setEstimatedHours(course.getEstimatedHours());
        dto.setAiGeneratedDescription(course.getAiGeneratedDescription());
        // Convertir les ressources sans créer de références circulaires
        if (course.getResources() != null) {
            dto.setResources(course.getResources().stream()
                    .map(resource -> {
                        CourseDTO.CourseResourceDTO resourceDTO = new CourseDTO.CourseResourceDTO();
                        resourceDTO.setId(resource.getId());
                        resourceDTO.setName(resource.getName());
                        resourceDTO.setUrl(resource.getUrl());
                        resourceDTO.setType(resource.getType());
                        return resourceDTO;
                    })
                    .collect(Collectors.toList()));
        }

        return dto;
    }
}