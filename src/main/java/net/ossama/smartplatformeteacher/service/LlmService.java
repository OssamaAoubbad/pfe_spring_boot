package net.ossama.smartplatformeteacher.service;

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
import java.util.logging.Level;
import java.util.logging.Logger;

@Service
public class LlmService {

    private static final Logger logger = Logger.getLogger(LlmService.class.getName());

    @Value("${gemini.api.key}")
    private String apiKey;

    private static final String MODEL_NAME = "gemini-1.5-flash"; // Changez ici
     private final RestTemplate restTemplate = new RestTemplate();

    // Méthode de résumé académique
    public String summarize(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "Erreur : Le texte à résumer ne peut pas être vide";
        }

        String prompt = "Résume ce texte académique en 200 mots, en conservant les points clés : " + text;
        return generateContent(prompt, 0.2, 300);
    }

    // Génération de texte générique
    public String generateText(String prompt) {
        if (prompt == null || prompt.trim().isEmpty()) {
            return "Erreur : Le prompt ne peut pas être vide";
        }

        return generateContent(prompt, 0.7, 800);
    }

    // Génération de résumé de publication
    public String generatePublicationSummary(String title, String fullText) {
        if (title == null || fullText == null) {
            return "Erreur : Titre ou texte manquant";
        }

        String prompt = String.format(
                "Génère un résumé académique professionnel pour la publication : \n" +
                        "Titre : %s\n" +
                        "Contenu : %s\n" +
                        "Le résumé doit :\n" +
                        "- Être concis (200 mots max)\n" +
                        "- Mettre en valeur les points clés\n" +
                        "- Avoir un ton académique",
                title, fullText
        );

        return generateContent(prompt, 0.3, 300);
    }

    // Traduction de contenu académique
    public String translateAcademicText(String text, String targetLanguage) {
        if (text == null || targetLanguage == null) {
            return "Erreur : Texte ou langue cible manquant";
        }

        String prompt = String.format(
                "Traduis ce texte académique en %s. " +
                        "Préserve le ton académique et la précision technique :\n%s",
                targetLanguage, text
        );

        return generateContent(prompt, 0.2, 500);
    }

    public String generateContent(String prompt, double temperature, int maxTokens) {
        if (prompt == null || prompt.trim().isEmpty()) {
            return "Erreur: Le prompt ne peut pas être vide";
        }

        // Log pour debug
        logger.info("API Key présente: " + (apiKey != null && !apiKey.isEmpty()));
        logger.info("Prompt: " + prompt.substring(0, Math.min(50, prompt.length())));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String url = String.format(
                "https://generativelanguage.googleapis.com/v1/models/%s:generateContent?key=%s",
                MODEL_NAME, apiKey
        );

        // Structure JSON identique à votre curl
        Map<String, Object> part = new HashMap<>();
        part.put("text", prompt);

        Map<String, Object> content = new HashMap<>();
        content.put("parts", List.of(part));

        Map<String, Object> payload = new HashMap<>();
        payload.put("contents", List.of(content));

        // Ajoutez la config seulement si nécessaire
        if (temperature != 0.7 || maxTokens != 800) {
            Map<String, Object> generationConfig = new HashMap<>();
            generationConfig.put("temperature", temperature);
            generationConfig.put("maxOutputTokens", maxTokens);
            payload.put("generationConfig", generationConfig);
        }

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

        try {
            logger.info("URL appelée: " + url);
            logger.info("Payload: " + payload.toString());

            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

            logger.info("Status code: " + response.getStatusCode());
            logger.info("Response body: " + response.getBody());

            if (response.getBody() == null) {
                logger.warning("Réponse vide de l'API Gemini");
                return "Erreur: Réponse vide de l'API";
            }

            // Vérifiez s'il y a une erreur dans la réponse
            if (response.getBody().containsKey("error")) {
                Map<String, Object> error = (Map<String, Object>) response.getBody().get("error");
                logger.severe("Erreur API: " + error.toString());
                return "Erreur API: " + error.get("message");
            }

            List<Map<String, Object>> candidates =
                    (List<Map<String, Object>>) response.getBody().get("candidates");

            if (candidates == null || candidates.isEmpty()) {
                logger.warning("Pas de résultat généré par l'API Gemini");
                return "Erreur: Pas de résultat généré";
            }

            Map<String, Object> contentResponse =
                    (Map<String, Object>) candidates.get(0).get("content");

            List<Map<String, Object>> parts =
                    (List<Map<String, Object>>) contentResponse.get("parts");

            String generatedText = (String) parts.get(0).get("text");
            return generatedText != null ? generatedText.trim() : "Erreur: Contenu généré vide";

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Erreur complète avec l'API Gemini", e);

            // Log plus détaillé de l'erreur
            if (e.getMessage() != null) {
                logger.severe("Message d'erreur: " + e.getMessage());
            }

            return "Erreur API: " + e.getMessage();
        }
    }

    // Méthode utilitaire pour lister les modèles disponibles
    public String listAvailableModels() {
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
            List<Map<String, Object>> models =
                    (List<Map<String, Object>>) response.getBody().get("models");

            if (models != null) {
                for (Map<String, Object> model : models) {
                    String name = (String) model.get("name");
                    result.append("- ").append(name).append("\n");
                }
            } else {
                result.append("Aucun modèle trouvé");
            }

            return result.toString();

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Erreur lors de la liste des modèles", e);
            return "Erreur: " + e.getMessage();
        }
    }
}