
package tn.esprit.userservice.Repositories;

import tn.esprit.userservice.Entities.LearningAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LearningAnswerRepository
        extends JpaRepository<LearningAnswer, UUID> {

    List<LearningAnswer> findByLearningProfileIdOrderByQuestionNumberAsc(
            UUID learningProfileId
    );
}
