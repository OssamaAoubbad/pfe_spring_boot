package net.ossama.smartplatformeteacher.payload.response;

import lombok.*;
import net.ossama.smartplatformeteacher.Model.User.User;
@Getter
@Setter
@NoArgsConstructor
@Data
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private String type = "Bearer";
    private User user;

    public LoginResponse(String token, User user) {
        this.token = token;
        this.user = user;
    }

}
