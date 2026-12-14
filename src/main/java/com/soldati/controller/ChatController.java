package com.soldati.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.soldati.dto.input.ChatRichiestaReq;
import com.soldati.dto.output.ChatRispostaDTO;
import com.soldati.service.interfaces.ChatService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

// POST /chat: nel log solo il messaggio d'errore, mai la domanda o la chiave
@Slf4j
@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping
    public ResponseEntity<ChatRispostaDTO> chiedi(@RequestBody ChatRichiestaReq richiesta) {
        try {
            return ResponseEntity.status(HttpStatus.OK).body(chatService.rispondi(richiesta));
        } catch (Exception e) {
            log.error("Errore chatbot: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}
