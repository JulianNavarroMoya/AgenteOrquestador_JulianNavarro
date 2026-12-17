package org.example.chat;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;

import java.time.Duration;

/**
 * Devuelve un {@link ChatModel} según el proveedor elegido.
 * El resto de la aplicación solo conoce la interfaz ChatModel, no el proveedor concreto.
 */
public class ModeloChatFactory {

    public enum Proveedor {
        OLLAMA,
        GROQ
    }

    private static final String OLLAMA_URL = "http://localhost:11434";
    private static final String OLLAMA_MODELO = "llama3.1:8b";

    private static final String GROQ_URL = "https://api.groq.com/openai/v1";
    private static final String GROQ_MODELO = "llama-3.1-8b-instant";

    // Un modelo local en CPU puede tardar bastante en responder: por defecto el cliente corta antes
    private static final Duration TIMEOUT = Duration.ofMinutes(5);

    private ModeloChatFactory() {}

    public static ChatModel crear(Proveedor proveedor) {
        return switch (proveedor) {
            case OLLAMA -> OllamaChatModel.builder()
                    .baseUrl(OLLAMA_URL)
                    .modelName(OLLAMA_MODELO)
                    .timeout(TIMEOUT)
                    .build();

            case GROQ -> {
                String apiKey = System.getenv("GROQ_API_KEY");
                if (apiKey == null || apiKey.isBlank()) {
                    throw new IllegalStateException("Falta la variable de entorno GROQ_API_KEY");
                }
                yield OpenAiChatModel.builder()
                        .apiKey(apiKey)
                        .baseUrl(GROQ_URL)
                        .modelName(GROQ_MODELO)
                        .timeout(TIMEOUT)
                        .build();
            }
        };
    }
}
