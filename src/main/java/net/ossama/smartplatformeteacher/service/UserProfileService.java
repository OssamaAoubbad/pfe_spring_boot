package net.ossama.smartplatformeteacher.service;

import net.ossama.smartplatformeteacher.Model.User.ExternalProfile;
import net.ossama.smartplatformeteacher.Model.User.Role;
import net.ossama.smartplatformeteacher.Model.User.User;
import net.ossama.smartplatformeteacher.DTO.profile.ExternalProfileDTO;
import net.ossama.smartplatformeteacher.DTO.profile.UserProfileDTO;
import net.ossama.smartplatformeteacher.exception.ResourceNotFoundException;
import net.ossama.smartplatformeteacher.exception.UnauthorizedException;
import net.ossama.smartplatformeteacher.exception.ValidationException;
import net.ossama.smartplatformeteacher.repository.ExternalProfileRepository;
import net.ossama.smartplatformeteacher.repository.RoleRepository;
import net.ossama.smartplatformeteacher.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserProfileService {

    private final UserRepository userRepository;
    private final ExternalProfileRepository externalProfileRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.upload.dir:uploads}")
    private String uploadDirectory;

    @Value("${app.upload.max-size:5242880}") // 5MB
    private long maxFileSize;

    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/gif"
    );

    private static final Map<String, Pattern> EXTERNAL_PROFILE_PATTERNS = Map.of(
            "ORCID", Pattern.compile("^https://orcid\\.org/\\d{4}-\\d{4}-\\d{4}-\\d{3}[0-9X]$"),
            "ResearchGate", Pattern.compile("^https://www\\.researchgate\\.net/profile/[\\w\\-\\.]+$"),
            "Google Scholar", Pattern.compile("^https://scholar\\.google\\.[a-z]{2,3}/citations\\?user=[\\w\\-_]+$"),
            "HAL", Pattern.compile("^https://hal\\.[\\w\\-\\.]+/search/index/\\?q=.*$"),
            "LinkedIn", Pattern.compile("^https://www\\.linkedin\\.com/in/[\\w\\-]+/?$"),
            "Academia", Pattern.compile("^https://[\\w\\-\\.]+\\.academia\\.edu/[\\w\\-\\.]+$")
    );

    // ========== CRUD Operations ==========

    public User createUser(User user) {
        validateUserData(user);
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        Set<Role> roles = new HashSet<>();
        roles.add(roleRepository.findByName("USER")
                .orElseThrow(() -> new ResourceNotFoundException("Role USER not found")));
        user.setRoles(roles);
        user.setEnabled(true);

        log.info("Creating new user: {}", user.getEmail());
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }

    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    @Transactional(readOnly = true)
    public UserProfileDTO getUserProfile(Long userId) {
        User user = getUserById(userId);
        return convertToProfileDTO(user);
    }

    @Transactional(readOnly = true)
    public UserProfileDTO getCurrentUserProfile() {
        String currentUserEmail = getCurrentUserEmail();
        User user = getUserByEmail(currentUserEmail);
        return convertToProfileDTO(user);
    }

    public User updateUserProfile(Long userId, UserProfileDTO profileDTO) {
        validateUserAccess(userId);
        User user = getUserById(userId);

        updateUserFromDTO(user, profileDTO);
        validateUserData(user);

        log.info("Updating profile for user: {}", user.getEmail());
        return userRepository.save(user);
    }

    public void deleteUser(Long userId) {
        validateUserAccess(userId);
        User user = getUserById(userId);

        // Clean up profile picture
        if (StringUtils.hasText(user.getProfilePictureUrl())) {
            deleteProfilePicture(user.getProfilePictureUrl());
        }

        log.info("Deleting user: {}", user.getEmail());
        userRepository.deleteById(userId);
    }

    // ========== Profile Picture Management ==========

    public String uploadProfilePicture(Long userId, MultipartFile file) throws IOException {
        validateUserAccess(userId);
        validateImageFile(file);

        User user = getUserById(userId);

        // Delete old profile picture
        if (StringUtils.hasText(user.getProfilePictureUrl())) {
            deleteProfilePicture(user.getProfilePictureUrl());
        }

        String fileName = generateUniqueFileName(file.getOriginalFilename());
        Path uploadPath = Paths.get(uploadDirectory);

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        String fileUrl = "/uploads/" + fileName;
        user.setProfilePictureUrl(fileUrl);
        userRepository.save(user);

        log.info("Profile picture uploaded for user: {}", user.getEmail());
        return fileUrl;
    }

    public void deleteProfilePicture(Long userId) {
        validateUserAccess(userId);
        User user = getUserById(userId);

        if (StringUtils.hasText(user.getProfilePictureUrl())) {
            deleteProfilePicture(user.getProfilePictureUrl());
            user.setProfilePictureUrl(null);
            userRepository.save(user);
            log.info("Profile picture deleted for user: {}", user.getEmail());
        }
    }

    // ========== External Profiles Management ==========

    public ExternalProfile addExternalProfile(Long userId, ExternalProfileDTO profileDTO) {
        validateUserAccess(userId);
        User user = getUserById(userId);

        validateExternalProfile(profileDTO);

        // Check if profile already exists
        boolean profileExists = user.getExternalProfiles().stream()
                .anyMatch(ep -> ep.getProfileType().equals(profileDTO.getProfileType()));

        if (profileExists) {
            throw new ValidationException("External profile of type " + profileDTO.getProfileType() + " already exists");
        }

        ExternalProfile externalProfile = new ExternalProfile();
        externalProfile.setProfileType(profileDTO.getProfileType());
        externalProfile.setProfileId(profileDTO.getProfileId());
        externalProfile.setProfileUrl(profileDTO.getProfileUrl());
        externalProfile.setUser(user);

        log.info("Adding external profile {} for user: {}", profileDTO.getProfileType(), user.getEmail());
        return externalProfileRepository.save(externalProfile);
    }

    public void removeExternalProfile(Long userId, Long externalProfileId) {
        validateUserAccess(userId);
        User user = getUserById(userId);

        ExternalProfile externalProfile = externalProfileRepository.findById(externalProfileId)
                .orElseThrow(() -> new ResourceNotFoundException("External profile not found"));

        if (!externalProfile.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("Cannot delete external profile of another user");
        }

        log.info("Removing external profile {} for user: {}", externalProfile.getProfileType(), user.getEmail());
        externalProfileRepository.delete(externalProfile);
    }

    @Transactional(readOnly = true)
    public List<ExternalProfile> getUserExternalProfiles(Long userId) {
        User user = getUserById(userId);
        return new ArrayList<>(user.getExternalProfiles());
    }

    // ========== Profile Statistics ==========

    @Transactional(readOnly = true)
    public Map<String, Object> getUserProfileStats(Long userId) {
        User user = getUserById(userId);

        Map<String, Object> stats = new HashMap<>();
        stats.put("publicationsCount", user.getPublications() != null ? user.getPublications().size() : 0);
        stats.put("coursesCount", user.getCourses() != null ? user.getCourses().size() : 0);
        stats.put("externalProfilesCount", user.getExternalProfiles() != null ? user.getExternalProfiles().size() : 0);
        stats.put("profileCompleteness", calculateProfileCompleteness(user));
        stats.put("lastUpdated", LocalDateTime.now()); // You can track this in User entity

        return stats;
    }

    // ========== Validation Methods ==========

    private void validateUserData(User user) {
        if (!StringUtils.hasText(user.getEmail())) {
            throw new ValidationException("Email is required");
        }

        if (!isValidEmail(user.getEmail())) {
            throw new ValidationException("Invalid email format");
        }

        if (!StringUtils.hasText(user.getFullName())) {
            throw new ValidationException("Full name is required");
        }

        if (user.getPhoneNumber() != null && !isValidPhoneNumber(user.getPhoneNumber())) {
            throw new ValidationException("Invalid phone number format");
        }

        if (user.getBio() != null && user.getBio().length() > 5000) {
            throw new ValidationException("Bio cannot exceed 5000 characters");
        }
    }

    private void validateImageFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new ValidationException("File is empty");
        }

        if (file.getSize() > maxFileSize) {
            throw new ValidationException("File size exceeds maximum allowed size");
        }

        if (!ALLOWED_IMAGE_TYPES.contains(file.getContentType())) {
            throw new ValidationException("Invalid file type. Only JPEG, PNG, and GIF are allowed");
        }
    }

    private void validateExternalProfile(ExternalProfileDTO profileDTO) {
        if (!StringUtils.hasText(profileDTO.getProfileType())) {
            throw new ValidationException("Profile type is required");
        }

        if (!EXTERNAL_PROFILE_PATTERNS.containsKey(profileDTO.getProfileType())) {
            throw new ValidationException("Unsupported profile type: " + profileDTO.getProfileType());
        }

        if (!StringUtils.hasText(profileDTO.getProfileUrl())) {
            throw new ValidationException("Profile URL is required");
        }

        Pattern pattern = EXTERNAL_PROFILE_PATTERNS.get(profileDTO.getProfileType());
        if (!pattern.matcher(profileDTO.getProfileUrl()).matches()) {
            throw new ValidationException("Invalid URL format for " + profileDTO.getProfileType());
        }
    }

    private void validateUserAccess(Long userId) {
        String currentUserEmail = getCurrentUserEmail();
        User currentUser = getUserByEmail(currentUserEmail);

        if (!currentUser.getId().equals(userId) && !isAdmin(currentUser)) {
            throw new UnauthorizedException("Access denied");
        }
    }

    // ========== Helper Methods ==========

    private String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("User not authenticated");
        }
        return authentication.getName();
    }

    private boolean isAdmin(User user) {
        return user.getRoles().stream()
                .anyMatch(role -> "ADMIN".equals(role.getName()));
    }

    private UserProfileDTO convertToProfileDTO(User user) {
        UserProfileDTO dto = new UserProfileDTO();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setInstitution(user.getInstitution());
        dto.setDepartment(user.getDepartment());
        dto.setPosition(user.getPosition());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setOfficeAddress(user.getOfficeAddress());
        dto.setBio(user.getBio());
        dto.setProfilePictureUrl(user.getProfilePictureUrl());
        dto.setEnabled(user.isEnabled());

        // Convert external profiles
        if (user.getExternalProfiles() != null) {
            List<ExternalProfileDTO> externalProfileDTOs = user.getExternalProfiles().stream()
                    .map(this::convertToExternalProfileDTO)
                    .toList();
            dto.setExternalProfiles(externalProfileDTOs);
        }

        return dto;
    }

    private ExternalProfileDTO convertToExternalProfileDTO(ExternalProfile externalProfile) {
        ExternalProfileDTO dto = new ExternalProfileDTO();
        dto.setId(externalProfile.getId());
        dto.setProfileType(externalProfile.getProfileType());
        dto.setProfileId(externalProfile.getProfileId());
        dto.setProfileUrl(externalProfile.getProfileUrl());
        return dto;
    }

    private void updateUserFromDTO(User user, UserProfileDTO dto) {
        if (StringUtils.hasText(dto.getFullName())) {
            user.setFullName(dto.getFullName());
        }
        if (StringUtils.hasText(dto.getInstitution())) {
            user.setInstitution(dto.getInstitution());
        }
        if (StringUtils.hasText(dto.getDepartment())) {
            user.setDepartment(dto.getDepartment());
        }
        if (StringUtils.hasText(dto.getPosition())) {
            user.setPosition(dto.getPosition());
        }
        if (StringUtils.hasText(dto.getPhoneNumber())) {
            user.setPhoneNumber(dto.getPhoneNumber());
        }
        if (StringUtils.hasText(dto.getOfficeAddress())) {
            user.setOfficeAddress(dto.getOfficeAddress());
        }
        if (StringUtils.hasText(dto.getBio())) {
            user.setBio(dto.getBio());
        }
    }

    private String generateUniqueFileName(String originalFilename) {
        String cleanName = originalFilename.replaceAll("[^a-zA-Z0-9\\.\\-]", "_");
        return UUID.randomUUID() + "_" + cleanName;
    }

    private void deleteProfilePicture(String profilePictureUrl) {
        try {
            String fileName = profilePictureUrl.substring(profilePictureUrl.lastIndexOf('/') + 1);
            Path filePath = Paths.get(uploadDirectory, fileName);
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            log.error("Failed to delete profile picture: {}", profilePictureUrl, e);
        }
    }

    private double calculateProfileCompleteness(User user) {
        int totalFields = 10;
        int filledFields = 0;

        if (StringUtils.hasText(user.getFullName())) filledFields++;
        if (StringUtils.hasText(user.getEmail())) filledFields++;
        if (StringUtils.hasText(user.getInstitution())) filledFields++;
        if (StringUtils.hasText(user.getDepartment())) filledFields++;
        if (StringUtils.hasText(user.getPosition())) filledFields++;
        if (StringUtils.hasText(user.getPhoneNumber())) filledFields++;
        if (StringUtils.hasText(user.getOfficeAddress())) filledFields++;
        if (StringUtils.hasText(user.getBio())) filledFields++;
        if (StringUtils.hasText(user.getProfilePictureUrl())) filledFields++;
        if (user.getExternalProfiles() != null && !user.getExternalProfiles().isEmpty()) filledFields++;

        return (double) filledFields / totalFields * 100;
    }

    private boolean isValidEmail(String email) {
        return Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
                .matcher(email).matches();
    }

    private boolean isValidPhoneNumber(String phoneNumber) {
        return Pattern.compile("^[+]?[0-9\\s\\-\\(\\)]{8,15}$")
                .matcher(phoneNumber).matches();
    }
}