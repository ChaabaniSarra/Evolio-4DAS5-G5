
package tn.esprit.userservice.Dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LearningAnswerRequestDTO(

        @NotNull(message = "Le numéro de question est obligatoire")
        @Min(value = 1, message = "Le numéro minimum est 1")
        @Max(value = 8, message = "Le numéro maximum est 8")
        Integer questionNumber,

        @NotBlank(message = "Le code de réponse est obligatoire")
        @Size(max = 10)
        String answerCode

) {}
