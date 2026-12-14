package com.soldati.client;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.soldati.dto.output.LlmChatDTO;
import com.soldati.exception.SoldatiException;

// chiamata al modello linguistico con l'API "stile OpenAI"
@Component
public class LlmClient {

    private final RestClient restClient;
    private final String apiKey;
    private final String modello;

    public LlmClient(@Value("${llm.url}") String url,
                     @Value("${llm.api-key:}") String apiKey,
                     @Value("${llm.model}") String modello,
                     @Value("${llm.timeout-secondi:180}") long timeoutSecondi) {

        SimpleClientHttpRequestFactory timeout = new SimpleClientHttpRequestFactory();
        timeout.setConnectTimeout(Duration.ofSeconds(10));
        timeout.setReadTimeout(Duration.ofSeconds(timeoutSecondi));

        this.restClient = RestClient.builder().baseUrl(url).requestFactory(timeout).build();
        this.apiKey = apiKey;
        this.modello = modello;
    }

    // invia la conversazione e restituisce il testo della risposta
    public String chiedi(List<LlmChatDTO.Messaggio> messaggi) {

        if (apiKey == null || apiKey.isBlank()) {
            throw new SoldatiException("Chatbot non configurato: manca LLM_API_KEY");
        }

        LlmChatDTO risposta = restClient.post()
                .uri("/chat/completions")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("model", modello, "messages", messaggi, "temperature", 0.2))
                .retrieve()
                .body(LlmChatDTO.class);

        if (risposta == null || risposta.getChoices() == null || risposta.getChoices().isEmpty()) {
            throw new SoldatiException("Risposta vuota dal modello");
        }
        return risposta.getChoices().get(0).getMessage().getContent();
    }
}
