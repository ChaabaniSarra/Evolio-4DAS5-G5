
package tn.esprit.userservice.Repositories;

import tn.esprit.userservice.Entities.LearningProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LearningProfileRepository
        extends JpaRepository<LearningProfile, UUID> {

    List<LearningProfile> findByUserIdOrderByCompletedAtDesc(UUID userId);

    Optional<LearningProfile> findFirstByUserIdOrderByCompletedAtDesc(UUID userId);
}
