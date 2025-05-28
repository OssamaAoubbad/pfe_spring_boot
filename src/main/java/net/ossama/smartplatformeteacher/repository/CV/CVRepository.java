package net.ossama.smartplatformeteacher.repository.CV;

import net.ossama.smartplatformeteacher.Model.Cv.Cv;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

@Repository
public interface CVRepository extends JpaRepository<Cv, Long> {

    /**
     * Trouve le CV d'un utilisateur
     * @param userId ID de l'utilisateur
     * @return CV optionnel
     */
    Optional<Cv> findByUserId(Long userId);

    /**
     * Vérifie si un CV appartient à un utilisateur
     * @param cvId ID du CV
     * @param userId ID de l'utilisateur
     * @return true si le CV appartient à l'utilisateur
     */
    boolean existsByIdAndUserId(Long cvId, Long userId);


  /*  List<Cv> findAllByUserId(Long userId);

    *//**
     * Trouve les CV par titre
     * @param title Titre à rechercher
     * @return Liste des CV
     */
    List<Cv> findByTitleContainingIgnoreCase(String title);

    /**
     * Compte le nombre de CV d'un utilisateur
     * @param userId ID de l'utilisateur
     * @return Nombre de CV
     */
    long countByUserId(Long userId);

   /* *//**
     * Trouve les CV mis à jour récemment
     * @return Liste des CV récents
     *//*
    @Query("SELECT c FROM Cv c WHERE c.updatedAt >= CURRENT_DATE - 7 ORDER BY c.updatedAt DESC")
    List<Cv> findRecentlyUpdated();*/

   /* *//**
     * Recherche dans le contenu des CV
     * @param keyword Mot-clé à rechercher
     * @return Liste des CV correspondants
     *//*
    @Query("SELECT c FROM Cv c WHERE " +
            "LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(c.summary) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Cv> searchByKeyword(@Param("keyword") String keyword);*/
}





