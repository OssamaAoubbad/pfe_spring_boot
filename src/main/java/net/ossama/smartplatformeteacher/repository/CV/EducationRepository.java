package net.ossama.smartplatformeteacher.repository.CV;



import net.ossama.smartplatformeteacher.Model.Cv.Education;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EducationRepository extends JpaRepository<Education, Long> {

    /**
     * Trouve les formations par institution
     * @param institution Nom de l'institution
     * @return Liste des formations
     */
    List<Education> findByInstitutionContainingIgnoreCase(String institution);

    /**
     * Trouve les formations par diplôme
     * @param degree Type de diplôme
     * @return Liste des formations
     */
    List<Education> findByDegreeContainingIgnoreCase(String degree);

    /**
     * Trouve les formations par ordre d'affichage
     * @return Liste des formations triées
     */
    List<Education> findAllByOrderByDisplayOrderAsc();

   /* *//**
     * Trouve les formations par département
     * @param department Département
     * @return Liste des formations
     *//*
    List<Education> findByDepartmentContainingIgnoreCase(String department);

    *//**
     * Recherche dans les formations
     * @param keyword Mot-clé
     * @return Liste des formations correspondantes
     *//*
    @Query("SELECT e FROM Education e WHERE " +
            "LOWER(e.degree) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(e.institution) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(e.department) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Education> searchEducations(@Param("keyword") String keyword);*/
}
