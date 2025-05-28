package net.ossama.smartplatformeteacher.DTO.profile;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExternalProfileDTO {

    private Long id;

    @NotBlank(message = "Profile type is required")
    @Pattern(regexp = "^(ORCID|ResearchGate|Google Scholar|HAL|LinkedIn|Academia)$",
            message = "Invalid profile type")
    private String profileType;

    @Size(max = 200, message = "Profile ID cannot exceed 200 characters")
    private String profileId;

    @NotBlank(message = "Profile URL is required")
    @Pattern(regexp = "^https://.*", message = "Profile URL must be HTTPS")
    @Size(max = 500, message = "Profile URL cannot exceed 500 characters")
    private String profileUrl;
}
