package net.ossama.smartplatformeteacher.DTO.site;

import lombok.Data;
import net.ossama.smartplatformeteacher.Model.webSite.WebsiteTemplate;
import net.ossama.smartplatformeteacher.Model.webSite.WebsiteSection;
import java.util.List;

@Data
public class PersonalWebsiteDTO {
    private Long id;
    private String websiteUrl;
    private WebsiteTemplate template;
    private String customCss;
    private String siteTitle;
    private String siteDescription;
    private List<WebsiteSection> sections;
    private boolean isPublished;
}