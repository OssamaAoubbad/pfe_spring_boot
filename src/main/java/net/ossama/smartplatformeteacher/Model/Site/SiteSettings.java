        package net.ossama.smartplatformeteacher.Model.Site;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.*;


import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import net.ossama.smartplatformeteacher.Model.User.User;

@Entity
@Table(name = "site_settings")
@Data
@Getter
@Setter
public class SiteSettings {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    private String template;

    @Embedded
    private ColorScheme colorScheme;

    @Embedded
    private Typography typography;

    @Embedded
    private Layout layout;

    @OneToMany(mappedBy = "siteSettings", cascade = CascadeType.ALL, orphanRemoval = true,fetch = FetchType.EAGER)
/*
    @OrderBy("order ASC")
*/
    private List<Section> sections = new ArrayList<>();

    private String siteTitle;

    @Column(columnDefinition = "TEXT")
    private String siteDescription;

    private String publishedUrl;

    private LocalDateTime lastPublishedDate;

    @Column(columnDefinition = "TEXT")
    private String customCss;

    @ElementCollection
    @CollectionTable(name = "site_languages", joinColumns = @JoinColumn(name = "site_settings_id"))
    private Set<String> supportedLanguages = new HashSet<>(Collections.singletonList("fr"));

    private String defaultLanguage = "fr";

    private boolean enhanceWithAI = false;
}
