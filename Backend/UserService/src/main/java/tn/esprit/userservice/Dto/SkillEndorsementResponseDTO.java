
package tn.esprit.userservice.Dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record SkillEndorsementResponseDTO(

        UUID id,
        UUID skillId,
        String skillName,
        UUID endorsedByUserId,
        String comment,
        LocalDateTime createdAt

) {}
