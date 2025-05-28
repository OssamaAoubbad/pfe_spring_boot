package net.ossama.smartplatformeteacher.service;

import net.ossama.smartplatformeteacher.Model.Course.Course;
import net.ossama.smartplatformeteacher.repository.CourseRepository;
import net.ossama.smartplatformeteacher.service.ai.AIContentGenerationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class CourseService {
    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private AIContentGenerationService aiService;

    @Transactional
    public Course createCourse(Course course) {
        // Génération de description via IA

      /*  if (course.getDescription() != null) {
            String aiDescription = aiService.generateCourseDescription(course);
            course.setAiGeneratedDescription(aiDescription);
        }*/

        course.setCreatedAt(LocalDate.now());
        course.setUpdatedAt(LocalDate.now());
        return courseRepository.save(course);
    }

    @Transactional(readOnly = true)
    public List<Course> getCoursesByUser(Long userId) {
        List<Course> courses = courseRepository.findCoursesWithResourcesByUserId(userId);

        // Forcer l'initialisation des collections lazy
        courses.forEach(course -> {
            course.getLearningObjectives().size();
            course.getKeywords().size();
        });

        return courses;
    }


    @Transactional
    public Course updateCourse(Long courseId, Course updatedCourse) {
        return courseRepository.findById(courseId)
                .map(existingCourse -> {
                    existingCourse.setTitle(updatedCourse.getTitle());
                    existingCourse.setDescription(updatedCourse.getDescription());
                    existingCourse.setLevel(updatedCourse.getLevel());
                    existingCourse.setUpdatedAt(LocalDate.now());

                    // Régénération de la description IA
                    //String aiDescription = aiService.generateCourseDescription(existingCourse);
                    //existingCourse.setAiGeneratedDescription(aiDescription);

                    return courseRepository.save(existingCourse);
                })
                .orElseThrow(() -> new RuntimeException("Cours non trouvé"));
    }

    @Transactional
    public void deleteCourse(Long courseId) {
        courseRepository.deleteById(courseId);
    }
    @Transactional
    public Optional<Course> getCourse(Long courseId) {
        return courseRepository.findById(courseId);
    }

    @Transactional(readOnly = true)
    public List<Course> searchCourses(String keyword) {
        return courseRepository.searchCourses(keyword);
    }



    // Ou créez une méthode spécifique pour le résumé
    @Transactional
    public Course updateAiSummary(Long id, String aiSummary) {
        Optional<Course> optionalCourse = courseRepository.findById(id);

        if (optionalCourse.isEmpty()) {
            throw new RuntimeException("Course not found with id: " + id);
        }

        Course course = optionalCourse.get();
        course.setAiGeneratedDescription(aiSummary);

        return courseRepository.save(course);
    }

    public String generateCourseSummary(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Le cours ne peut pas être null");
        }

        try {
            return aiService.generateCourseDescription(course);
        } catch (Exception e) {
            // Enregistrer l'erreur
            System.err.println("Erreur lors de la génération du résumé IA : " + e.getMessage());
            return "Impossible de générer le résumé pour ce cours.";
        }
    }
}