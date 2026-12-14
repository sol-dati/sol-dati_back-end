package com.soldati.dto.output;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

// risposta del chatbot
@Getter
@Setter
@Builder
public class ChatRispostaDTO {
    private String risposta;
}
