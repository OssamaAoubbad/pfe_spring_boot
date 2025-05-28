package net.ossama.smartplatformeteacher.DTO.AUTH;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogoutRequest {
    private String refreshToken; // Optionnel pour logout spécifique
    private boolean logoutAllDevices = false;
}
