package net.ossama.smartplatformeteacher.repository;

// src/main/java/com/webplatform/repository/SiteSettingsRepository.java

import net.ossama.smartplatformeteacher.Model.Site.SiteSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SiteSettingsRepository extends JpaRepository<SiteSettings, Long> {
    Optional<SiteSettings> findByUserId(Long userId);
}
