package net.ossama.smartplatformeteacher.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import net.ossama.smartplatformeteacher.DTO.UserDTO;
import net.ossama.smartplatformeteacher.Model.token.RefreshToken;
import net.ossama.smartplatformeteacher.Model.User.User;
import net.ossama.smartplatformeteacher.payload.request.LoginRequest;
import net.ossama.smartplatformeteacher.payload.request.SignupRequest;
import net.ossama.smartplatformeteacher.payload.response.MessageResponse;
import net.ossama.smartplatformeteacher.security.jwt.JwtUtils;
import net.ossama.smartplatformeteacher.service.ConfirmationTokenService;
import net.ossama.smartplatformeteacher.service.RefreshTokenService;
import net.ossama.smartplatformeteacher.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:8080"}, allowCredentials = "true")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserService userService;

    @Autowired
    private RefreshTokenService refreshTokenService;


    @Value("${app.jwtExpirationMs:900000}")
    private int jwtExpirationMs;

    /**
     * CORRECTION : Login avec UserDTO et refresh token
     */
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest,
                                              HttpServletRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            System.out.println("Is user authenticated? " + authentication.isAuthenticated());

            // Générer access token (méthode existante)
            String jwt = jwtUtils.generateJwtToken(authentication);

            // Récupérer l'utilisateur depuis l'email
            User user = userService.findByEmail(loginRequest.getEmail());
            System.out.println("info de login");

            // Créer refresh token
            String userAgent = request.getHeader("User-Agent");
            String ipAddress = getClientIP(request);
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user, userAgent, ipAddress);

            // CORRECTION : Utiliser votre UserDTO existant
            UserDTO userDTO = new UserDTO(user);

            // Dans votre AuthController - Vérifiez que la réponse login contient :
            return ResponseEntity.ok(Map.of(
                    "accessToken", jwt,           // ✅ Correct
                    "refreshToken", refreshToken.getToken(), // ✅ Correct
                    "tokenType", "Bearer",
                    "expiresIn", jwtExpirationMs / 1000,
                    "user", new UserDTO(user)     // ✅ Correct
            ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Identifiants invalides"));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> request) {
        String requestRefreshToken = request.get("refreshToken");

        if (requestRefreshToken == null || requestRefreshToken.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Le refresh token est requis."));
        }

        try {
            return refreshTokenService.findByToken(requestRefreshToken)
                    .map(refreshTokenService::verifyExpiration) // valide & met à jour lastUsedAt
                    .map(RefreshToken::getUser)
                    .map(user -> {
                        String newAccessToken = jwtUtils.generateAccessToken(user);

                        return ResponseEntity.ok(Map.of(
                                "accessToken", newAccessToken,
                                "refreshToken", requestRefreshToken, // même token
                                "tokenType", "Bearer",
                                "expiresIn", jwtExpirationMs / 1000
                        ));
                    })
                    .orElseThrow(() -> new RuntimeException("Refresh token introuvable ou invalide."));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Refresh token expiré ou révoqué. Veuillez vous reconnecter."));
        }
    }

    /**
     * NOUVEAU : Logout sécurisé
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody(required = false) Map<String, Object> logoutRequest) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                String email = authentication.getName();
                User user = userService.findByEmail(email);

                boolean logoutAllDevices = logoutRequest != null &&
                        Boolean.TRUE.equals(logoutRequest.get("logoutAllDevices"));

                if (logoutAllDevices) {
                    refreshTokenService.revokeAllUserTokens(user);
                } else if (logoutRequest != null && logoutRequest.containsKey("refreshToken")) {
                    String refreshTokenStr = (String) logoutRequest.get("refreshToken");
                    refreshTokenService.revokeToken(refreshTokenStr);
                } else {
                    refreshTokenService.revokeAllUserTokens(user);
                }
            }

            SecurityContextHolder.clearContext();
            return ResponseEntity.ok(Map.of("message", "Déconnexion réussie"));

        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("message", "Déconnexion effectuée"));
        }
    }

    /**
     * Signup (inchangé)
     */
    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        User user = new User();
        user.setEmail(signUpRequest.getEmail());
        user.setPassword(signUpRequest.getPassword());
        user.setFullName(signUpRequest.getFullName());
        user.setEnabled(false); // sécurité : au cas où

        userService.registerUser(user); // ✅ appel au bon service avec génération du token + mail

        return ResponseEntity.ok(new MessageResponse("Utilisateur enregistré avec succès ! Veuillez vérifier votre email pour confirmer votre compte."));
    }
    @GetMapping("/confirm")
    public ResponseEntity<?> confirmUserAccount(@RequestParam("token") String token) {
        boolean isVerified = userService.verifyUserToken(token);

        if (isVerified) {
            return ResponseEntity.ok("Votre compte a bien été activé. Vous pouvez maintenant vous connecter.");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Token invalide ou expiré.");
        }
    }


    /**
     * NOUVEAU : Obtenir l'utilisateur connecté
     */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String email = authentication.getName();
            User user = userService.findByEmail(email);

            return ResponseEntity.ok(new UserDTO(user));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Utilisateur non authentifié"));
        }
    }

    // ==================== MÉTHODES UTILITAIRES ====================

    private String getClientIP(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0].trim();
    }
}