package net.ossama.smartplatformeteacher.controller;

import net.ossama.smartplatformeteacher.DTO.ImportRequest;
import net.ossama.smartplatformeteacher.DTO.ImportResponse;
import net.ossama.smartplatformeteacher.Model.Publication;
import net.ossama.smartplatformeteacher.Model.User.User;
import net.ossama.smartplatformeteacher.Model.User.ExternalProfile;
import net.ossama.smartplatformeteacher.service.PublicationService;
import net.ossama.smartplatformeteacher.service.UserService;
import net.ossama.smartplatformeteacher.service.ExternalImportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/publications")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:8080"}, allowCredentials = "true")
public class PublicationController {

    @Autowired
    private PublicationService publicationService;

    @Autowired
    private UserService userService;

    @Autowired
    private ExternalImportService externalImportService;

    // ==================== ENDPOINTS EXISTANTS ====================

    @GetMapping
    public ResponseEntity<List<Publication>> getAllPublications() {
        return ResponseEntity.ok(publicationService.getAllPublications());
    }

    @PostMapping
    public ResponseEntity<Publication> createPublication(@RequestBody Publication publication) {
        System.out.println("Received publication: {}" + publication);
        return ResponseEntity.ok(publicationService.createPublication(publication));
    }

    @PostMapping("/{id}/generate-summary")
    public ResponseEntity<Map<String, String>> generateSummary(@PathVariable Long id) {
        try {
            String summary = publicationService.generateSummaryForPublication(id);
            System.out.println(summary);
            return ResponseEntity.ok(Map.of("summary", summary));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la génération du résumé : " + e.getMessage()));
        }
    }

