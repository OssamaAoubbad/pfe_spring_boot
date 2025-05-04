package net.ossama.smartplatformeteacher.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import net.ossama.smartplatformeteacher.Model.Publication;
import net.ossama.smartplatformeteacher.Model.User;
import net.ossama.smartplatformeteacher.service.PublicationService;
import net.ossama.smartplatformeteacher.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/publications")
public class PublicationController {
    @Autowired
    private PublicationService publicationService;
    @Autowired
    private UserService userService;
    @GetMapping
    public ResponseEntity<List<Publication>> getAllPublications() {
        return ResponseEntity.ok(publicationService.getAllPublications());
    }


    @PostMapping
    public ResponseEntity<Publication> createPublication(@RequestBody Publication publication) {
        System.out.println("Received publication: {}"+ publication);
        return ResponseEntity.ok(publicationService.createPublication(publication));
    }
    @CrossOrigin(
            origins = {"http://localhost:5173", "http://localhost:8080"},
            methods = {RequestMethod.GET, RequestMethod.POST},
            allowedHeaders = "*",
            allowCredentials = "true"
    )
    @PostMapping("/{id}/generate-summary")
    public ResponseEntity<Map<String, String>> generateSummary(@PathVariable Long id) {
        String summary = publicationService.generateSummaryForPublication(id);
        return ResponseEntity.ok(Map.of("summary", summary));
    }
    @CrossOrigin(origins = "http://localhost:5173") // Allow requests from your frontend

    @PostMapping("/{id}/save-summary")
    public ResponseEntity<Map<String, String>> saveSummary(
            @PathVariable Long id,
            @RequestBody Map<String, String> body
    ) {
        String summary = body.get("summary");

        if (summary == null || summary.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Résumé manquant"));
        }

        publicationService.saveSummary(id, summary); // <-- à implémenter
        return ResponseEntity.ok(Map.of("message", "Résumé enregistré avec succès"));
    }

/*
    @PutMapping("/{id}")
    public ResponseEntity<Publication> updatePublication(@PathVariable Long id, @RequestBody Publication publicationDetails) {
        return ResponseEntity.ok(publicationService.updatePublication(id, publicationDetails));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePublication(@PathVariable Long id) {
        publicationService.deletePublication(id);
        return ResponseEntity.noContent().build();
    }*/
// Récupérer les publications de l'utilisateur sans pagination


    // Récupérer les publications de l'utilisateur avec pagination
    @GetMapping("/users/{userId}/publications/paged")
    public ResponseEntity<Page<Publication>> getUserPublicationsPaginated(
            @PathVariable Long userId, Pageable pageable) {
        User user = userService.getUserById(userId);  // Récupérer l'utilisateur par son ID
        Page<Publication> publicationsPage = publicationService.getUserPublicationsPaginated(user, pageable);
        return ResponseEntity.ok(publicationsPage);
    }

    @CrossOrigin(origins = "http://localhost:5173") // Allow requests from your frontend
    @GetMapping("/users/{userId}/publications")
    public ResponseEntity<List<Publication>> getUserPublications(@PathVariable Long userId) {
        User user = userService.getUserById(userId);  // Récupérer l'utilisateur par son ID
        List<Publication> publications = publicationService.getUserPublications(user);
        return ResponseEntity.ok(publications);
    }
}