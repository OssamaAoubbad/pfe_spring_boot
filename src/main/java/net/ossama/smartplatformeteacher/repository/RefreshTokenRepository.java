package net.ossama.smartplatformeteacher.repository;

import net.ossama.smartplatformeteacher.Model.token.RefreshToken;
import net.ossama.smartplatformeteacher.Model.User.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    // Trouver un token par sa valeur (utilisé dans /refresh)
    Optional<RefreshToken> findByToken(String token);

    // Trouver tous les tokens d'un utilisateur
    List<RefreshToken> findAllByUser(User user);

    // Trouver les tokens actifs d'un utilisateur (utilisé pour vérifier les sessions valides)
    @Query("SELECT rt FROM RefreshToken rt WHERE rt.user = :user AND rt.revoked = false AND rt.expiryDate > :now")
    List<RefreshToken> findActiveTokensByUser(User user, Instant now);

    // Supprimer tous les tokens expirés (ex: via un scheduler)
    void deleteByExpiryDateBefore(Instant now);

    // Supprimer tous les tokens d’un utilisateur (logout all)
    void deleteAllByUser(User user);

    // Supprimer un token spécifique
    void deleteByToken(String token);

    // Vérifier si un token existe
    boolean existsByToken(String token);
}

