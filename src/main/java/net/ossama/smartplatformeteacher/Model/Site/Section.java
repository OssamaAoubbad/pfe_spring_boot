package net.ossama.smartplatformeteacher.Model.Site;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "site_sections")
@Data
public class Section {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "site_settings_id")
    private SiteSettings siteSettings;

    private String type;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    private int priority;

    private boolean visible = true;
}