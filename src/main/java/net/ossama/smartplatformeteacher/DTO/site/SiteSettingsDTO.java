package net.ossama.smartplatformeteacher.DTO.site;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class SiteSettingsDTO {
    private Long id;
    private Long userId;
    private String template;
    private ColorSchemeDTO colors;
    private TypographyDTO typography;
    private LayoutDTO layout;
    private List<SectionDTO> sections;
    private String siteTitle;
    private String siteDescription;
    private String publishedUrl;
    private LocalDateTime lastPublishedDate;
    private String customCss;
}



