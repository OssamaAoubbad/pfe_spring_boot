package net.ossama.smartplatformeteacher.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.ossama.smartplatformeteacher.Model.User.ExternalProfile;
import net.ossama.smartplatformeteacher.Model.User.User;
import net.ossama.smartplatformeteacher.DTO.profile.ApiResponse;
import net.ossama.smartplatformeteacher.DTO.profile.ExternalProfileDTO;
import net.ossama.smartplatformeteacher.DTO.profile.UserProfileDTO;
import net.ossama.smartplatformeteacher.service.UserProfileService;
import net.ossama.smartplatformeteacher.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserProfileController {

    private final UserProfileService userProfileService;
    private  final UserService userService;

    // ========== Profile CRUD Operations ==========

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or authentication.name == @userProfileService.getUserById(#id).email")
    public ResponseEntity<ApiResponse<User>> getUserById(@PathVariable Long id) {
        User user = userProfileService.getUserById(id);
        return ResponseEntity.ok(
                ApiResponse.<User>builder()
                        .success(true)
                        .message("User retrieved successfully")
                        .data(user)
                        .build()
        );
    }

    @GetMapping("/{id}/profile")
   // @PreAuthorize("hasRole('ADMIN') or authentication.name == @userProfileService.getUserById(#id).email")
    public ResponseEntity<ApiResponse<UserProfileDTO>> getUserProfile(@PathVariable Long id) {
        UserProfileDTO profile = userProfileService.getUserProfile(id);
        return ResponseEntity.ok(
                ApiResponse.<UserProfileDTO>builder()
                        .success(true)
                        .message("Profile retrieved successfully")
                        .data(profile)
                        .build()
        );
    }

    @GetMapping("/profile/me")
    public ResponseEntity<ApiResponse<UserProfileDTO>> getCurrentUserProfile() {
        UserProfileDTO profile = userProfileService.getCurrentUserProfile();
        return ResponseEntity.ok(
                ApiResponse.<UserProfileDTO>builder()
                        .success(true)
                        .message("Current user profile retrieved successfully")
                        .data(profile)
                        .build()
        );
    }

    @PutMapping("/{id}/profile")
    //@PreAuthorize("hasRole('ADMIN') or authentication.name == @userProfileService.getUserById(#id).email")
    public ResponseEntity<ApiResponse<User>> updateUserProfile(@PathVariable Long id,
                                                               @Valid @RequestBody UserProfileDTO profileDTO) {
        User updatedUser = userProfileService.updateUserProfile(id, profileDTO);
        return ResponseEntity.ok(
                ApiResponse.<User>builder()
                        .success(true)
                        .message("Profile updated successfully")
                        .data(updatedUser)
                        .build()
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or authentication.name == @userProfileService.getUserById(#id).email")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userProfileService.deleteUser(id);
        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("User deleted successfully")
                        .build()
        );
    }

    // ========== Profile Picture Management ==========

    @PostMapping(value = "/{id}/profile-picture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('USER') or authentication.name == @userProfileService.getUserById(#id).email")
    public ResponseEntity<ApiResponse<String>> uploadProfilePicture(@PathVariable Long id,
                                                                    @RequestParam("file") MultipartFile file) {



        try {
            String fileUrl = userProfileService.uploadProfilePicture(id, file);
            return ResponseEntity.ok(
                    ApiResponse.<String>builder()
                            .success(true)
                            .message("Profile picture uploaded successfully")
                            .data(fileUrl)
                            .build()
            );
        } catch (IOException e) {
            log.error("Failed to upload profile picture for user {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.<String>builder()
                            .success(false)
                            .message("Failed to upload profile picture: " + e.getMessage())
                            .build()
                    );
        }
    }

    @PostMapping(value = "/me/profile-picture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<String>> uploadCurrentUserProfilePicture(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        try {
            String currentUserEmail = authentication.getName();
            User currentUser = userService.findByEmail(currentUserEmail);

            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.<String>builder()
                                .success(false)
                                .message("Utilisateur non trouvé")
                                .build());
            }

            String fileUrl = userProfileService.uploadProfilePicture(currentUser.getId(), file);

            return ResponseEntity.ok(
                    ApiResponse.<String>builder()
                            .success(true)
                            .message("Photo de profil uploadée avec succès")
                            .data(fileUrl)
                            .build()
            );
        } catch (IOException e) {
            log.error("Failed to upload profile picture", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.<String>builder()
                            .success(false)
                            .message("Erreur lors de l'upload: " + e.getMessage())
                            .build()
                    );
        }
    }
    @DeleteMapping("/{id}/profile-picture")
    @PreAuthorize("hasRole('ADMIN') or authentication.name == @userProfileService.getUserById(#id).email")
    public ResponseEntity<ApiResponse<Void>> deleteProfilePicture(@PathVariable Long id) {
        userProfileService.deleteProfilePicture(id);
        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Profile picture deleted successfully")
                        .build()
        );
    }

    // ========== External Profiles Management ==========

    @GetMapping("/{id}/external-profiles")
    @PreAuthorize("hasRole('ADMIN') or authentication.name == @userProfileService.getUserById(#id).email")
    public ResponseEntity<ApiResponse<List<ExternalProfile>>> getUserExternalProfiles(@PathVariable Long id) {
        List<ExternalProfile> externalProfiles = userProfileService.getUserExternalProfiles(id);
        return ResponseEntity.ok(
                ApiResponse.<List<ExternalProfile>>builder()
                        .success(true)
                        .message("External profiles retrieved successfully")
                        .data(externalProfiles)
                        .build()
        );
    }

    @PostMapping("/{id}/external-profiles")
    @PreAuthorize("hasRole('ADMIN') or authentication.name == @userProfileService.getUserById(#id).email")
    public ResponseEntity<ApiResponse<ExternalProfile>> addExternalProfile(@PathVariable Long id,
                                                                           @Valid @RequestBody ExternalProfileDTO externalProfileDTO) {
        ExternalProfile externalProfile = userProfileService.addExternalProfile(id, externalProfileDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<ExternalProfile>builder()
                        .success(true)
                        .message("External profile added successfully")
                        .data(externalProfile)
                        .build()
                );
    }

    @DeleteMapping("/{id}/external-profiles/{profileId}")
    @PreAuthorize("hasRole('ADMIN') or authentication.name == @userProfileService.getUserById(#id).email")
    public ResponseEntity<ApiResponse<Void>> removeExternalProfile(@PathVariable Long id,
                                                                   @PathVariable Long profileId) {
        userProfileService.removeExternalProfile(id, profileId);
        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("External profile removed successfully")
                        .build()
        );
    }

    // ========== Profile Statistics and Analytics ==========

    @GetMapping("/{id}/stats")
    @PreAuthorize("hasRole('ADMIN') or authentication.name == @userProfileService.getUserById(#id).email")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserProfileStats(@PathVariable Long id) {
        Map<String, Object> stats = userProfileService.getUserProfileStats(id);
        return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                        .success(true)
                        .message("Profile statistics retrieved successfully")
                        .data(stats)
                        .build()
        );
    }

    // ========== Utility Endpoints ==========

    @GetMapping("/profile-types")
    public ResponseEntity<ApiResponse<Map<String, String>>> getSupportedProfileTypes() {
        Map<String, String> profileTypes = Map.of(
                "ORCID", "ORCID researcher profile",
                "ResearchGate", "ResearchGate profile",
                "Google Scholar", "Google Scholar profile",
                "HAL", "HAL archive profile",
                "LinkedIn", "LinkedIn professional profile",
                "Academia", "Academia.edu profile"
        );

        return ResponseEntity.ok(
                ApiResponse.<Map<String, String>>builder()
                        .success(true)
                        .message("Supported profile types retrieved successfully")
                        .data(profileTypes)
                        .build()
        );
    }

    @PostMapping("/{id}/validate-profile")
    @PreAuthorize("hasRole('ADMIN') or authentication.name == @userProfileService.getUserById(#id).email")
    public ResponseEntity<ApiResponse<Map<String, Object>>> validateProfile(@PathVariable Long id) {
        Map<String, Object> stats = userProfileService.getUserProfileStats(id);
        double completeness = (Double) stats.get("profileCompleteness");

        Map<String, Object> validation = Map.of(
                "isComplete", completeness >= 80.0,
                "completeness", completeness,
                "requiredFields", getRequiredFieldsStatus(id),
                "recommendations", getProfileRecommendations(completeness)
        );

        return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                        .success(true)
                        .message("Profile validation completed")
                        .data(validation)
                        .build()
        );
    }

    // ========== Helper Methods ==========

    private Map<String, Boolean> getRequiredFieldsStatus(Long userId) {
        User user = userProfileService.getUserById(userId);
        return Map.of(
                "fullName", user.getFullName() != null && !user.getFullName().trim().isEmpty(),
                "email", user.getEmail() != null && !user.getEmail().trim().isEmpty(),
                "institution", user.getInstitution() != null && !user.getInstitution().trim().isEmpty(),
                "department", user.getDepartment() != null && !user.getDepartment().trim().isEmpty(),
                "position", user.getPosition() != null && !user.getPosition().trim().isEmpty(),
                "bio", user.getBio() != null && !user.getBio().trim().isEmpty(),
                "profilePicture", user.getProfilePictureUrl() != null && !user.getProfilePictureUrl().trim().isEmpty(),
                "phoneNumber", user.getPhoneNumber() != null && !user.getPhoneNumber().trim().isEmpty()
        );
    }

    private List<String> getProfileRecommendations(double completeness) {
        if (completeness >= 90.0) {
            return List.of("Excellent! Your profile is nearly complete.", "Consider adding more external profiles to increase visibility.");
        } else if (completeness >= 70.0) {
            return List.of("Good progress! Add missing information to improve your profile.", "Consider uploading a professional photo.", "Add your contact information.");
        } else if (completeness >= 50.0) {
            return List.of("Your profile needs more information.", "Add your institution and department.", "Write a professional bio.", "Upload a profile picture.");
        } else {
            return List.of("Your profile is incomplete.", "Fill in all basic information.", "Add your professional details.", "Upload a profile picture.", "Write a comprehensive bio.");
        }
    }
}
