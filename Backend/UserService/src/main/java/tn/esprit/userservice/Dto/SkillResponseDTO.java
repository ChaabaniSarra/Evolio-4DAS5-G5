
package tn.esprit.userservice.Dto;

import java.util.UUID;

public record SkillResponseDTO(
        UUID id,
        String name,
        Integer level,
        UUID userId
) {}
