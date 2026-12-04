
package tn.esprit.userservice.Service;

import tn.esprit.userservice.Dto.SkillRequestDTO;
import tn.esprit.userservice.Dto.SkillResponseDTO;

import java.util.List;
import java.util.UUID;

public interface SkillService {

    SkillResponseDTO addSkill(UUID userId, SkillRequestDTO skillDTO);

    List<SkillResponseDTO> getSkillsByUser(UUID userId);

    SkillResponseDTO updateSkill(UUID skillId, SkillRequestDTO skillDTO);

    void deleteSkill(UUID skillId);
}
