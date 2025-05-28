package net.ossama.smartplatformeteacher.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.ossama.smartplatformeteacher.Model.Publication;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO pour la réponse d'import de publications
 * Utilisé pour retourner des informations détaillées sur l'import
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImportResponse {

    /**
     * Indique si l'import s'est déroulé avec succès
     */
    private boolean success;

    /**
     * Nombre total de publications trouvées dans la source externe
     */
    @JsonProperty("total_found")
    private int totalFound;

    /**
     * Nombre de publications effectivement importées
     */
    @JsonProperty("total_imported")
    private int totalImported;

    /**
     * Nombre de publications ignorées (doublons, erreurs, etc.)
     */
    @JsonProperty("total_skipped")
    private int totalSkipped;

    /**
     * Liste des publications importées avec succès
     */
    private List<Publication> publications = new ArrayList<>();

    /**
     * Message descriptif du résultat de l'import
     */
    private String message;

    /**
     * Source d'import (ORCID, HAL, etc.)
     */
    private String source;

    /**
     * Identifiant utilisé pour l'import
     */
    private String identifier;

    /**
     * Timestamp de l'import
     */
    @JsonProperty("import_timestamp")
    private LocalDateTime importTimestamp;

    /**
     * Liste des erreurs rencontrées (optionnel)
     */
    private List<String> errors = new ArrayList<>();

    /**
     * Liste des avertissements (optionnel)
     */
    private List<String> warnings = new ArrayList<>();

    // ==================== CONSTRUCTEURS UTILITAIRES ====================

    /**
     * Constructeur pour un import réussi
     */
    public ImportResponse(boolean success, int totalFound, int totalImported, int totalSkipped, String message) {
        this.success = success;
        this.totalFound = totalFound;
        this.totalImported = totalImported;
        this.totalSkipped = totalSkipped;
        this.message = message;
        this.importTimestamp = LocalDateTime.now();
    }

    /**
     * Constructeur pour un import échoué
     */
    public ImportResponse(boolean success, String message, List<String> errors) {
        this.success = success;
        this.message = message;
        this.errors = errors != null ? errors : new ArrayList<>();
        this.importTimestamp = LocalDateTime.now();
    }

    // ==================== MÉTHODES UTILITAIRES ====================

    /**
     * Ajouter une publication à la liste des publications importées
     */
    public void addPublication(Publication publication) {
        if (this.publications == null) {
            this.publications = new ArrayList<>();
        }
        this.publications.add(publication);
    }

    /**
     * Ajouter une erreur à la liste des erreurs
     */
    public void addError(String error) {
        if (this.errors == null) {
            this.errors = new ArrayList<>();
        }
        this.errors.add(error);
    }

    /**
     * Ajouter un avertissement à la liste des avertissements
     */
    public void addWarning(String warning) {
        if (this.warnings == null) {
            this.warnings = new ArrayList<>();
        }
        this.warnings.add(warning);
    }

    /**
     * Calculer le taux de succès d'import
     */
    @JsonProperty("success_rate")
    public double getSuccessRate() {
        if (totalFound == 0) {
            return 0.0;
        }
        return (double) totalImported / totalFound * 100.0;
    }

    /**
     * Vérifier si il y a des erreurs
     */
    public boolean hasErrors() {
        return errors != null && !errors.isEmpty();
    }

    /**
     * Vérifier si il y a des avertissements
     */
    public boolean hasWarnings() {
        return warnings != null && !warnings.isEmpty();
    }

    /**
     * Obtenir un résumé textuel de l'import
     */
    public String getSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append(String.format("Import %s: ", success ? "réussi" : "échoué"));

        if (success) {
            summary.append(String.format("%d/%d publications importées", totalImported, totalFound));
            if (totalSkipped > 0) {
                summary.append(String.format(" (%d ignorées)", totalSkipped));
            }
        } else {
            summary.append(message);
        }

        return summary.toString();
    }

    // ==================== FACTORY METHODS ====================

    /**
     * Créer une réponse de succès
     */
    public static ImportResponse success(int totalFound, int totalImported, int totalSkipped,
                                         List<Publication> publications, String source, String identifier) {
        ImportResponse response = new ImportResponse();
        response.setSuccess(true);
        response.setTotalFound(totalFound);
        response.setTotalImported(totalImported);
        response.setTotalSkipped(totalSkipped);
        response.setPublications(publications);
        response.setSource(source);
        response.setIdentifier(identifier);
        response.setImportTimestamp(LocalDateTime.now());
        response.setMessage(String.format("Import réussi depuis %s : %d publications importées sur %d trouvées",
                source, totalImported, totalFound));

        return response;
    }

    /**
     * Créer une réponse d'échec
     */
    public static ImportResponse failure(String message, String source, String identifier) {
        ImportResponse response = new ImportResponse();
        response.setSuccess(false);
        response.setMessage(message);
        response.setSource(source);
        response.setIdentifier(identifier);
        response.setImportTimestamp(LocalDateTime.now());
        response.setTotalFound(0);
        response.setTotalImported(0);
        response.setTotalSkipped(0);

        return response;
    }

    /**
     * Créer une réponse d'échec avec erreurs
     */
    public static ImportResponse failure(String message, List<String> errors, String source, String identifier) {
        ImportResponse response = failure(message, source, identifier);
        response.setErrors(errors);
        return response;
    }
}