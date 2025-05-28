package net.ossama.smartplatformeteacher.Model.Course;

import java.util.Arrays;

public enum CourseLevel {
    UNDERGRADUATE("Licence"),
    GRADUATE("Master"),
    DOCTORAL("Doctorat"),
    PROFESSIONAL("Formation Continue");

    private final String displayName;

    // Constructeur
    CourseLevel(String displayName) {
        this.displayName = displayName;
    }

    // Getter pour le nom d'affichage
    public String getDisplayName() {
        return displayName;
    }

    // Méthode pour convertir à partir d'une chaîne
    public static CourseLevel fromString(String text) {
        if (text != null) {
            for (CourseLevel level : values()) {
                if (level.displayName.equalsIgnoreCase(text) ||
                        level.name().equalsIgnoreCase(text)) {
                    return level;
                }
            }
        }
        return UNDERGRADUATE; // Valeur par défaut
    }

    // Méthode pour obtenir tous les noms d'affichage
    public static String[] getDisplayNames() {
        return Arrays.stream(values())
                .map(CourseLevel::getDisplayName)
                .toArray(String[]::new);
    }
}