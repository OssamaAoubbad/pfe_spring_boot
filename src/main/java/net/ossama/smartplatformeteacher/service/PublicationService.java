package net.ossama.smartplatformeteacher.service;

import net.ossama.smartplatformeteacher.Model.Publication;
import net.ossama.smartplatformeteacher.Model.User.User;
import net.ossama.smartplatformeteacher.repository.PublicationRepository;
import net.ossama.smartplatformeteacher.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PublicationService {

    @Autowired
    private PublicationRepository publicationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LlmService llmService;

    @Autowired
    private ExternalImportService externalImportService;

    // ==================== MÉTHODES CRUD DE BASE ====================

    public List<Publication> getAllPublications() {
        return publicationRepository.findAll();
    }

    public List<Publication> getUserPublications(User user) {
        return publicationRepository.findByUser(user);
    }

    public List<Publication> getUserPublicationsSite(Long userId) {
        return publicationRepository.findByUserId(userId);
    }

    public Page<Publication> getUserPublicationsPaginated(User user, Pageable pageable) {
        return publicationRepository.findByUser(user, pageable);
    }

    public Publication getPublicationById(Long id) {
        return publicationRepository.findById(id).orElse(null);
    }

    /**
     * Créer une nouvelle publication
     * Gère l'association automatique avec l'utilisateur authentifié
     */
    public Publication createPublication(Publication publication) {
        // Si l'utilisateur n'est pas déjà défini, récupérer l'utilisateur authentifié
        if (publication.getUser() == null) {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                String username = authentication.getName();
                User user = userRepository.findByEmail(username)
                        .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé : " + username));
                publication.setUser(user);
            }
        }

        // Définir les dates
        if (publication.getImportDate() == null) {
            publication.setImportDate(LocalDate.now());
        }
        publication.setLastModifiedDate(LocalDate.now());

        return publicationRepository.save(publication);
    }

    public Publication updatePublication(Long id, Publication publicationDetails) {
        Publication publication = publicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Publication non trouvée avec l'ID : " + id));

        publication.setTitle(publicationDetails.getTitle());
        publication.setAbstract_(publicationDetails.getAbstract_());
        publication.setAuthors(publicationDetails.getAuthors());
        publication.setJournal(publicationDetails.getJournal());
        publication.setConference(publicationDetails.getConference());
        publication.setDoi(publicationDetails.getDoi());
        publication.setPublicationDate(publicationDetails.getPublicationDate());
        publication.setKeywords(publicationDetails.getKeywords());
        publication.setLastModifiedDate(LocalDate.now());

        return publicationRepository.save(publication);
    }

    public void deletePublication(Long id) {
        if (!publicationRepository.existsById(id)) {
            throw new RuntimeException("Publication non trouvée avec l'ID : " + id);
        }
        publicationRepository.deleteById(id);
    }

    // ==================== GESTION IA ====================

    public String generateSummaryForPublication(Long id) {
        Publication publication = publicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Publication non trouvée"));

        String abstractText = publication.getAbstract_();

        if (!StringUtils.hasText(abstractText)) {
            throw new RuntimeException("Aucun résumé à traiter pour cette publication.");
        }

        String generatedSummary = llmService.summarize(abstractText);

        publication.setAiGeneratedSummary(generatedSummary);
        publication.setLastModifiedDate(LocalDate.now());

        publicationRepository.save(publication);

        return generatedSummary;
    }

    public void saveSummary(Long id, String summary) {
        Publication publication = publicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Publication non trouvée"));

        publication.setAiGeneratedSummary(summary);
        publication.setLastModifiedDate(LocalDate.now());
        publicationRepository.save(publication);
    }

    // ==================== GESTION DES DOUBLONS ====================

    /**
     * Vérifier si une publication est un doublon pour un utilisateur
     * Vérifie par DOI (priorité) puis par titre + auteurs
     */
    public boolean isDuplicate(Publication newPublication, User user) {
        // Vérification prioritaire par DOI (plus fiable)
        if (StringUtils.hasText(newPublication.getDoi())) {
            boolean existsByDoi = publicationRepository.existsByDoiAndUser(newPublication.getDoi(), user);
            if (existsByDoi) {
                return true;
            }
        }

        // Vérification par ID externe (ORCID put-code, HAL ID, etc.)
        if (StringUtils.hasText(newPublication.getExternalId()) &&
                StringUtils.hasText(newPublication.getExternalSource())) {
            boolean existsByExternalId = publicationRepository.existsByExternalIdAndExternalSourceAndUser(
                    newPublication.getExternalId(),
                    newPublication.getExternalSource(),
                    user
            );
            if (existsByExternalId) {
                return true;
            }
        }

        // Vérification par titre ET auteurs (fallback)
        List<Publication> userPublications = getUserPublications(user);
        return userPublications.stream()
                .anyMatch(existing ->
                        isSameTitle(existing.getTitle(), newPublication.getTitle()) &&
                                hasSameAuthors(existing.getAuthors(), newPublication.getAuthors())
                );
    }

    private boolean isSameTitle(String title1, String title2) {
        if (!StringUtils.hasText(title1) || !StringUtils.hasText(title2)) {
            return false;
        }
        return title1.trim().equalsIgnoreCase(title2.trim());
    }

    private boolean hasSameAuthors(List<String> authors1, List<String> authors2) {
        if (authors1 == null || authors2 == null) {
            return false;
        }
        if (authors1.isEmpty() && authors2.isEmpty()) {
            return true;
        }
        if (authors1.size() != authors2.size()) {
            return false;
        }

        // Normaliser les noms d'auteurs pour comparaison
        List<String> normalizedAuthors1 = authors1.stream()
                .map(String::trim)
                .map(String::toLowerCase)
                .sorted()
                .toList();

        List<String> normalizedAuthors2 = authors2.stream()
                .map(String::trim)
                .map(String::toLowerCase)
                .sorted()
                .toList();

        return normalizedAuthors1.equals(normalizedAuthors2);
    }

    // ==================== IMPORT EXTERNE ====================

    /**
     * MÉTHODE CORRIGÉE : Import depuis source externe
     * Compatible avec le nouveau ExternalImportService qui retourne List<Publication>
     */
    public List<Publication> importPublicationsFromExternalSource(String source, String identifier) {
        // Appel au service d'import externe (retourne List<Publication>)
        List<Publication> publications = externalImportService.importPublications(source, identifier);

        // Récupérer l'utilisateur authentifié
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        String username = authentication.getName();
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé : " + username));

        // Traiter chaque publication
        List<Publication> savedPublications = publications.stream()
                .filter(publication -> !isDuplicate(publication, user)) // Filtrer les doublons
                .peek(publication -> publication.setUser(user)) // Associer à l'utilisateur
                .map(this::createPublication) // Sauvegarder
                .toList();

        return savedPublications;
    }

    /**
     * MÉTHODE DE COMPATIBILITÉ : Import d'une seule publication
     * Pour maintenir la compatibilité avec l'ancien code
     */
    public Publication importPublicationFromExternalSource(String source, String identifier) {
        List<Publication> publications = importPublicationsFromExternalSource(source, identifier);

        if (publications.isEmpty()) {
            throw new RuntimeException("Aucune publication trouvée pour l'identifiant : " + identifier);
        }

        // Retourner la première publication pour compatibilité
        return publications.get(0);
    }

    // ==================== VALIDATION ADMIN ====================

    public void validatePublication(Long id, boolean validated) {
        Publication publication = publicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Publication non trouvée"));

        publication.setValidated(validated);
        publication.setLastModifiedDate(LocalDate.now());
        publicationRepository.save(publication);
    }

    // ==================== STATISTIQUES ====================

    /**
     * Obtenir des statistiques sur les publications d'un utilisateur
     */
    public Map<String, Object> getUserPublicationStats(User user) {
        List<Publication> userPublications = getUserPublications(user);

        Map<String, Object> stats = new HashMap<>();
        stats.put("total", userPublications.size());
        stats.put("validated", userPublications.stream().mapToInt(p -> p.isValidated() ? 1 : 0).sum());
        stats.put("withAI", userPublications.stream().mapToInt(p -> StringUtils.hasText(p.getAiGeneratedSummary()) ? 1 : 0).sum());
        stats.put("recent", userPublications.stream().mapToInt(p -> p.isRecentPublication() ? 1 : 0).sum());

        // Statistiques par source
        Map<String, Long> bySource = userPublications.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getExternalSource() != null ? p.getExternalSource() : "MANUAL",
                        Collectors.counting()
                ));
        stats.put("bySource", bySource);

        return stats;
    }
}