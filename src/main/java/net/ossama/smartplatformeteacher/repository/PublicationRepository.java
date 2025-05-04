package net.ossama.smartplatformeteacher.repository;

import net.ossama.smartplatformeteacher.Model.Publication;
import net.ossama.smartplatformeteacher.Model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RestResource;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PublicationRepository extends JpaRepository<Publication, Long> {
    @RestResource(path = "findByUserList")
    List<Publication> findByUser(User user);
    @RestResource(path = "findByUserPagination")
    Page<Publication> findByUser(User user, Pageable pageable);
    Optional<Publication> findByExternalIdAndExternalSource(String externalId, String externalSource);
    List<Publication> findByValidated(boolean validated);
}