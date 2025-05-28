/*
package net.ossama.smartplatformeteacher.repository;


import net.ossama.smartplatformeteacher.Model.PersonalWebsite;
import net.ossama.smartplatformeteacher.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PersonalWebsiteRepository extends JpaRepository<PersonalWebsite, Long> {
*/
/*
    Optional<PersonalWebsite> findByUser(User user);
*//*

    Optional<PersonalWebsite> findByWebsiteUrl(String websiteUrl);
    boolean existsByWebsiteUrl(String websiteUrl);
}*/
