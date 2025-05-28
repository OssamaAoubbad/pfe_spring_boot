package net.ossama.smartplatformeteacher.Model.webSite;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;

// Section de Site Web
@Embeddable
@Data
public class WebsiteSection {
    @Enumerated(EnumType.STRING)
    private SectionType type;

    @Column(length = 5000)
    private String content;

    private String title;
}
