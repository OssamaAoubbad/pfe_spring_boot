package net.ossama.smartplatformeteacher.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "publications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Publication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 5000)
    private String abstract_;

    @Column(length = 2000)
    private String aiGeneratedSummary;

    @ElementCollection
    private List<String> authors;

    private String journal;
    private String conference;
    private String volume;
    private String issue;
    private String pages;
    private String doi;
    private LocalDate publicationDate;

    private String pdfUrl;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonIgnore // Ignorer cette relation lors de la sérialisation JSON
    private User user;

    private String externalId;  // ID dans HAL, ResearchGate, etc.
    private String externalSource;  // "HAL", "ResearchGate", "Manual", etc.

    @Column(nullable = false)
    private boolean validated = false;

    private LocalDate importDate;
    private LocalDate lastModifiedDate;
}
