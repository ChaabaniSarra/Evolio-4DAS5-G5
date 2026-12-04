
package tn.esprit.userservice.Repositories;

import tn.esprit.userservice.Entities.SkillEndorsement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SkillEndorsementRepository
        extends JpaRepository<SkillEndorsement, UUID> {

    List<SkillEndorsement> findBySkill_Id(UUID skillId);

    boolean existsBySkill_IdAndEndorsedBy_Id(
            UUID skillId,
            UUID userId
    );
}
