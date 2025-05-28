package net.ossama.smartplatformeteacher.Model.Site;

import jakarta.persistence.Embeddable;
import lombok.Data;

@Embeddable
@Data
public class Layout {
    private String containerWidth;
    private String headerStyle;
    private String footerStyle;
    private String navigationPosition;
}