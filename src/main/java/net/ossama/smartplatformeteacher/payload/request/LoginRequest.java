package net.ossama.smartplatformeteacher.payload.request;


import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class LoginRequest {
    // Getters and Setters
    @NotBlank
    private String email;

    @NotBlank
    private String password;

}