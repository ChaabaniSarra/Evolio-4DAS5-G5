
package tn.esprit.userservice.Service;

import tn.esprit.userservice.Dto.LearningProfileResponseDTO;
import tn.esprit.userservice.Dto.LearningQuizRequestDTO;

import java.util.List;
import java.util.UUID;

public interface LearningProfileService {

    LearningProfileResponseDTO submitQuiz(
            UUID userId,
            LearningQuizRequestDTO quizDTO
    );

    LearningProfileResponseDTO getLatestProfile(UUID userId);

    List<LearningProfileResponseDTO> getProfileHistory(UUID userId);
}
