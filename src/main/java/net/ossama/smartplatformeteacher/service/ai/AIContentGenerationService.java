package net.ossama.smartplatformeteacher.service.ai;

import net.ossama.smartplatformeteacher.Model.Course.Course;
import net.ossama.smartplatformeteacher.Model.Publication;
import net.ossama.smartplatformeteacher.Model.User.User;

import java.util.List;

public interface AIContentGenerationService {
    // Amélioration de la description de profil
    String enhanceProfileDescription(String originalDescription);
    // Autres méthodes de génération de contenu
    String generateCVSummary(User user);
    String translateContent(String content, String targetLanguage);
    public String generateCourseDescription(Course course);
    String generatePublicationSummary(Publication publication);  // AI-generated summary
    List<String> extractKeywords(Publication publication);
}