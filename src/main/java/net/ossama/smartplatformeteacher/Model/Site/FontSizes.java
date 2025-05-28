package net.ossama.smartplatformeteacher.Model.Site;

import jakarta.persistence.Embeddable;
import lombok.Data;

@Embeddable
@Data
public class FontSizes {
    private String headingSize;
    private String bodySize;
}