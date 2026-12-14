package com.soldati.dto.input;

import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// domanda dell'utente
@Getter
@Setter
@NoArgsConstructor
public class ChatRichiestaReq {
    private String domanda;
    private String progetto;
    
    //storia: ultimi messaggi, perché il modello non ricorda nulla tra una chiamata e l'altra
    private List<ChatMessaggioReq> storia;
}
