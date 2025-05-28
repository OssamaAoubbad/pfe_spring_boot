package net.ossama.smartplatformeteacher.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import net.ossama.smartplatformeteacher.Model.ImportSource;
import net.ossama.smartplatformeteacher.Model.Publication;
import net.ossama.smartplatformeteacher.service.ai.AIContentGenerationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ExternalImportService {

    private static final List<String> SUPPORTED_SOURCES = Arrays.asList("HAL", "ORCID");
    private static final String ORCID_API_VERSION = "v3.0";
    private static final int MAX_PUBLICATIONS_TO_IMPORT = 10; // Limite pour éviter trop d'appels API

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private AIContentGenerationService aiContentGenerationService;

    @Value("${orcid.api.base-url}")
    private String orcidApiBaseUrl;

    /**
     * Point d'entrée principal pour l'import de publications
     * @param source Source d'import (HAL, ORCID)
     * @param identifier Identifiant externe (ORCID ID, HAL ID)
     * @return Liste des publications importées
     */
    public List<Publication> importPublications(String source, String identifier) {
        validateImportParameters(source, identifier);

        try {
            switch (source.toUpperCase()) {
                case "ORCID":
                    return importFromORCID(identifier);
                case "HAL":
                    // Garder votre implémentation HAL existante
                    return Arrays.asList(importSingleFromHAL(identifier));
                default:
                    throw new IllegalArgumentException("Source non supportée : " + source);
            }
        } catch (Exception e) {
            log.error("Erreur lors de l'import de publications depuis {}", source, e);
            throw new PublicationImportException("Impossible d'importer les publications", e);
        }
    }

    /**
     * Validation des paramètres d'import
     */
    private void validateImportParameters(String source, String identifier) {
        if (!StringUtils.hasText(source)) {
            throw new IllegalArgumentException("La source d'import est requise");
        }
        if (!StringUtils.hasText(identifier)) {
            throw new IllegalArgumentException("L'identifiant est requis");
        }
        if (!SUPPORTED_SOURCES.contains(source.toUpperCase())) {
            throw new IllegalArgumentException("Source non supportée : " + source +
                    ". Sources supportées : " + String.join(", ", SUPPORTED_SOURCES));
        }
    }

    /**
     * Import complet depuis ORCID en 2 étapes :
     * 1. Récupérer la liste des publications
     * 2. Récupérer les détails de chaque publication
     */
    private List<Publication> importFromORCID(String orcidId) {
        log.info("Début de l'import ORCID pour l'ID : {}", orcidId);

        try {
            // Étape 1 : Récupérer la liste des publications
            List<String> workPutCodes = getORCIDWorksList(orcidId);

            if (workPutCodes.isEmpty()) {
                log.warn("Aucune publication trouvée pour l'ORCID ID : {}", orcidId);
                return new ArrayList<>();
            }

            log.info("Trouvé {} publications pour l'ORCID ID : {}", workPutCodes.size(), orcidId);

            // Étape 2 : Récupérer les détails de chaque publication (avec limite)
            List<Publication> publications = new ArrayList<>();
            int importCount = Math.min(workPutCodes.size(), MAX_PUBLICATIONS_TO_IMPORT);

            for (int i = 0; i < importCount; i++) {
                String putCode = workPutCodes.get(i);
                try {
                    Publication publication = getORCIDWorkDetails(orcidId, putCode);
                    if (publication != null) {
                        // Enrichissement avec IA
                        enhancePublicationWithAI(publication);
                        publications.add(publication);
                        log.debug("Publication importée avec succès : {}", publication.getTitle());
                    }
                } catch (Exception e) {
                    log.warn("Erreur lors de l'import de la publication ORCID put-code {}: {}",
                            putCode, e.getMessage());
                    // Continue avec les autres publications
                }
            }

            log.info("Import ORCID terminé : {} publications importées sur {} trouvées",
                    publications.size(), workPutCodes.size());

            return publications;

        } catch (RestClientException e) {
            log.error("Erreur lors de la récupération des publications ORCID", e);
            throw new PublicationImportException("Erreur d'import depuis ORCID", e);
        }
    }

    /**
     * Étape 1 : Récupérer la liste des put-codes des publications ORCID
     */
    private List<String> getORCIDWorksList(String orcidId) {
        String apiUrl = String.format("%s/%s/%s/works", orcidApiBaseUrl, ORCID_API_VERSION, orcidId);

        HttpHeaders headers = createORCIDHeaders();
        HttpEntity<String> requestEntity = new HttpEntity<>(headers);

        ResponseEntity<ORCIDWorksListResponse> response = restTemplate.exchange(
                apiUrl,
                HttpMethod.GET,
                requestEntity,
                ORCIDWorksListResponse.class
        );

        ORCIDWorksListResponse worksResponse = response.getBody();
        if (worksResponse == null || worksResponse.getGroup() == null || worksResponse.getGroup().isEmpty()) {
            return new ArrayList<>();
        }

        // Extraire tous les put-codes
        return worksResponse.getGroup().stream()
                .flatMap(group -> group.getWorkSummary().stream())
                .map(WorkSummary::getPutCode)
                .filter(putCode -> putCode != null && !putCode.isEmpty())
                .collect(Collectors.toList());
    }

    /**
     * Étape 2 : Récupérer les détails complets d'une publication ORCID
     */
    private Publication getORCIDWorkDetails(String orcidId, String putCode) {
        String apiUrl = String.format("%s/%s/%s/work/%s",
                orcidApiBaseUrl, ORCID_API_VERSION, orcidId, putCode);

        HttpHeaders headers = createORCIDHeaders();
        HttpEntity<String> requestEntity = new HttpEntity<>(headers);

        try {
            ResponseEntity<ORCIDWorkDetails> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.GET,
                    requestEntity,
                    ORCIDWorkDetails.class
            );

            ORCIDWorkDetails workDetails = response.getBody();
            if (workDetails == null) {
                log.warn("Détails de publication vides pour put-code : {}", putCode);
                return null;
            }

            return convertORCIDWorkToPublication(workDetails, orcidId, putCode);

        } catch (RestClientException e) {
            log.error("Erreur lors de la récupération des détails ORCID pour put-code {}: {}",
                    putCode, e.getMessage());
            return null;
        }
    }

    /**
     * Conversion des données ORCID vers notre modèle Publication
     */
    private Publication convertORCIDWorkToPublication(ORCIDWorkDetails workDetails, String orcidId, String putCode) {
        Publication publication = new Publication();

        // Titre
        if (workDetails.getTitle() != null && workDetails.getTitle().getTitle() != null) {
            publication.setTitle(workDetails.getTitle().getTitle().getValue());
        }

        // Date de publication
        if (workDetails.getPublicationDate() != null) {
            LocalDate publicationDate = parseORCIDDate(workDetails.getPublicationDate());
            publication.setPublicationDate(publicationDate);
        }

        // Journal
        if (workDetails.getJournalTitle() != null && workDetails.getJournalTitle().getValue() != null) {
            publication.setJournal(workDetails.getJournalTitle().getValue());
        }

        // Type de publication (journal/conférence)
        if (workDetails.getType() != null && "conference-paper".equals(workDetails.getType())) {
            // Si c'est un paper de conférence, déplacer le journal vers conférence
            publication.setConference(publication.getJournal());
            publication.setJournal(null);
        }

        // DOI et identifiants externes
        if (workDetails.getExternalIds() != null && workDetails.getExternalIds().getExternalId() != null) {
            for (ExternalId extId : workDetails.getExternalIds().getExternalId()) {
                if ("doi".equalsIgnoreCase(extId.getExternalIdType())) {
                    publication.setDoi(extId.getExternalIdValue());
                    break;
                }
            }
        }

        // Informations de source
        publication.setExternalSource(ImportSource.ORCID);
        publication.setExternalId(putCode);
        publication.setImportDate(LocalDate.now());

        // Note : ORCID ne fournit généralement pas les auteurs complets ni le résumé
        // dans l'API publique, seulement dans l'API authentifiée
        log.debug("Publication ORCID convertie : {}", publication.getTitle());

        return publication;
    }

    /**
     * Parser la date ORCID vers LocalDate
     */
    private LocalDate parseORCIDDate(PublicationDate orcidDate) {
        try {
            int year = orcidDate.getYear() != null ?
                    Integer.parseInt(orcidDate.getYear().getValue()) : LocalDate.now().getYear();

            int month = orcidDate.getMonth() != null ?
                    Integer.parseInt(orcidDate.getMonth().getValue()) : 1;

            int day = orcidDate.getDay() != null ?
                    Integer.parseInt(orcidDate.getDay().getValue()) : 1;

            return LocalDate.of(year, month, day);
        } catch (Exception e) {
            log.warn("Erreur lors du parsing de la date ORCID : {}, utilisation de la date actuelle", e.getMessage());
            return LocalDate.now();
        }
    }

    /**
     * Création des en-têtes HTTP pour ORCID
     */
    private HttpHeaders createORCIDHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Accept", "application/json");
        headers.set("User-Agent", "SmartPlatformTeacher/1.0");
        return headers;
    }

    /**
     * Enrichissement de la publication avec l'IA
     */
    private void enhancePublicationWithAI(Publication publication) {
        try {
            // Génération du résumé IA si pas de résumé existant
            if (!StringUtils.hasText(publication.getAbstract_())) {
                String aiSummary = aiContentGenerationService.generatePublicationSummary(publication);
                if (StringUtils.hasText(aiSummary)) {
                    // Limitation de la taille du résumé
                    if (aiSummary.length() > 1000) {
                        aiSummary = aiSummary.substring(0, 1000) + "...";
                    }
                    publication.setAiGeneratedSummary(aiSummary);
                }
            }

            // Extraction des mots-clés
            List<String> keywords = aiContentGenerationService.extractKeywords(publication);
            if (keywords != null && !keywords.isEmpty()) {
                publication.setKeywords(truncateKeywords(keywords));

            }

        } catch (Exception e) {
            log.warn("Impossible de générer le contenu IA pour la publication '{}': {}",
                    publication.getTitle(), e.getMessage());
        }
    }
    public static List<String> truncateKeywords(List<String> keywords) {
        return keywords.stream()
                .map(k -> k.length() > 255 ? k.substring(0, 255) : k)
                .distinct()
                .toList();
    }
    /**
     * Méthode pour importer une seule publication HAL (conserve votre logique existante)
     */
    private Publication importSingleFromHAL(String halId) {
        // Garder votre implémentation HAL existante ici
        // Cette méthode n'est pas modifiée
        return new Publication(); // Placeholder
    }

    // ==================== CLASSES DE RÉPONSE ORCID ====================

    /**
     * Réponse ORCID pour la liste des publications
     */
    @Data
    private static class ORCIDWorksListResponse {
        private List<Group> group;
    }

    @Data
    private static class Group {
        @JsonProperty("work-summary")
        private List<WorkSummary> workSummary;
    }

    @Data
    private static class WorkSummary {
        @JsonProperty("put-code")
        private String putCode;

        private Title title;

        @JsonProperty("publication-date")
        private PublicationDate publicationDate;
    }

    /**
     * Réponse ORCID pour les détails d'une publication
     */
    @Data
    private static class ORCIDWorkDetails {
        @JsonProperty("put-code")
        private String putCode;

        private Title title;

        @JsonProperty("publication-date")
        private PublicationDate publicationDate;

        @JsonProperty("journal-title")
        private JournalTitle journalTitle;

        private String type;

        @JsonProperty("external-ids")
        private ExternalIds externalIds;
    }

    @Data
    private static class Title {
        private TitleValue title;
    }

    @Data
    private static class TitleValue {
        private String value;
    }

    @Data
    private static class PublicationDate {
        private Year year;
        private Month month;
        private Day day;
    }

    @Data
    private static class Year {
        private String value;
    }

    @Data
    private static class Month {
        private String value;
    }

    @Data
    private static class Day {
        private String value;
    }

    @Data
    private static class JournalTitle {
        private String value;
    }

    @Data
    private static class ExternalIds {
        @JsonProperty("external-id")
        private List<ExternalId> externalId;
    }

    @Data
    private static class ExternalId {
        @JsonProperty("external-id-type")
        private String externalIdType;

        @JsonProperty("external-id-value")
        private String externalIdValue;
    }

    // ==================== EXCEPTIONS ====================

    public static class PublicationImportException extends RuntimeException {
        public PublicationImportException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    public static class PublicationNotFoundException extends RuntimeException {
        public PublicationNotFoundException(String message) {
            super(message);
        }
    }
}