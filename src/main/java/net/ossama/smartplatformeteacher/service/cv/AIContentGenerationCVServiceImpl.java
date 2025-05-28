package net.ossama.smartplatformeteacher.service.cv;



import net.ossama.smartplatformeteacher.DTO.CV.CvDTO;
import net.ossama.smartplatformeteacher.DTO.CV.EducationDTO;
import net.ossama.smartplatformeteacher.DTO.CV.ExperienceDTO;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;



import net.ossama.smartplatformeteacher.service.cv.AIContentGenerationCVService;
import net.ossama.smartplatformeteacher.service.LlmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;



@Service
public class AIContentGenerationCVServiceImpl implements AIContentGenerationCVService {

    @Autowired
    private LlmService llmService;

    @Override
    public String generateContent(String prompt) {
        return llmService.generateText(prompt);
    }

    @Override
    public String generateCvSummary(CvDTO cvData) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Génère un résumé professionnel académique pour ce CV:\n\n");

        // Informations de base
        if (cvData.getTitle() != null) {
            prompt.append("Titre: ").append(cvData.getTitle()).append("\n");
        }

        // Formations
        if (cvData.getEducations() != null && !cvData.getEducations().isEmpty()) {
            prompt.append("\nFormations:\n");
            for (EducationDTO education : cvData.getEducations()) {
                prompt.append("- ").append(education.getDegree())
                        .append(" à ").append(education.getInstitution()).append("\n");
            }
        }

        // Expériences
        if (cvData.getExperiences() != null && !cvData.getExperiences().isEmpty()) {
            prompt.append("\nExpériences:\n");
            for (ExperienceDTO experience : cvData.getExperiences()) {
                prompt.append("- ").append(experience.getPosition())
                        .append(" chez ").append(experience.getCompany()).append("\n");
            }
        }

        // Compétences principales
        if (cvData.getSkills() != null && !cvData.getSkills().isEmpty()) {
            prompt.append("\nCompétences: ")
                    .append(cvData.getSkills().stream()
                            .map(skill -> skill.getName())
                            .collect(Collectors.joining(", ")))
                    .append("\n");
        }

        prompt.append("\nCrée un résumé professionnel de 150-200 mots qui :");
        prompt.append("\n- Met en valeur les points forts académiques");
        prompt.append("\n- Adopte un ton professionnel et engageant");
        prompt.append("\n- Utilise des mots-clés du domaine académique");
        prompt.append("\n- Évite les répétitions");

