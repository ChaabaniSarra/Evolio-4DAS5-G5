package tn.esprit.userservice.ai.dto;

import jakarta.validation.constraints.NotBlank;

public record ChatRequest(

        @NotBlank(message = "La question ne doit pas être vide")
        String question

) {
}