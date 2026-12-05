
package tn.esprit.userservice.Dto;

import tn.esprit.userservice.Entities.Enums.LearningDimension;

public record LearningAnswerResponseDTO(

        Integer questionNumber,
        LearningDimension dimension,
        String answerCode,
        String answerLabel

) {}
