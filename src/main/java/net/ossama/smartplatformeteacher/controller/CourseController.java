package net.ossama.smartplatformeteacher.controller;

import net.ossama.smartplatformeteacher.DTO.CourseDTO;
import net.ossama.smartplatformeteacher.Model.Course.Course;
import net.ossama.smartplatformeteacher.Model.User.User;
import net.ossama.smartplatformeteacher.service.CourseMappingService;
import net.ossama.smartplatformeteacher.service.CourseService;
import net.ossama.smartplatformeteacher.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private UserService userService;

    @Autowired
    private CourseMappingService mappingService;

    /**
     * Créer un nouveau cours
     */
    @PostMapping
    public ResponseEntity<CourseDTO> createCourse(@RequestBody CourseDTO courseDTO) {
        try {
            System.out.println(courseDTO.getAcademicYear());
            System.out.println(courseDTO.getTitle());

            // Récupérer l'utilisateur connecté
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();
            User currentUser = userService.findByEmail(email);

            // Convertir DTO en entité
            Course course = mappingService.dtoToEntity(courseDTO);

            // Définir l'utilisateur propriétaire du cours
            course.setUser(currentUser);

            // Sauvegarder le cours
            Course savedCourse = courseService.createCourse(course);

            // Convertir l'entité sauvegardée en DTO pour la réponse
            CourseDTO savedDTO = mappingService.entityToDto(savedCourse);

            return new ResponseEntity<>(savedDTO, HttpStatus.CREATED);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Récupérer tous les cours d'un utilisateur
     */
    @GetMapping
    public ResponseEntity<List<CourseDTO>> getUserCourses() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();
            User currentUser = userService.findByEmail(email);

            List<Course> courses = courseService.getCoursesByUser(currentUser.getId());

            // Convertir toutes les entités en DTOs
            List<CourseDTO> courseDTOs = courses.stream()
                    .map(course -> mappingService.entityToDto(course))
                    .collect(Collectors.toList());

            return new ResponseEntity<>(courseDTOs, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }





    //generer resumer

    @PostMapping("/{id}/generate-summary")
    public ResponseEntity<Map<String, String>> generateSummary(@PathVariable Long id) {
        try {
            Optional<Course> optionalCourse = courseService.getCourse(id);
            if (optionalCourse.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            Course course = optionalCourse.get();

            // Générer le résumé IA
            String summary = courseService.generateCourseSummary(course);

            // Mettre à jour le cours si nécessaire
            course.setAiGeneratedDescription(summary);
            courseService.updateAiSummary(id, course.getAiGeneratedDescription()); // ou updatePartially

            // Préparer réponse JSON
            Map<String, String> response = new HashMap<>();
            response.put("summary", summary);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    /**
     * Récupérer un cours par son ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<CourseDTO> getCourseById(@PathVariable Long id) {
        try {
            Optional<Course> optionalCourse = courseService.getCourse(id);

            if (optionalCourse.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            Course course = optionalCourse.get();

            // Vérifier que l'utilisateur connecté est le propriétaire du cours
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();
            User currentUser = userService.findByEmail(email);

            if (!course.getUser().getId().equals(currentUser.getId())) {
                return new ResponseEntity<>(HttpStatus.FORBIDDEN);
            }

            CourseDTO courseDTO = mappingService.entityToDto(course);

            return new ResponseEntity<>(courseDTO, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Mettre à jour un cours existant
     */
    @PutMapping("/{id}")
    public ResponseEntity<CourseDTO> updateCourse(@PathVariable Long id, @RequestBody CourseDTO courseDTO) {
        try {
            Optional<Course> optionalCourse = courseService.getCourse(id);

            if (!optionalCourse.isPresent()) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            Course existingCourse = optionalCourse.get();

            // Vérifier que l'utilisateur connecté est le propriétaire du cours
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();
            User currentUser = userService.findByEmail(email);

            if (!existingCourse.getUser().getId().equals(currentUser.getId())) {
                return new ResponseEntity<>(HttpStatus.FORBIDDEN);
            }

            // Mettre à jour l'id pour s'assurer de la mise à jour du bon cours
            courseDTO.setId(id);

            // Convertir DTO en entité et conserver l'utilisateur existant
            Course courseToUpdate = mappingService.dtoToEntity(courseDTO);
            courseToUpdate.setUser(existingCourse.getUser());

            // Sauvegarder les modifications
            Course updatedCourse = courseService.updateCourse(id, courseToUpdate);

            // Convertir l'entité mise à jour en DTO pour la réponse
            CourseDTO updatedDTO = mappingService.entityToDto(updatedCourse);

            return new ResponseEntity<>(updatedDTO, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Supprimer un cours
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        try {
            Optional<Course> optionalCourse = courseService.getCourse(id);

            if (!optionalCourse.isPresent()) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            Course course = optionalCourse.get();

            // Vérifier que l'utilisateur connecté est le propriétaire du cours
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();
            User currentUser = userService.findByEmail(email);

            if (!course.getUser().getId().equals(currentUser.getId())) {
                return new ResponseEntity<>(HttpStatus.FORBIDDEN);
            }

            courseService.deleteCourse(id);

            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Rechercher des cours par mot-clé
     */
    @GetMapping("/search")
    public ResponseEntity<List<CourseDTO>> searchCourses(@RequestParam String keyword) {
        try {
            List<Course> courses = courseService.searchCourses(keyword);

            // Convertir toutes les entités en DTOs
            List<CourseDTO> courseDTOs = courses.stream()
                    .map(course -> mappingService.entityToDto(course))
                    .collect(Collectors.toList());

            return new ResponseEntity<>(courseDTOs, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}