    @PostMapping("/{id}/save-summary")
    public ResponseEntity<Map<String, String>> saveSummary(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        try {
            String summary = body.get("summary");
            if (summary == null || summary.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Résumé manquant"));
            }

            publicationService.saveSummary(id, summary);
            return ResponseEntity.ok(Map.of("message", "Résumé enregistré avec succès"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la sauvegarde : " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Publication> updatePublication(@PathVariable Long id, @RequestBody Publication publicationDetails) {
        try {
            Publication updated = publicationService.updatePublication(id, publicationDetails);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePublication(@PathVariable Long id) {
        try {
            publicationService.deletePublication(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPublicationById(@PathVariable Long id) {
        try {
            Publication publication = publicationService.getPublicationById(id);
            if (publication == null) {
                return ResponseEntity.status(404).body(Map.of("error", "Publication non trouvée"));
            }
            return ResponseEntity.ok(publication);
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(Map.of("error", "Erreur serveur lors de la récupération de la publication"));
        }
    }

    // ==================== ENDPOINTS UTILISATEUR ====================

    @GetMapping("/users/{userId}/publications/paged")
    public ResponseEntity<Page<Publication>> getUserPublicationsPaginated(
            @PathVariable Long userId, Pageable pageable) {
        try {
            User user = userService.getUserById(userId);
            if (user == null) {
                return ResponseEntity.notFound().build();
            }
            Page<Publication> publicationsPage = publicationService.getUserPublicationsPaginated(user, pageable);
            return ResponseEntity.ok(publicationsPage);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/users/{userId}/publications")
    public ResponseEntity<?> getUserPublications(@PathVariable Long userId) {
        try {
            User user = userService.getUserById(userId);
            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Utilisateur avec ID " + userId + " introuvable."));
            }

            List<Publication> publications = publicationService.getUserPublications(user);
            return ResponseEntity.ok(publications);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la récupération des publications : " + e.getMessage()));
        }
    }

    // ==================== IMPORT SÉCURISÉ AVEC PROFILS EXTERNES ====================

    /**
     * Import automatique depuis l'ORCID configuré dans le profil utilisateur
     * Flux sécurisé : L'utilisateur ne peut importer que ses propres publications ORCID
     */
    @PostMapping("/import-from-orcid-profile")
    public ResponseEntity<?> importFromORCIDProfile(Authentication authentication) {
        try {
            // Récupérer l'utilisateur authentifié
            User currentUser = getCurrentUser(authentication);
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Utilisateur non authentifié"));
            }

            // Récupérer l'ORCID ID depuis les profils externes
            String orcidId = getExternalProfileId(currentUser, "ORCID");
            if (!StringUtils.hasText(orcidId)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of(
                                "error", "ORCID_NOT_CONFIGURED",
                                "message", "Veuillez d'abord configurer votre ORCID ID dans votre profil",
                                "action", "redirect_to_profile"
                        ));
            }

            // Import des publications depuis ORCID
            List<Publication> importedPublications = externalImportService.importPublications("ORCID", orcidId);

            // Associer les publications à l'utilisateur et les sauvegarder
            List<Publication> savedPublications = new ArrayList<>();
            int skippedCount = 0;

            for (Publication publication : importedPublications) {
                // Vérifier les doublons avant sauvegarde
                if (!publicationService.isDuplicate(publication, currentUser)) {
                    publication.setUser(currentUser);
                    Publication saved = publicationService.createPublication(publication);
                    savedPublications.add(saved);
                } else {
                    skippedCount++;
                }
            }

            // Créer la réponse détaillée avec factory method
            ImportResponse response = ImportResponse.success(
                    importedPublications.size(),
                    savedPublications.size(),
                    skippedCount,
                    savedPublications,
                    "ORCID",
                    orcidId
            );

            return ResponseEntity.ok(response);

        } catch (ExternalImportService.PublicationImportException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Erreur d'import ORCID : " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur serveur lors de l'import : " + e.getMessage()));
        }
    }

    /**
     * Import ponctuel depuis HAL, DOI, ArXiv, etc.
     * Permet l'import d'une publication spécifique par son identifiant
     */
    @PostMapping("/import")
    public ResponseEntity<?> importPublication(@RequestBody ImportRequest request) {
        try {
            // Validation des paramètres
            if (!StringUtils.hasText(request.getSource()) || !StringUtils.hasText(request.getIdentifier())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Source et identifiant requis"));
            }

            // Redirection vers l'import sécurisé pour ORCID
            if ("ORCID".equalsIgnoreCase(request.getSource())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of(
                                "error", "ORCID_IMPORT_NOT_ALLOWED",
                                "message", "L'import ORCID doit se faire via votre profil configuré",
                                "action", "use_profile_import",
                                "endpoint", "/api/publications/import-from-orcid-profile"
                        ));
            }

            // Import pour les autres sources (HAL, DOI, ArXiv, etc.)
            List<Publication> publications = externalImportService.importPublications(
                    request.getSource(),
                    request.getIdentifier()
            );

            if (publications.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Aucune publication trouvée pour l'identifiant : " + request.getIdentifier()));
            }

            // Associer à l'utilisateur authentifié si disponible
            User currentUser = getCurrentUser(null);
            List<Publication> savedPublications = new ArrayList<>();

            for (Publication publication : publications) {
                if (currentUser != null) {
                    publication.setUser(currentUser);
                }
                Publication saved = publicationService.createPublication(publication);
                savedPublications.add(saved);
            }

            // Réponse avec détails
            ImportResponse response = ImportResponse.success(
                    publications.size(),
                    savedPublications.size(),
                    0,
                    savedPublications,
                    request.getSource().toUpperCase(),
                    request.getIdentifier()
            );

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Paramètres invalides : " + e.getMessage()));
        } catch (ExternalImportService.PublicationNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Publication non trouvée : " + e.getMessage()));
        } catch (ExternalImportService.PublicationImportException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Erreur d'import : " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur serveur lors de l'import : " + e.getMessage()));
        }
    }

    /**
     * Vérifier le statut des profils externes de l'utilisateur
     * Endpoint utile pour le frontend pour adapter l'interface
     */
    @GetMapping("/import-status")
    public ResponseEntity<?> getImportStatus(Authentication authentication) {
        try {
            User currentUser = getCurrentUser(authentication);
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Utilisateur non authentifié"));
            }

            Map<String, Object> status = new HashMap<>();

            // Vérification ORCID
            String orcidId = getExternalProfileId(currentUser, "ORCID");
            status.put("orcid", Map.of(
                    "configured", StringUtils.hasText(orcidId),
                    "id", orcidId != null ? orcidId : "",
                    "canImport", StringUtils.hasText(orcidId)
            ));

            // Vérification HAL (optionnel)
            String halId = getExternalProfileId(currentUser, "HAL");
            status.put("hal", Map.of(
                    "configured", StringUtils.hasText(halId),
                    "id", halId != null ? halId : ""
            ));

            // Message global
            if (StringUtils.hasText(orcidId)) {
                status.put("message", "Profils configurés. Vous pouvez importer vos publications.");
                status.put("action", "import_ready");
            } else {
                status.put("message", "Configurez vos profils externes pour faciliter l'import de publications.");
                status.put("action", "configure_profiles");
            }

            // Sources d'import disponibles
            status.put("availableSources", List.of("HAL", "DOI", "ARXIV", "PUBMED"));
            status.put("secureImportSources", List.of("ORCID"));

            return ResponseEntity.ok(status);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la vérification du statut"));
        }
    }

    // ==================== VALIDATION ADMIN ====================

    @PutMapping("/{id}/validate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Publication> validatePublication(
            @PathVariable Long id,
            @RequestParam boolean validated) {
        try {
            publicationService.validatePublication(id, validated);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ==================== MÉTHODES UTILITAIRES ====================

    /**
     * Récupérer l'utilisateur actuellement authentifié
     */
    private User getCurrentUser(Authentication authentication) {
        if (authentication == null) {
            authentication = SecurityContextHolder.getContext().getAuthentication();
        }

        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        // Adapter selon votre système d'authentification
        String username = authentication.getName();
        return userService.findByEmail(username);
    }

    /**
     * Récupérer l'ID d'un profil externe spécifique (ORCID, HAL, etc.)
     * CORRECTION du problème getOrcidId()
     */
    private String getExternalProfileId(User user, String profileType) {
        if (user == null || user.getExternalProfiles() == null || user.getExternalProfiles().isEmpty()) {
            return null;
        }

        return user.getExternalProfiles()
                .stream()
                .filter(profile -> profileType.equalsIgnoreCase(profile.getProfileType()))
                .map(ExternalProfile::getProfileId) // Adaptez selon votre structure (getExternalId(), getIdentifier(), etc.)
                .filter(StringUtils::hasText)
                .findFirst()
                .orElse(null);
    }

    /**
     * Vérifier si un utilisateur a configuré un profil externe spécifique
     */
    private boolean hasExternalProfile(User user, String profileType) {
        return StringUtils.hasText(getExternalProfileId(user, profileType));
    }

    /**
     * Obtenir tous les profils externes configurés d'un utilisateur
     */
    private Map<String, String> getAllConfiguredProfiles(User user) {
        Map<String, String> profiles = new HashMap<>();

        if (user != null && user.getExternalProfiles() != null) {
            for (ExternalProfile profile : user.getExternalProfiles()) {
                if (StringUtils.hasText(profile.getProfileId())) {
                    profiles.put(profile.getProfileType().toLowerCase(), profile.getProfileId());
                }
            }
        }

        return profiles;
    }
}