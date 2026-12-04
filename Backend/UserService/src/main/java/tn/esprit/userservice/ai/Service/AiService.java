package tn.esprit.userservice.ai.Service;

import tn.esprit.userservice.ai.dto.ChatResponse;
import tn.esprit.userservice.ai.dto.OllamaChatRequest;
import tn.esprit.userservice.ai.DTO.OllamaChatResponse;
import tn.esprit.userservice.ai.dto.OllamaMessage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
public class AiService {

    private final RestClient restClient;

    // Configuration du client HTTP
    public AiService(
            @Value("${ollama.base-url:http://localhost:11434}")
            String ollamaBaseUrl
    ) {
        this.restClient = RestClient.builder()
                .baseUrl(ollamaBaseUrl)
                .build();
    }

    // Envoyer une question à Ollama
    public ChatResponse askQuestion(String question) {

        // Préparer le message de l'utilisateur
        OllamaMessage userMessage = new OllamaMessage(
                "user",
                question
        );

        // Préparer la requête pour Ollama
        OllamaChatRequest ollamaRequest = new OllamaChatRequest(
                "llama3.2:3b",
                List.of(userMessage),
                false
        );

        try {

            // Envoyer la requête HTTP POST à Ollama
            OllamaChatResponse ollamaResponse = restClient.post()
                    .uri("/api/chat")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(ollamaRequest)
                    .retrieve()
                    .body(OllamaChatResponse.class);

            // Vérifier la réponse
            if (ollamaResponse == null || ollamaResponse.message() == null
                    || ollamaResponse.message().content() == null) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Ollama n'a pas retourné de réponse valide."
                );
            }

            // Récupérer la réponse de Llama
            String answer = ollamaResponse.message().content();

            // Retourner la réponse à notre API
            return new ChatResponse(question, answer);

        } catch (RestClientException exception) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Impossible de communiquer avec Ollama.",
                    exception
            );
        }
    }
}