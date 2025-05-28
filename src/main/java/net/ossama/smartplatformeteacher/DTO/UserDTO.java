package net.ossama.smartplatformeteacher.DTO;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import net.ossama.smartplatformeteacher.Model.User.ExternalProfile;
import net.ossama.smartplatformeteacher.Model.User.User;
import org.springframework.security.core.GrantedAuthority;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.stream.Collectors;
@Getter
@Setter
@Data


public class UserDTO {
    private Long id;
    private String fullName;
    private String email;
    private String[] roles;
    private String phoneNumber;
    private String bio;
    private String officeAddress;
    private String department;
    private String imageUrl;
    private Map<String, String> externalProfiles; // <type, url>

    public UserDTO(User user) {
        this.id = user.getId();
        this.fullName = user.getFullName();
        this.email = user.getEmail();

        this.roles = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toArray(String[]::new);

        this.phoneNumber = user.getPhoneNumber();
        this.bio = user.getBio();
        this.officeAddress = user.getOfficeAddress();
        this.department = user.getDepartment();
        this.imageUrl = user.getProfilePictureUrl();

        // Transformation des profils externes
        this.externalProfiles = user.getExternalProfiles().stream()
                .collect(Collectors.toMap(
                        ExternalProfile::getProfileType,
                        ExternalProfile::getProfileUrl
                ));
    }
}

