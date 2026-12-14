package com.soldati.dto.input;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// un messaggio scambiato nella chat
@Getter
@Setter
@NoArgsConstructor
public class ChatMessaggioReq {
    private String ruolo;
    private String testo;
}
