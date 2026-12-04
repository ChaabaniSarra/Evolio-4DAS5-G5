
package tn.esprit.userservice.Dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record LearningQuizRequestDTO(

        @NotNull(message = "Les réponses sont obligatoires")
        @Size(min = 8, max = 8,
                message = "Le quiz doit contenir exactement 8 réponses")
        List<@Valid LearningAnswerRequestDTO> answers

) {}
