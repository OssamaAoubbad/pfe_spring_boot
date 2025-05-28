package net.ossama.smartplatformeteacher.DTO.site;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;

@Data
public class SectionDTO {
    private Long id;
    private String type;
    private String title;
    private JsonNode content; // Objet JSON pour stocker différents types de contenu
    private int order;
    private boolean visible;
}