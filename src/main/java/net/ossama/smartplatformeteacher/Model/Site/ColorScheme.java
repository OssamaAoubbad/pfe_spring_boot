package net.ossama.smartplatformeteacher.Model.Site;


import jakarta.persistence.Embeddable;
import lombok.Data;

@Embeddable
@Data
public class ColorScheme {
    private String primaryColor;
    private String secondaryColor;
    private String background;
    private String text;
    private String accent;

    private String headerBg;
    private String footerBg;
}

