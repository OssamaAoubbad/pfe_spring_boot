package net.ossama.smartplatformeteacher.repository.CV;


import net.ossama.smartplatformeteacher.Model.Cv.Experience;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExperienceRepository extends JpaRepository<Experience, Long> {

    /**
     * Trouve les expériences par entreprise
     * @param company Nom de l'entreprise
     * @return Liste des expériences
     */
    List<Experience> findByCompanyContainingIgnoreCase(String company);

    /**
     * Trouve les expériences par poste
     * @param position Intitulé du poste
     * @return Liste des expériences
     */
    List<Experience> findByPositionContainingIgnoreCase(String position);

    /**
     * Trouve les expériences actuelles
     * @return Liste des expériences en cours
     */
    List<Experience> findByCurrentTrue();

    /**
     * Trouve les expériences par ordre d'affichage
     * @return Liste des expériences triées
     */
    List<Experience> findAllByOrderByDisplayOrderAsc();

    /**
     * Trouve les expériences par localisation
     * @param location Localisation
     * @return Liste des expériences
     */
    List<Experience> findByLocationContainingIgnoreCase(String location);


  /*  @Query("SELECT e FROM Experience e WHERE " +
            "LOWER(e.position) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(e.company) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(e.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Experience> searchExperiences(@Param("keyword") String keyword);


    @Query("SELECT COUNT(e) FROM Experience e WHERE e.current = false")
    long countCompletedExperiences();*/

}
