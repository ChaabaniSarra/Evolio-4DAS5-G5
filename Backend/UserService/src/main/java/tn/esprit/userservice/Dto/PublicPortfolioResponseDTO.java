
package tn.esprit.userservice.Dto;

import java.util.UUID;

public record PublicPortfolioResponseDTO(

        UUID id,
        String title,
        String about,
        String publicSlug,
        Boolean showProfile,
        Boolean showSkills,
        Boolean showCertificates,
        UUID userId

) {}
