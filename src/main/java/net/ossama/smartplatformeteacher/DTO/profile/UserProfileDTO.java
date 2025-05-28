package net.ossama.smartplatformeteacher.DTO.profile;


import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDTO {

    private Long id;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    private String fullName;

    @Size(max = 200, message = "Institution name cannot exceed 200 characters")
    private String institution;

    @Size(max = 100, message = "Department name cannot exceed 100 characters")
    private String department;

    @Size(max = 100, message = "Position cannot exceed 100 characters")
    private String position;

    @Pattern(regexp = "^[+]?[0-9\\s\\-\\(\\)]{8,15}$", message = "Invalid phone number format")
    private String phoneNumber;

    @Size(max = 300, message = "Office address cannot exceed 300 characters")
    private String officeAddress;

    @Size(max = 5000, message = "Bio cannot exceed 5000 characters")
    private String bio;

    private String profilePictureUrl;

    private boolean enabled;

    private List<ExternalProfileDTO> externalProfiles;
}