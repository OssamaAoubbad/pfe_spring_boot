package net.ossama.smartplatformeteacher.service;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class HalApiService {
   /* @Value("${app.api.hal.base-url}")
    private String halBaseUrl;

    private final RestTemplate restTemplate;

    public HalApiService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String fetchPublications(String query) {
        String url = halBaseUrl + "?q=" + query;
        return restTemplate.getForObject(url, String.class);
    }*/


    /*
    //me
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@RequestHeader("Authorization") String token) {
        try {
            // Extraire le token de l'en-tête Authorization (Bearer token)
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }

            // Vérifier si le token est valide
            if (!jwtUtils.validateJwtToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token JWT invalide");
            }

            // Récupérer le nom d'utilisateur à partir du token
            String username = jwtUtils.getUsernameFromJwtToken(token);

            // Charger l'utilisateur complet depuis la base de données
            User currentUser = userService.findByEmail(username);

            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Utilisateur non trouvé");
            }

            // Optionnel : Vous pouvez masquer certains champs sensibles si nécessaire
            currentUser.setPassword(null); // Ne pas renvoyer le mot de passe
            System.out.println(  currentUser.getUsername());

            return ResponseEntity.ok(currentUser);
        } catch (Exception e) {
          //  logger.error("Erreur lors de la récupération de l'utilisateur: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur lors de la récupération des informations de l'utilisateur");
        }
    }
     */

}