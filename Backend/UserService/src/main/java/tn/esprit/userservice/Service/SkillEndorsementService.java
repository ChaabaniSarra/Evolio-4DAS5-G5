
package tn.esprit.userservice.Service;

import tn.esprit.userservice.Dto.SkillEndorsementRequestDTO;
import tn.esprit.userservice.Dto.SkillEndorsementResponseDTO;

import java.util.List;
import java.util.UUID;

public interface SkillEndorsementService {

    SkillEndorsementResponseDTO createEndorsement(
            UUID skillId,
            UUID endorsedByUserId,
            SkillEndorsementRequestDTO dto
    );

    List<SkillEndorsementResponseDTO> getEndorsementsBySkill(
            UUID skillId
    );

    void deleteEndorsement(
            UUID endorsementId,
            UUID endorsedByUserId
    );
}
