package net.ossama.smartplatformeteacher.repository.CV;

import net.ossama.smartplatformeteacher.Model.Cv.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

    /**
     * Trouve les compétences par catégorie
     * @param category Catégorie
     * @return Liste des compétences
     */
    List<Skill> findByCategoryContainingIgnoreCase(String category);

    /**
     * Trouve les compétences par niveau
     * @param level Niveau (1-5)
     * @return Liste des compétences
     */
    List<Skill> findByLevel(Integer level);

    /**
     * Trouve les compétences par niveau minimum
     * @param minLevel Niveau minimum
     * @return Liste des compétences
     */
    List<Skill> findByLevelGreaterThanEqual(Integer minLevel);

    /**
     * Trouve les compétences par ordre d'affichage
     * @return Liste des compétences triées
     */
    List<Skill> findAllByOrderByDisplayOrderAsc();

    /**
     * Trouve les compétences par nom
     * @param name Nom de la compétence
     * @return Liste des compétences
     */
    List<Skill> findByNameContainingIgnoreCase(String name);

    /**
     * Groupe les compétences par catégorie
     * @return Map des compétences par catégorie
     */
    @Query("SELECT s.category, COUNT(s) FROM Skill s GROUP BY s.category")
    List<Object[]> countSkillsByCategory();

    /**
     * Recherche dans les compétences
     * @param keyword Mot-clé
     * @return Liste des compétences correspondantes
     */
    @Query("SELECT s FROM Skill s WHERE " +
            "LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(s.category) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Skill> searchSkills(@Param("keyword") String keyword);
}