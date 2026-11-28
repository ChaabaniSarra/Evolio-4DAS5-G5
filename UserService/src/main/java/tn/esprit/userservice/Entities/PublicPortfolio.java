
package tn.esprit.userservice.Entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "public_portfolios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PublicPortfolio {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank(message = "Le titre du portfolio est obligatoire")
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String about;

    @NotBlank(message = "L'identifiant public est obligatoire")
    @Column(nullable = false, unique = true)
    private String publicSlug;

    @Column(nullable = false)
    private Boolean showProfile;

    @Column(nullable = false)
    private Boolean showSkills;

    @Column(nullable = false)
    private Boolean showCertificates;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;
}
