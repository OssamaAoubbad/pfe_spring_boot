package net.ossama.smartplatformeteacher.Model.webSite;


import jakarta.persistence.*;
import lombok.Data;
import net.ossama.smartplatformeteacher.Model.User.User;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "personal_websites")
public class PersonalWebsite {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

   @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(unique = true, nullable = false)
    private String websiteUrl;

    @Enumerated(EnumType.STRING)
    private WebsiteTemplate template;

    @Column(length = 1000)
    private String customCss;

    @Column(length = 500)
    private String siteTitle;

    @Column(length = 1000)
    private String siteDescription;

    @ElementCollection
    @CollectionTable(name = "website_sections", joinColumns = @JoinColumn(name = "website_id"))
    private List<WebsiteSection> sections;

    private boolean isPublished;
    private LocalDateTime createdAt;
    private LocalDateTime lastUpdatedAt;
}





