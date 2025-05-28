package net.ossama.smartplatformeteacher.Model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore;
import net.ossama.smartplatformeteacher.Model.User.User;
import org.hibernate.annotations.OnDelete;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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

    @Lob
    @Column(columnDefinition = "TEXT")
    private String abstract_;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String aiGeneratedSummary;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "publication_authors", joinColumns = @JoinColumn(name = "publication_id"))
    @Column(name = "authors")
    private List<String> authors;



    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "publication_keywords", joinColumns = @JoinColumn(name = "publication_id"))
    @Column(name = "keywords", columnDefinition = "TEXT")
    private List<String> keywords;


    private String journal;
    private String conference;
    private String volume;
    private String issue;
    private String pages;
    private String doi;
    private LocalDate publicationDate;


    private String pdfUrl;

    @ManyToOne
    @JsonBackReference
    @JsonIgnore
    private User user;

    private String externalId;  // ID dans HAL, ResearchGate, etc.
    private String externalSource;  // "HAL", "ResearchGate", "Manual", etc.

    @Column(nullable = false)
    private boolean validated = false;

    private LocalDate importDate;
    private LocalDate lastModifiedDate;

    // Méthode de formatage améliorée
    public String formatPublication() {
        StringBuilder formattedPub = new StringBuilder();

        // Titre
        formattedPub.append(this.title);

        // Auteurs
        if (this.authors != null && !this.authors.isEmpty()) {
            formattedPub.append(" par ")
                    .append(formatAuthors());
        }

        // Date de publication
        if (this.publicationDate != null) {
            formattedPub.append(" (")
                    .append(this.publicationDate.getYear())
                    .append(")");
        }

        // Journal ou conférence
        if (this.journal != null) {
            formattedPub.append(" - Revue : ").append(this.journal);
        } else if (this.conference != null) {
            formattedPub.append(" - Conférence : ").append(this.conference);
        }

        // DOI si disponible
        if (this.doi != null) {
            formattedPub.append(" [DOI: ").append(this.doi).append("]");
        }

        return formattedPub.toString();
    }

    // Formater les auteurs
    public String formatAuthors() {
        if (this.authors == null || this.authors.isEmpty()) {
            return "Auteurs non spécifiés";
        }

        if (this.authors.size() <= 3) {
            return String.join(", ", this.authors);
        } else {
            // Limitez à 3 auteurs avec "et al."
            return this.authors.stream()
                    .limit(3)
                    .collect(Collectors.joining(", ")) + " et al.";
        }
    }

    // Générer une citation APA
    public String generateAPACitation() {
        return Optional.ofNullable(formatAuthors())
                .map(formattedAuthors ->
                        formattedAuthors + " (" +
                                (publicationDate != null ? publicationDate.getYear() : "n.d.") +
                                "). " + title + ". " +
                                (journal != null ? journal :
                                        (conference != null ? conference : ""))
                )
                .orElse("Citation non disponible");
    }

    // Méthode pour valider la publication
    public void validate() {
        this.validated = true;
        this.lastModifiedDate = LocalDate.now();
    }

    // Vérifier si la publication est récente
    public boolean isRecentPublication() {
        return publicationDate != null &&
                publicationDate.isAfter(LocalDate.now().minusYears(3));
    }

    // Méthode pour récupérer le résumé
    public String getEffectiveSummary() {
        // Priorité : résumé généré par IA, sinon résumé original
        return Optional.ofNullable(this.aiGeneratedSummary)
                .filter(summary -> !summary.isEmpty())
                .orElse(this.abstract_);
    }

    // Builder statique pour création simplifiée
    public static class PublicationBuilder {
        private Publication publication = new Publication();

        public PublicationBuilder withTitle(String title) {
            publication.setTitle(title);
            return this;
        }

        public PublicationBuilder withAuthors(List<String> authors) {
            publication.setAuthors(authors);
            return this;
        }

        public PublicationBuilder withJournal(String journal) {
            publication.setJournal(journal);
            return this;
        }

        public PublicationBuilder withPublicationDate(LocalDate date) {
            publication.setPublicationDate(date);
            return this;
        }

        public Publication build() {
            publication.setImportDate(LocalDate.now());
            return publication;
        }
    }

    // Méthode statique pour créer un builder
    public static PublicationBuilder builder() {
        return new PublicationBuilder();
    }


    // Méthode pour définir la source externe
    public void setExternalSource(ImportSource source) {
        this.externalSource = source.name();
    }
}