        return llmService.summarize(prompt.toString());
    }

    @Override
    public String generateExperienceDescription(ExperienceDTO experience) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Génère une description professionnelle pour cette expérience:\n\n");
        prompt.append("Poste: ").append(experience.getPosition()).append("\n");
        prompt.append("Entreprise: ").append(experience.getCompany()).append("\n");

        if (experience.getLocation() != null) {
            prompt.append("Lieu: ").append(experience.getLocation()).append("\n");
        }

        if (experience.getDescription() != null && !experience.getDescription().isEmpty()) {
            prompt.append("Description actuelle: ").append(experience.getDescription()).append("\n");
        }

        if (experience.getResponsibilities() != null && !experience.getResponsibilities().isEmpty()) {
            prompt.append("Responsabilités: ");
            prompt.append(String.join(", ", experience.getResponsibilities())).append("\n");
        }

        prompt.append("\nCrée une description qui :");
        prompt.append("\n- Met en valeur les réalisations et impacts");
        prompt.append("\n- Utilise des verbes d'action");
        prompt.append("\n- Reste concise (3-4 phrases)");
        prompt.append("\n- Adopte un ton professionnel");
        prompt.append("\n- Quantifie les résultats quand possible");

        return llmService.generateText(prompt.toString());
    }

    @Override
    public String generateEducationDescription(EducationDTO education) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Génère une description académique pour cette formation:\n\n");
        prompt.append("Diplôme: ").append(education.getDegree()).append("\n");
        prompt.append("Établissement: ").append(education.getInstitution()).append("\n");

        if (education.getDepartment() != null) {
            prompt.append("Département: ").append(education.getDepartment()).append("\n");
        }

        if (education.getDescription() != null && !education.getDescription().isEmpty()) {
            prompt.append("Description actuelle: ").append(education.getDescription()).append("\n");
        }

        prompt.append("\nCrée une description qui :");
        prompt.append("\n- Met en valeur les spécialisations et compétences acquises");
        prompt.append("\n- Mentionne les projets ou recherches significatifs");
        prompt.append("\n- Reste concise (2-3 phrases)");
        prompt.append("\n- Adopte un ton académique professionnel");

        return llmService.generateText(prompt.toString());
    }

    @Override
    public String enhanceContent(String section, String originalContent) {
        if (originalContent == null || originalContent.trim().isEmpty()) {
            return "Erreur: Contenu original vide";
        }

        StringBuilder prompt = new StringBuilder();
        prompt.append("Améliore ce contenu de CV (section: ").append(section).append("):\n\n");
        prompt.append("Contenu original:\n").append(originalContent).append("\n\n");

        switch (section.toLowerCase()) {
            case "summary":
            case "resume":
                prompt.append("Améliore ce résumé en le rendant plus impactant et professionnel.");
                break;
            case "experience":
                prompt.append("Améliore cette description d'expérience en utilisant des verbes d'action et en quantifiant les résultats.");
                break;
            case "education":
                prompt.append("Améliore cette description de formation en mettant l'accent sur les compétences acquises.");
                break;
            default:
                prompt.append("Améliore ce contenu en le rendant plus professionnel et impactant.");
        }

        prompt.append("\nGarde le même style et la même longueur approximative.");

        return llmService.generateText(prompt.toString());
    }

    @Override
    public List<String> generateCvSuggestions(CvDTO cvData) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Analyse ce CV et donne 5 suggestions d'amélioration concrètes:\n\n");

        // Analyser la complétude
        prompt.append("Complétude du CV: ").append(cvData.getCompletenessScore()).append("%\n");
        prompt.append("Sections présentes:\n");

        if (cvData.getEducations() != null && !cvData.getEducations().isEmpty()) {
            prompt.append("- Formations (").append(cvData.getEducations().size()).append(")\n");
        }
        if (cvData.getExperiences() != null && !cvData.getExperiences().isEmpty()) {
            prompt.append("- Expériences (").append(cvData.getExperiences().size()).append(")\n");
        }
        if (cvData.getSkills() != null && !cvData.getSkills().isEmpty()) {
            prompt.append("- Compétences (").append(cvData.getSkills().size()).append(")\n");
        }
        if (cvData.getLanguages() != null && !cvData.getLanguages().isEmpty()) {
            prompt.append("- Langues (").append(cvData.getLanguages().size()).append(")\n");
        }

        prompt.append("\nDonne 5 suggestions spécifiques pour améliorer ce CV académique:");
        prompt.append("\n- Une suggestion par ligne");
        prompt.append("\n- Sois concret et actionnable");
        prompt.append("\n- Focus sur l'impact professionnel");

        String suggestions = llmService.generateText(prompt.toString());

        // Parser les suggestions (une par ligne)
        return Arrays.stream(suggestions.split("\n"))
                .filter(line -> !line.trim().isEmpty())
                .map(String::trim)
                .collect(Collectors.toList());
    }

    @Override
    public List<String> generateKeywords(CvDTO cvData) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Génère 10 mots-clés pertinents pour ce CV académique:\n\n");

        if (cvData.getAcademicField() != null) {
            prompt.append("Domaine: ").append(cvData.getAcademicField()).append("\n");
        }

        if (cvData.getSummary() != null) {
            prompt.append("Résumé: ").append(cvData.getSummary()).append("\n");
        }

        prompt.append("\nMots-clés (séparés par des virgules):");

        String keywords = llmService.generateText(prompt.toString());

        return Arrays.stream(keywords.split(","))
                .map(String::trim)
                .filter(keyword -> !keyword.isEmpty())
                .collect(Collectors.toList());
    }

    @Override
    public String translateCvContent(String content, String targetLanguage) {
        return llmService.translateAcademicText(content, targetLanguage);
    }

    @Override
    public String generateCoverLetter(CvDTO cvData, String jobDescription) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Génère une lettre de motivation basée sur ce CV et cette offre:\n\n");

        prompt.append("PROFIL DU CANDIDAT:\n");
        if (cvData.getSummary() != null) {
            prompt.append("Résumé: ").append(cvData.getSummary()).append("\n");
        }

        if (cvData.getExperiences() != null && !cvData.getExperiences().isEmpty()) {
            prompt.append("Expériences clés:\n");
            cvData.getExperiences().stream()
                    .limit(3)
                    .forEach(exp -> prompt.append("- ").append(exp.getPosition()).append(" chez ").append(exp.getCompany()).append("\n"));
        }

        prompt.append("\nOFFRE D'EMPLOI:\n").append(jobDescription).append("\n\n");

        prompt.append("Crée une lettre de motivation qui :");
        prompt.append("\n- Fait le lien entre l'expérience et l'offre");
        prompt.append("\n- Met en valeur les compétences pertinentes");
        prompt.append("\n- Adopte un ton professionnel et personnalisé");
        prompt.append("\n- Fait environ 300 mots");

        return llmService.generateText(prompt.toString());
    }

    @Override
    public List<String> optimizeForField(CvDTO cvData, String academicField) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Optimise ce CV pour le domaine: ").append(academicField).append("\n\n");

        prompt.append("CV actuel:\n");
        if (cvData.getAiGeneratedSummary() != null) {
            prompt.append("Résumé: ").append(cvData.getSummary()).append("\n");
        }

        prompt.append("Compétences: ");
        if (cvData.getSkills() != null && !cvData.getSkills().isEmpty()) {
            prompt.append(cvData.getSkills().stream()
                    .map(skill -> skill.getName())
                    .collect(Collectors.joining(", ")));
        }
        prompt.append("\n\n");

        prompt.append("Donne 5 recommandations spécifiques pour optimiser ce CV pour le domaine ").append(academicField).append(":");

        String recommendations = llmService.generateText(prompt.toString());

        return Arrays.stream(recommendations.split("\n"))
                .filter(line -> !line.trim().isEmpty())
                .map(String::trim)
                .collect(Collectors.toList());
    }
}