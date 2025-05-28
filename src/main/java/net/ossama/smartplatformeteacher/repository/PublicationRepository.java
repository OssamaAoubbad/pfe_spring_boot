package net.ossama.smartplatformeteacher.repository;

import net.ossama.smartplatformeteacher.Model.Publication;
import net.ossama.smartplatformeteacher.Model.User.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RestResource;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PublicationRepository extends JpaRepository<Publication, Long> {

    // ==================== MÉTHODES EXISTANTES ====================

    @RestResource(path = "findByUserList")
    List<Publication> findByUser(User user);

    @RestResource(path = "findByUserPagination")
    Page<Publication> findByUser(User user, Pageable pageable);

    Optional<Publication> findByExternalIdAndExternalSource(String externalId, String externalSource);

    List<Publication> findByValidated(boolean validated);

    @Query("SELECT p FROM Publication p JOIN FETCH p.user WHERE p.id = :id")
    Optional<Publication> findByIdWithUser(@Param("id") Long id);

    @Query("SELECT p FROM Publication p WHERE p.user.id = :userId")
    List<Publication> findByUserId(@Param("userId") Long userId);

    @Query("SELECT p FROM Publication p WHERE p.user.id = :userId")
    Page<Publication> findByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT p FROM Publication p LEFT JOIN FETCH p.authors WHERE p.user.id = :userId")
    List<Publication> findByUserIdWithAuthors(@Param("userId") Long userId);

    @Query("SELECT p FROM Publication p WHERE p.user.id = :userId ORDER BY p.publicationDate DESC")
    List<Publication> findRecentByUserId(@Param("userId") Long userId, Pageable pageable);

    // ==================== NOUVELLES MÉTHODES POUR DÉTECTION DE DOUBLONS ====================

    /**
     * Vérifier l'existence d'une publication par DOI pour un utilisateur spécifique
     * Utilisé pour éviter les doublons lors de l'import
     */
    boolean existsByDoiAndUser(String doi, User user);

    /**
     * Vérifier l'existence d'une publication par ID externe et source pour un utilisateur
     * Utilisé pour éviter les doublons d'import depuis ORCID, HAL, etc.
     */
    boolean existsByExternalIdAndExternalSourceAndUser(String externalId, String externalSource, User user);

    /**
     * Vérifier l'existence d'une publication par titre pour un utilisateur
     * Utilisé comme fallback pour la détection de doublons
     */
    boolean existsByTitleIgnoreCaseAndUser(String title, User user);

    /**
     * Trouver une publication par DOI et utilisateur
     * Utile pour la mise à jour de publications existantes
     */
    Optional<Publication> findByDoiAndUser(String doi, User user);

    /**
     * Trouver une publication par ID externe, source et utilisateur
     * Utile pour la mise à jour de publications importées
     */
    Optional<Publication> findByExternalIdAndExternalSourceAndUser(String externalId, String externalSource, User user);

    // ==================== MÉTHODES DE RECHERCHE AVANCÉE ====================

    /**
     * Rechercher des publications par titre (recherche partielle)
     */
    @Query("SELECT p FROM Publication p WHERE p.user = :user AND LOWER(p.title) LIKE LOWER(CONCAT('%', :title, '%'))")
    List<Publication> findByUserAndTitleContainingIgnoreCase(@Param("user") User user, @Param("title") String title);

    /**
     * Rechercher des publications par auteur
     */
    @Query("SELECT p FROM Publication p WHERE p.user = :user AND EXISTS (SELECT a FROM p.authors a WHERE LOWER(a) LIKE LOWER(CONCAT('%', :author, '%')))")
    List<Publication> findByUserAndAuthorsContainingIgnoreCase(@Param("user") User user, @Param("author") String author);

    /**
     * Rechercher des publications par mot-clé
     */
    @Query("SELECT p FROM Publication p WHERE p.user = :user AND EXISTS (SELECT k FROM p.keywords k WHERE LOWER(k) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Publication> findByUserAndKeywordsContainingIgnoreCase(@Param("user") User user, @Param("keyword") String keyword);

    /**
     * Trouver les publications par source d'import
     */
    List<Publication> findByUserAndExternalSource(User user, String externalSource);

    /**
     * Compter les publications par source pour un utilisateur
     */
    @Query("SELECT p.externalSource, COUNT(p) FROM Publication p WHERE p.user = :user GROUP BY p.externalSource")
    List<Object[]> countByUserGroupByExternalSource(@Param("user") User user);

    // ==================== MÉTHODES STATISTIQUES ====================

    /**
     * Compter les publications validées d'un utilisateur
     */
    long countByUserAndValidated(User user, boolean validated);

    /**
     * Compter les publications avec résumé IA d'un utilisateur
     */
    @Query("SELECT COUNT(p) FROM Publication p WHERE p.user = :user AND p.aiGeneratedSummary IS NOT NULL AND p.aiGeneratedSummary != ''")
    long countByUserWithAiSummary(@Param("user") User user);

    /**
     * Compter les publications récentes (3 dernières années) d'un utilisateur
     */
    @Query("SELECT COUNT(p) FROM Publication p WHERE p.user = :user AND p.publicationDate >= :cutoffDate")
    long countRecentPublications(@Param("user") User user, @Param("cutoffDate") java.time.LocalDate cutoffDate);

    // ==================== MÉTHODES DE TRI ET FILTRAGE ====================

    /**
     * Trouver les publications triées par date de publication
     */
    List<Publication> findByUserOrderByPublicationDateDesc(User user);

    /**
     * Trouver les publications triées par titre
     */
    List<Publication> findByUserOrderByTitleAsc(User user);

    /**
     * Trouver les publications non validées d'un utilisateur
     */
    List<Publication> findByUserAndValidatedFalse(User user);

    /**
     * Trouver les publications avec DOI d'un utilisateur
     */
    @Query("SELECT p FROM Publication p WHERE p.user = :user AND p.doi IS NOT NULL AND p.doi != ''")
    List<Publication> findByUserWithDoi(@Param("user") User user);

    /**
     * Trouver les publications sans résumé IA d'un utilisateur
     */
    @Query("SELECT p FROM Publication p WHERE p.user = :user AND (p.aiGeneratedSummary IS NULL OR p.aiGeneratedSummary = '')")
    List<Publication> findByUserWithoutAiSummary(@Param("user") User user);
}