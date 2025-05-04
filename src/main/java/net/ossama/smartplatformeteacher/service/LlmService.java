/*package net.ossama.smartplatformeteacher.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@Service
public class LlmService {

    private static final Logger logger = Logger.getLogger(LlmService.class.getName());

    @Value("${gemini.api.key}")
    private String apiKey;

    // The current model name might have changed
    private static final String DEFAULT_MODEL = "gemini-1.5-pro";
    private String modelName = DEFAULT_MODEL;
    private boolean modelInitialized = false;

    public String summarize(String text) {
        // Initialize model name if not already done
        if (!modelInitialized) {
            initializeModel();
        }

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Try the updated API endpoint format (v1 instead of v1beta)
        String url = "https://generativelanguage.googleapis.com/v1/models/" + modelName + ":generateContent?key=" + apiKey;

        Map<String, Object> payload = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", "Résume ce texte académique en 200 mots : " + text)
                        ))
                )
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

            List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.getBody().get("candidates");
            Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
            List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");

            return (String) parts.get(0).get("text");

        } catch (Exception e) {
            logger.severe("Error with Gemini API: " + e.getMessage());
            return "Erreur Gemini : " + e.getMessage();
        }
    }

    private void initializeModel() {
        try {
            RestTemplate restTemplate = new RestTemplate();

            // List all available models
            String listModelsUrl = "https://generativelanguage.googleapis.com/v1/models?key=" + apiKey;

            ResponseEntity<Map> response = restTemplate.exchange(
                    listModelsUrl,
                    HttpMethod.GET,
                    null,
                    Map.class);

            List<Map<String, Object>> models = (List<Map<String, Object>>) response.getBody().get("models");

            // Log available models
            logger.info("Available models:");
            for (Map<String, Object> model : models) {
                String name = (String) model.get("name");
                logger.info("Model: " + name);

                // Extract model name from the full path (e.g., "models/gemini-pro" -> "gemini-pro")
                String shortName = name.contains("/") ? name.substring(name.lastIndexOf("/") + 1) : name;

                // Check if this is a text model that supports generateContent
                if (shortName.contains("gemini") &&
                        !shortName.contains("vision") &&
                        !shortName.contains("embedding")) {
                    modelName = shortName;
                    logger.info("Selected model: " + modelName);
                    break;
                }
            }

            modelInitialized = true;
        } catch (Exception e) {
            logger.severe("Error listing models: " + e.getMessage());
            // Keep using the default model name
        }
    }
}*/
package net.ossama.smartplatformeteacher.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@Service
public class LlmService {

    private static final Logger logger = Logger.getLogger(LlmService.class.getName());

    @Value("${gemini.api.key}")
    private String apiKey;

    private static final String MODEL_NAME = "gemini-1.5-pro";
    private final RestTemplate restTemplate = new RestTemplate();

    // Méthode summarize existante (inchangée)
    public String summarize(String text) {
        String prompt = "Résume ce texte académique en 200 mots : " + text;
        return generateContent(prompt, 0.2, 300); // Température basse pour des résumés factuels
    }

    // Nouvelle méthode generateText
    public String generateText(String prompt) {
        return generateContent(prompt, 0.7, 800); // Température plus élevée pour des réponses créatives
    }

