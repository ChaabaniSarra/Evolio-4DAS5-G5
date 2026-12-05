
package tn.esprit.userservice.Dto;

import java.time.LocalDate;
import java.util.UUID;

public record CertificateResponseDTO(

        UUID id,
        String name,
        String issuingOrganization,
        LocalDate issueDate,
        LocalDate expirationDate,
        String credentialUrl,
        UUID userId

) {}
