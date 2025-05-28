package net.ossama.smartplatformeteacher.repository;

import net.ossama.smartplatformeteacher.Model.User.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    // Récupérer un utilisateur avec ses publications en une seule requête
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.publications WHERE u.id = :userId")
    User findByIdWithPublications(@Param("userId") Long userId);

   /* // Récupérer un utilisateur avec ses publications, son CV et ses rôles en une seule requête
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.publications  LEFT JOIN FETCH u.roles WHERE u.id = :userId")
    User findByIdWithAllData(@Param("userId") Long userId);*/

    // Utilisateur par email avec publications
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.publications WHERE u.email = :email")
    User findByEmailWithPublications(@Param("email") String email);
}
