package net.ossama.smartplatformeteacher.repository;

import net.ossama.smartplatformeteacher.Model.User.ExternalProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExternalProfileRepository extends JpaRepository<ExternalProfile, Long> {

    List<ExternalProfile> findByUserId(Long userId);

    Optional<ExternalProfile> findByUserIdAndProfileType(Long userId, String profileType);

    @Query("SELECT ep FROM ExternalProfile ep WHERE ep.user.id = :userId AND ep.profileType = :profileType")
    Optional<ExternalProfile> findByUserIdAndType(@Param("userId") Long userId, @Param("profileType") String profileType);

    boolean existsByUserIdAndProfileType(Long userId, String profileType);

    void deleteByUserIdAndId(Long userId, Long externalProfileId);
}
