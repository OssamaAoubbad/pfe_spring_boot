package net.ossama.smartplatformeteacher.service;
import net.ossama.smartplatformeteacher.Model.token.RefreshToken;
import net.ossama.smartplatformeteacher.Model.User.User;
import net.ossama.smartplatformeteacher.repository.RefreshTokenRepository;
import net.ossama.smartplatformeteacher.security.jwt.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class RefreshTokenService {

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private JwtUtils jwtUtils;

    public RefreshToken createRefreshToken(User user, String userAgent, String ipAddress) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(jwtUtils.generateRefreshToken());
        refreshToken.setExpiryDate(jwtUtils.getRefreshTokenExpiryDate().toInstant());
        refreshToken.setUserAgent(userAgent);
        refreshToken.setIpAddress(ipAddress);

        return refreshTokenRepository.save(refreshToken);
    }


    /**
     * Trouver un refresh token par sa valeur
     */
    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    /**
     * Vérifier et valider un refresh token
     */
    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.isExpired() || token.isRevoked()) {
            refreshTokenRepository.delete(token);
            throw new RuntimeException("Refresh token expiré ou révoqué. Veuillez vous reconnecter.");
        }

        // Mettre à jour la date de dernière utilisation
        token.updateLastUsed();
        return refreshTokenRepository.save(token);
    }

    /**
     * Révoquer un token spécifique
     */
    public void revokeToken(String token) {
        Optional<RefreshToken> refreshToken = refreshTokenRepository.findByToken(token);
        if (refreshToken.isPresent()) {
            RefreshToken rt = refreshToken.get();
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
        }
    }

    /**
     * Révoquer tous les tokens d'un utilisateur (logout de tous les appareils)
     */
    public void revokeAllUserTokens(User user) {
        List<RefreshToken> userTokens = refreshTokenRepository.findAllByUser(user);
        for (RefreshToken token : userTokens) {
            token.setRevoked(true);
        }
        refreshTokenRepository.saveAll(userTokens);
    }

    /**
     * Supprimer un token
     */
    public void deleteToken(String token) {
        refreshTokenRepository.deleteByToken(token);
    }

    /**
     * Nettoyer les tokens expirés (à programmer avec @Scheduled)
     */
    public void cleanupExpiredTokens() {
        refreshTokenRepository.deleteByExpiryDateBefore(Instant.now());
    }

    /**
     * Obtenir tous les tokens actifs d'un utilisateur
     */
    public List<RefreshToken> getActiveUserTokens(User user) {
        return refreshTokenRepository.findActiveTokensByUser(user, Instant.now());
    }
}