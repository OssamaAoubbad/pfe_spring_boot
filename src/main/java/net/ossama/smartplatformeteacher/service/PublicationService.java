package net.ossama.smartplatformeteacher.service;


import net.ossama.smartplatformeteacher.Model.Publication;
import net.ossama.smartplatformeteacher.Model.User;
import net.ossama.smartplatformeteacher.repository.PublicationRepository;
import net.ossama.smartplatformeteacher.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class PublicationService {
    @Autowired
    private PublicationRepository publicationRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private  LlmService llmService;

    public List<Publication> getAllPublications() {
        return publicationRepository.findAll();
    }
    // Récupérer les publications d'un utilisateur sans pagination
    public List<Publication> getUserPublications(User user) {
        return publicationRepository.findByUser(user);
    }

    // Récupérer les publications d'un utilisateur avec pagination
    public Page<Publication> getUserPublicationsPaginated(User user, Pageable pageable) {
        return publicationRepository.findByUser(user, pageable);
    }

    public Publication createPublication(Publication publication) {
        // Récupérer l'utilisateur authentifié
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        System.out.println(username);
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        publication.setUser(user);

        // Enregistrer la publication
        return publicationRepository.save(publication);
    }

    public Publication updatePublication(Long id, Publication publicationDetails) {
        Publication publication = publicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Publication not found with id: " + id));
        publication.setTitle(publicationDetails.getTitle());
        publication.setAbstract_(publicationDetails.getAbstract_());
        return publicationRepository.save(publication);
    }

    public void deletePublication(Long id) {
        publicationRepository.deleteById(id);
    }

    public String generateSummaryForPublication(Long id) {
        Publication publication = publicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Publication not found"));

        String abstractText = publication.getAbstract_(); // le texte de base à résumer

        if (abstractText == null || abstractText.isBlank()) {
            throw new RuntimeException("Aucun abstract à résumer pour cette publication.");
        }

        String generatedSummary = llmService.summarize(abstractText);

        publication.setAiGeneratedSummary(generatedSummary);
        publication.setLastModifiedDate(LocalDate.now());

        publicationRepository.save(publication);

        return generatedSummary;
    }
    public void saveSummary(Long id, String summary) {
        Publication pub = publicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Publication non trouvée"));

        pub.setAiGeneratedSummary(summary);
        publicationRepository.save(pub);
    }


}