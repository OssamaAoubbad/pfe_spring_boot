package net.ossama.smartplatformeteacher.DTO;

import lombok.*;
import net.ossama.smartplatformeteacher.Model.User.User;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthDTO {
    private String token;
    private String type = "Bearer";
    private UserDTO user;

    public AuthDTO(String token, User user) {
        this.token = token;
        this.user = new UserDTO(user);
    }
}

