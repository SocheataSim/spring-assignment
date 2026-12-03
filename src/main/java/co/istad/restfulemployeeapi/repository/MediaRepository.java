package co.istad.restfulemployeeapi.repository;

import co.istad.restfulemployeeapi.domain.Media;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MediaRepository extends JpaRepository<Media, String> {
    Optional<Media> findFirstByFileName(String fileName);
}
