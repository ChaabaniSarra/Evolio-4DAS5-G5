
package tn.esprit.userservice.Dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SkillRequestDTO(

        @NotBlank(message = "Le nom de la compétence est obligatoire")
        @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
        String name,

        @NotNull(message = "Le niveau est obligatoire")
        @Min(value = 1, message = "Le niveau minimum est 1")
        @Max(value = 5, message = "Le niveau maximum est 5")
        Integer level

) {}
