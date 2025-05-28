package net.ossama.smartplatformeteacher.controller;

import jakarta.servlet.http.HttpServletRequest;
import net.ossama.smartplatformeteacher.DTO.CV.*;
import net.ossama.smartplatformeteacher.Model.User.User;
import net.ossama.smartplatformeteacher.repository.UserRepository;
import net.ossama.smartplatformeteacher.service.CVService;
import net.ossama.smartplatformeteacher.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cv")
public class CVController {

    @Autowired
    private CVService cvService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    // ==================== CV CRUD ====================

    @GetMapping
    public ResponseEntity<CvDTO> getCurrentUserCv() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();
            User user = userService.findByEmail(username);

            if (user == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            CvDTO cv = cvService.getCvByUserId(user.getId());
            return ResponseEntity.ok(cv);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{userId}")
    public ResponseEntity<CvDTO> getUserCv(@PathVariable Long userId) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();
            User currentUser = userService.findByEmail(username);

            if (currentUser == null || !currentUser.getId().equals(userId) && !hasAdminRole(auth)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            CvDTO cv = cvService.getCvByUserId(userId);
            return ResponseEntity.ok(cv);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping
    public ResponseEntity<CvDTO> saveOrUpdateCv(@RequestBody CvDTO cvDTO) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();
            User user = userService.findByEmail(username);

            if (user == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            CvDTO savedCv = cvService.saveOrUpdateCv(cvDTO, user.getId());
            return ResponseEntity.ok(savedCv);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<CvDTO> updateCv(@PathVariable Long id, @RequestBody CvDTO cvDTO) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();
            User user = userService.findByEmail(username);

            if (user == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            CvDTO savedCv = cvService.updateCv(id, cvDTO);
            return ResponseEntity.ok(savedCv);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{cvId}")
    public ResponseEntity<Void> deleteCV(@PathVariable Long cvId) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();
            User currentUser = userService.findByEmail(username);

            if (currentUser == null || !cvService.isCvOwnedByUser(cvId, currentUser.getId()) && !hasAdminRole(auth)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            cvService.deleteCv(cvId);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ==================== SECTIONS DU CV ====================

    // === EDUCATIONS ===

    @PostMapping("/{cvId}/education")
    public ResponseEntity<EducationDTO> addEducation(@PathVariable Long cvId, @RequestBody EducationDTO dto) {
        return ResponseEntity.ok(cvService.addEducation(cvId, dto));
    }

    @PutMapping("/{cvId}/education/{educationId}")
    public ResponseEntity<EducationDTO> updateEducation(
            @PathVariable Long cvId,
            @PathVariable Long educationId,
            @RequestBody EducationDTO dto) {
        return ResponseEntity.ok(cvService.updateEducation(educationId, dto));
    }

    @DeleteMapping("/{cvId}/education/{educationId}")
    public ResponseEntity<Void> deleteEducation(@PathVariable Long educationId) {
        cvService.deleteEducation(educationId);
        return ResponseEntity.noContent().build();
    }

    // === EXPERIENCES ===

    @PostMapping("/{cvId}/experience")
    public ResponseEntity<ExperienceDTO> addExperience(@PathVariable Long cvId, @RequestBody ExperienceDTO dto) {
        return ResponseEntity.ok(cvService.addExperience(cvId, dto));
    }

    @PutMapping("/{cvId}/experience/{experienceId}")
    public ResponseEntity<ExperienceDTO> updateExperience(
            @PathVariable Long experienceId,
            @RequestBody ExperienceDTO dto) {
        return ResponseEntity.ok(cvService.updateExperience(experienceId, dto));
    }

    @DeleteMapping("/{cvId}/experience/{experienceId}")
    public ResponseEntity<Void> deleteExperience( @PathVariable Long experienceId) {
        cvService.deleteExperience(experienceId);
        return ResponseEntity.noContent().build();
    }


    // === SKILLS ===

    @PostMapping("/{cvId}/skill")
    public ResponseEntity<SkillDTO> addSkill(@PathVariable Long cvId, @RequestBody SkillDTO dto) {
        return ResponseEntity.ok(cvService.addSkill(cvId, dto));
    }

    @PutMapping("/{cvId}/skill/{skillId}")
    public ResponseEntity<SkillDTO> updateSkill(
            @PathVariable Long skillId,
            @RequestBody SkillDTO dto) {
        return ResponseEntity.ok(cvService.updateSkill(skillId, dto));
    }

    @DeleteMapping("/{cvId}/skill/{skillId}")
    public ResponseEntity<Void> deleteSkill(@PathVariable Long skillId) {
        cvService.deleteSkill(skillId);
        return ResponseEntity.noContent().build();
    }

    // === LANGUAGES ===

    @PostMapping("/{cvId}/language")
    public ResponseEntity<LanguageDTO> addLanguage(@PathVariable Long cvId, @RequestBody LanguageDTO dto) {
        return ResponseEntity.ok(cvService.addLanguage(cvId, dto));
    }

    @PutMapping("/{cvId}/language/{languageId}")
    public ResponseEntity<LanguageDTO> updateLanguage(
            @PathVariable Long languageId,
            @RequestBody LanguageDTO dto) {
        return ResponseEntity.ok(cvService.updateLanguage(languageId, dto));
    }

    @DeleteMapping("/{cvId}/language/{languageId}")
    public ResponseEntity<Void> deleteLanguage(@PathVariable Long languageId) {
        cvService.deleteLanguage(languageId);
        return ResponseEntity.noContent().build();
    }

    // ==================== IMPORT / EXPORT ====================

    @PostMapping("/import")
    public ResponseEntity<CvDTO> importFromExternalSource(
            @RequestParam String source,
            @RequestParam String identifier) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();
            User user = userService.findByEmail(username);

            if (user == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            CvDTO updatedCv = cvService.importFromExternalSource(user.getId(), source, identifier);
            return ResponseEntity.ok(updatedCv);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{cvId}/export")
    public ResponseEntity<byte[]> exportCV(@PathVariable Long cvId, @RequestParam String format) {
        byte[] file = cvService.exportCV(cvId, format);
        return ResponseEntity.ok()
                .header("Content-Type", "application/octet-stream")
                .body(file);
    }

    // ==================== IA FEATURES ====================

    @PostMapping("/{cvId}/generate-summary")
    public ResponseEntity<String> generateAISummary(@PathVariable Long cvId) {
        try {
            String aiSummary = cvService.generateAISummary(cvId);
            return ResponseEntity.ok(aiSummary);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/{cvId}/enhance")
    public ResponseEntity<String> enhanceContent(
            @PathVariable Long cvId,
            @RequestParam String section,
            @RequestBody Map<String, String> payload) {
        String content = payload.get("content");
        String enhanced = cvService.enhanceContent(cvId, section, content);
        return ResponseEntity.ok(enhanced);
    }

    @GetMapping("/{cvId}/suggestions")
    public ResponseEntity<List<String>> getSuggestions(@PathVariable Long cvId) {
        List<String> suggestions = cvService.getSuggestions(cvId);
        return ResponseEntity.ok(suggestions);
    }

    // ==================== TEMPLATES ====================

    @GetMapping("/templates")
    public ResponseEntity<List<Map<String, Object>>> getAvailableTemplates() {
        return ResponseEntity.ok(cvService.getAvailableTemplates());
    }

    @PostMapping("/{cvId}/apply-template/{templateId}")
    public ResponseEntity<CvDTO> applyTemplate(@PathVariable Long cvId, @PathVariable Long templateId) {
        CvDTO updatedCv = cvService.applyTemplate(cvId, templateId);
        return ResponseEntity.ok(updatedCv);
    }

    // ==================== VALIDATION ====================

    @GetMapping("/{cvId}/validate")
    public ResponseEntity<Map<String, Object>> validateCV(@PathVariable Long cvId) {
        Map<String, Object> result = cvService.validateCV(cvId);
        return ResponseEntity.ok(result);
    }

    // ==================== UTILS ====================

    private boolean hasAdminRole(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}