    // Méthode privée commune pour les appels API
    private String generateContent(String prompt, double temperature, int maxTokens) {
        if (prompt == null || prompt.trim().isEmpty()) {
            return "Erreur: Le prompt ne peut pas être vide";
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String url = String.format(
                "https://generativelanguage.googleapis.com/v1/models/%s:generateContent?key=%s",
                MODEL_NAME, apiKey
        );

        Map<String, Object> part = new HashMap<>();
        part.put("text", prompt);

        Map<String, Object> content = new HashMap<>();
        content.put("parts", List.of(part));

        Map<String, Object> generationConfig = new HashMap<>();
        generationConfig.put("temperature", temperature);
        generationConfig.put("maxOutputTokens", maxTokens);

        Map<String, Object> payload = new HashMap<>();
        payload.put("contents", List.of(content));
        payload.put("generationConfig", generationConfig);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

            // Traitement de la réponse
            if (response.getBody() == null) {
                return "Erreur: Réponse vide de l'API";
            }

            List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.getBody().get("candidates");
            if (candidates == null || candidates.isEmpty()) {
                return "Erreur: Pas de résultat généré";
            }

            Map<String, Object> contentResponse = (Map<String, Object>) candidates.get(0).get("content");
            List<Map<String, Object>> parts = (List<Map<String, Object>>) contentResponse.get("parts");

            return (String) parts.get(0).get("text");

        } catch (Exception e) {
            logger.severe("Erreur avec l'API Gemini: " + e.getMessage());
            return "Erreur API: " + e.getMessage();
        }
    }
}
/*
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@Service
public class LlmService {

    private static final Logger logger = Logger.getLogger(LlmService.class.getName());

    @Value("${gemini.api.key}")
    private String apiKey;

    private static final String MODEL_NAME = "gemini-1.5-pro";

    public String summarize(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "Erreur: Le texte à résumer ne peut pas être vide";
        }

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String url = "https://generativelanguage.googleapis.com/v1/models/" + MODEL_NAME + ":generateContent?key=" + apiKey;

        // Création de la structure de requête pour l'API Gemini
        Map<String, Object> part = new HashMap<>();
        part.put("text", "Résume ce texte académique en 200 mots : " + text);

        Map<String, Object> content = new HashMap<>();
        content.put("parts", List.of(part));

        Map<String, Object> payload = new HashMap<>();
        payload.put("contents", List.of(content));

        // Ajout des paramètres de génération pour contrôler la sortie
        Map<String, Object> generationConfig = new HashMap<>();
        generationConfig.put("temperature", 0.2);  // Valeur faible pour des résumés plus factuels
        generationConfig.put("maxOutputTokens", 300);  // Limite la longueur de la sortie
        payload.put("generationConfig", generationConfig);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

            if (response.getBody() == null) {
                return "Erreur: Réponse vide de l'API";
            }

            // Parsing de la réponse
            List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.getBody().get("candidates");
            if (candidates == null || candidates.isEmpty()) {
                return "Erreur: Pas de résultat généré";
            }

            Map<String, Object> firstCandidate = candidates.get(0);
            Map<String, Object> candidateContent = (Map<String, Object>) firstCandidate.get("content");
            if (candidateContent == null) {
                return "Erreur: Structure de réponse invalide";
            }

            List<Map<String, Object>> parts = (List<Map<String, Object>>) candidateContent.get("parts");
            if (parts == null || parts.isEmpty()) {
                return "Erreur: Pas de contenu dans la réponse";
            }

            String summary = (String) parts.get(0).get("text");
            return summary != null ? summary.trim() : "Erreur: Résumé vide";

        } catch (Exception e) {
            logger.severe("Erreur avec l'API Gemini: " + e.getMessage());
            return "Erreur Gemini: " + e.getMessage();
        }
    }

    // Méthode utilitaire pour lister les modèles disponibles (utile pour le débogage)
    public String listAvailableModels() {
        RestTemplate restTemplate = new RestTemplate();

        try {
            String listModelsUrl = "https://generativelanguage.googleapis.com/v1/models?key=" + apiKey;

            ResponseEntity<Map> response = restTemplate.exchange(
                    listModelsUrl,
                    HttpMethod.GET,
                    null,
                    Map.class);

            if (response.getBody() == null) {
                return "Erreur: Réponse vide de l'API";
            }

            StringBuilder result = new StringBuilder("Modèles disponibles:\n");
            List<Map<String, Object>> models = (List<Map<String, Object>>) response.getBody().get("models");

            if (models != null) {
                for (Map<String, Object> model : models) {
                    String name = (String) model.get("name");
                    String displayName = (String) model.get("displayName");
                    result.append("- ").append(name).append(" (").append(displayName).append(")\n");
                }
            } else {
                result.append("Aucun modèle trouvé");
            }

            return result.toString();

        } catch (Exception e) {
            logger.severe("Erreur lors de la liste des modèles: " + e.getMessage());
            return "Erreur: " + e.getMessage();
        }
    }


}
*/
