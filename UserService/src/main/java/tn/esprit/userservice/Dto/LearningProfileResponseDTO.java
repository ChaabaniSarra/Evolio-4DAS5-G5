
package tn.esprit.userservice.Dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record LearningProfileResponseDTO(

        UUID id,
        UUID userId,

        String dominantStyle,
        String dominantRhythm,
        String dominantMoment,
        String dominantMotivation,

        String persona,
        String advice,

        LocalDateTime completedAt,

        List<LearningAnswerResponseDTO> answers

) {}
