package com.soldati.dto.output;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

//Messaggio serve sia per inviare sia per leggere
// i nomi inglesi devono coincidere con il JSON del fornitore; 
//i campi in più della risposta vengono ignorati
@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LlmChatDTO {

    private List<Scelta> choices;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Messaggio {
        private String role;
        private String content;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Scelta {
        private Messaggio message;
    }
}
