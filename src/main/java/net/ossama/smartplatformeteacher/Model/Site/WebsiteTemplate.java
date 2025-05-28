package net.ossama.smartplatformeteacher.Model.Site;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "website_templates")
@Data
public class WebsiteTemplate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String code;

    private String description;

    private String thumbnailUrl;

    @Column(columnDefinition = "TEXT")
    private String features;

    private boolean active = true;

    // ✅ AJOUT : Champ manquant pour l'ordre de tri
    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    @Embedded
    private ColorScheme defaultColorScheme;

    @Embedded
    private Typography defaultTypography;

    @Embedded
    private Layout defaultLayout;

    // ✅ AJOUT : Getter personnalisé pour éviter les null
    public Integer getSortOrder() {
        return sortOrder != null ? sortOrder : 0;
    }
}