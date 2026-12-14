package com.soldati.service.interfaces;

import com.soldati.dto.input.ChatRichiestaReq;
import com.soldati.dto.output.ChatRispostaDTO;

public interface ChatService {

    // risponde alla domanda usando i dati del portfolio (e del progetto, se indicato)
    ChatRispostaDTO rispondi(ChatRichiestaReq richiesta);
}
