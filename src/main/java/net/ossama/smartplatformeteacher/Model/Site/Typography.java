package net.ossama.smartplatformeteacher.Model.Site;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import lombok.Data;

@Embeddable
@Data
public class Typography {
    private String headingFont;
    private String bodyFont;
    private String headingWeight;

    @Embedded
    private FontSizes fontSizes;
}
