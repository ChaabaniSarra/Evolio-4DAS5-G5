
package tn.esprit.userservice.Entities;

import jakarta.persistence.*;
import lombok.*;

import tn.esprit.userservice.Entities.Enums.LearningDimension;

import java.util.UUID;

@Entity
@Table(name = "learning_answers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LearningAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private Integer questionNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private LearningDimension dimension;

    @Column(nullable = false, length = 10)
    private String answerCode;

    @Column(nullable = false, length = 255)
    private String answerLabel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "learning_profile_id", nullable = false)
    private tn.esprit.userservice.Entities.LearningProfile learningProfile ;

}
