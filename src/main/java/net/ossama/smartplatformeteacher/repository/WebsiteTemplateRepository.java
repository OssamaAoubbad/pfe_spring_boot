package net.ossama.smartplatformeteacher.repository;


import net.ossama.smartplatformeteacher.Model.Site.WebsiteTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


import net.ossama.smartplatformeteacher.Model.Site.WebsiteTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WebsiteTemplateRepository extends JpaRepository<WebsiteTemplate, Long> {

    /**
     * Trouve tous les templates actifs
     */
    List<WebsiteTemplate> findByActiveTrue();

    /**
     * Trouve tous les templates triés par ordre
     */
    @Query("SELECT wt FROM WebsiteTemplate wt WHERE wt.active = true ORDER BY wt.sortOrder ASC")
    List<WebsiteTemplate> findAllActiveOrderBySortOrder();

    /**
     * Trouve un template par son code et actif
     */
    Optional<WebsiteTemplate> findByCodeAndActiveTrue(String code);

    /**
     * Trouve un template par son nom et actif
     */
    Optional<WebsiteTemplate> findByNameAndActiveTrue(String name);

    /**
     * Trouve un template par son code (actif ou non)
     */
    Optional<WebsiteTemplate> findByCode(String code);

    /**
     * Trouve un template par son nom (actif ou non)
     */
    Optional<WebsiteTemplate> findByName(String name);

    /**
     * Vérifie si un template avec ce code existe déjà
     */
    boolean existsByCode(String code);

    /**
     * Vérifie si un template avec ce nom existe déjà
     */
    boolean existsByName(String name);

    /**
     * Trouve les templates avec un nom contenant la chaîne donnée
     */
    @Query("SELECT wt FROM WebsiteTemplate wt WHERE wt.active = true AND LOWER(wt.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<WebsiteTemplate> findByNameContainingIgnoreCase(@Param("name") String name);

    /**
     * Compte le nombre de templates actifs
     */
    long countByActiveTrue();

    /**
     * Trouve les templates par ordre de tri
     */
    List<WebsiteTemplate> findByActiveTrueOrderBySortOrderAsc();
}