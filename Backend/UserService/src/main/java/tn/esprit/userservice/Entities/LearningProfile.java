
package tn.esprit.userservice.Entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "learning_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LearningProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String dominantStyle;

    @Column(nullable = false, length = 100)
    private String dominantRhythm;

    @Column(nullable = false, length = 100)
    private String dominantMoment;

    @Column(nullable = false, length = 100)
    private String dominantMotivation;

    @Column(nullable = false, length = 150)
    private String persona;

    @Column(columnDefinition = "TEXT")
    private String advice;

    @Column(nullable = false)
    private LocalDateTime completedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(
            mappedBy = "learningProfile",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Builder.Default
    @OrderBy("questionNumber ASC")
    private List<LearningAnswer> answers = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (completedAt == null) {
            completedAt = LocalDateTime.now();
        }
    }
}
