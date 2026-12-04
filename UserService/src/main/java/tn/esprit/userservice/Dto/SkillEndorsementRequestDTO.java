
package tn.esprit.userservice.Dto;

import jakarta.validation.constraints.Size;

public record SkillEndorsementRequestDTO(

        @Size(max = 500, message = "Le commentaire ne doit pas dépasser 500 caractères")
        String comment

) {}
