package net.ossama.smartplatformeteacher.DTO.site;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class WebsiteTemplateDTO {
    private Long id;
    private String name;
    private String code;
    private String description;
    private String thumbnail;
    private List<String> features;
    private ColorSchemeDTO defaultColors;
    private TypographyDTO defaultFonts;
    private LayoutDTO defaultLayout;
}
