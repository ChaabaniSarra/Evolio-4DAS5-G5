package tn.esprit.userservice.ai.dto;

import java.util.List;

public record OllamaChatRequest(

        String model,
        List<tn.esprit.userservice.ai.dto.OllamaMessage> messages,
        boolean stream

) {
}