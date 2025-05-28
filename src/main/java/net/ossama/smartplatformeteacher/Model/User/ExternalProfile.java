package net.ossama.smartplatformeteacher.Model.User;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "external_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExternalProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String profileType;  //type of .. "ResearchGate", "ORCID", "Google Scholar"

    @Column(nullable = false)
    private String profileId;

    private String profileUrl;

    @JsonBackReference
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}