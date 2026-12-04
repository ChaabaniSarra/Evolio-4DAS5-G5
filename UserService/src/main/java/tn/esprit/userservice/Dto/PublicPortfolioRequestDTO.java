
package tn.esprit.userservice.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PublicPortfolioRequestDTO(

        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 150)
        String title,

        String about,

        @NotBlank(message = "L'identifiant public est obligatoire")
        @Size(max = 100)
        String publicSlug,

        @NotNull(message = "Le choix d'affichage du profil est obligatoire")
        Boolean showProfile,

        @NotNull(message = "Le choix d'affichage des compétences est obligatoire")
        Boolean showSkills,

        @NotNull(message = "Le choix d'affichage des certificats est obligatoire")
        Boolean showCertificates

) {}
