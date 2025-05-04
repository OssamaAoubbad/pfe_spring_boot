package net.ossama.smartplatformeteacher.Model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ResearchGateProfile {

    // Fields
    private String title;
    private String summary;
    private String profileUrl; // Example of an additional field
    private List<String> publications; // Example of a list field

    // Default Constructor
    public ResearchGateProfile() {
        this.publications = new ArrayList<>();
    }

    // Parameterized Constructor
    public ResearchGateProfile(String title, String summary, String profileUrl, List<String> publications) {
        this.title = title;
        this.summary = summary;
        this.profileUrl = profileUrl;
        this.publications = publications != null ? publications : new ArrayList<>();
    }






}