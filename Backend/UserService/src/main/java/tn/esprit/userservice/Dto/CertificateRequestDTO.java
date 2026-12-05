
package tn.esprit.userservice.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CertificateRequestDTO(

        @NotBlank(message = "Le nom du certificat est obligatoire")
        @Size(max = 150)
        String name,

        @NotBlank(message = "L'organisme est obligatoire")
        @Size(max = 150)
        String issuingOrganization,

        @NotNull(message = "La date d'obtention est obligatoire")
        LocalDate issueDate,

        LocalDate expirationDate,

        @Size(max = 500)
        String credentialUrl

) {}
