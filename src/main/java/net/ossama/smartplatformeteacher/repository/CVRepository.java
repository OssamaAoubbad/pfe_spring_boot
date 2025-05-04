package net.ossama.smartplatformeteacher.repository;


import net.ossama.smartplatformeteacher.Model.Cv;
import net.ossama.smartplatformeteacher.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CVRepository extends JpaRepository<Cv, Long> {

    // Recherche d'un CV par utilisateur
    Optional<Cv> findByUser(User user);

}
