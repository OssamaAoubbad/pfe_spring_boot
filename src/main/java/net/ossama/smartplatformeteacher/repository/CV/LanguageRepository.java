package net.ossama.smartplatformeteacher.repository.CV;

import net.ossama.smartplatformeteacher.Model.Cv.Language;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LanguageRepository extends JpaRepository<Language, Long> {

    /**
     * Trouve les langues par niveau
     *
     * @param level Niveau CECRL (A1, A2, B1, B2, C1, C2)
     * @return Liste des langues
     */
    List<Language> findByLevel(String level);

    /**
     * Trouve les langues par nom
     *
     * @param name Nom de la langue
     * @return Liste des langues
     */
    List<Language> findByNameContainingIgnoreCase(String name);

    /**
     * Trouve les langues avancées (C1, C2)
     *
     * @return Liste des langues avancées
     */
    @Query("SELECT l FROM Language l WHERE l.level IN ('C1', 'C2')")
    List<Language> findAdvancedLanguages();

    /**
     * Trouve les langues par ordre d'affichage
     *
     * @return Liste des langues triées
     */
    List<Language> findAllByOrderByDisplayOrderAsc();

    /**
     * Trouve une langue spécifique par nom exact
     *
     * @param name Nom exact de la langue
     * @return Langue si trouvée
     */
    Language findByNameIgnoreCase(String name);

    /**
     * Compte les langues par niveau
     *
     * @return Map des langues par niveau
     */
    @Query("SELECT l.level, COUNT(l) FROM Language l GROUP BY l.level")
    List<Object[]> countLanguagesByLevel();

    /**
     * Recherche dans les langues
     *
     * @param keyword Mot-clé
     * @return Liste des langues correspondantes
     */
    @Query("SELECT l FROM Language l WHERE " +
            "LOWER(l.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Language> searchLanguages(@Param("keyword") String keyword);
}