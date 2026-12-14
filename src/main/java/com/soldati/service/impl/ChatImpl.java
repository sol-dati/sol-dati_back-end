package com.soldati.service.impl;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.soldati.client.LlmClient;
import com.soldati.dto.input.ChatMessaggioReq;
import com.soldati.dto.input.ChatRichiestaReq;
import com.soldati.dto.output.ChatRispostaDTO;
import com.soldati.dto.output.PortfolioDTO;
import com.soldati.dto.output.PortfolioProgettoDTO;
import com.soldati.exception.SoldatiException;
import com.soldati.mapper.ChatMapper;
import com.soldati.service.interfaces.ChatService;
import com.soldati.service.interfaces.ComplianceService;
import com.soldati.service.interfaces.DashboardService;
import com.soldati.service.interfaces.PortfolioService;

import lombok.RequiredArgsConstructor;

// chatbot: nessun calcolo nuovo, il contesto viene dai servizi esistenti (portfolio, griglia ISO, fuori soglia)
// progetto del dettaglio: quello citato nella domanda, altrimenti nei messaggi precedenti (dal più recente),
// altrimenti quello aperto nella pagina; così "e i suoi KPI?" sa di quale progetto si parla
@Service
@RequiredArgsConstructor
public class ChatImpl implements ChatService {

    private static final int PAROLA_MINIMA = 4;

    private final PortfolioService portfolioService;
    private final ComplianceService complianceService;
    private final DashboardService dashboardService;
    private final LlmClient llmClient;

    @Override
    public ChatRispostaDTO rispondi(ChatRichiestaReq richiesta) {

        if (richiesta.getDomanda() == null || richiesta.getDomanda().isBlank()) {
            throw new SoldatiException("Domanda vuota");
        }

        PortfolioDTO portfolio = portfolioService.portfolio();
        Optional<PortfolioProgettoDTO> progetto = progettoDiRiferimento(portfolio, richiesta);

        // con un progetto in discussione: numeri generali + suo dettaglio; altrimenti: numeri generali + elenco progetti
        String contesto = ChatMapper.contestoPortfolio(portfolio, progetto.isEmpty())
                + progetto.map(p -> ChatMapper.contestoProgetto(p, portfolio.getSoglia(),
                                complianceService.quoteIsoPerTag(p.getProjectName()),
                                dashboardService.kpiFuoriSoglia(p.getUltimoTagId())))
                        .orElse("");

        String testo = llmClient.chiedi(ChatMapper.messaggi(contesto, richiesta.getStoria(), richiesta.getDomanda()));
        return ChatMapper.buildRisposta(testo);
    }

    // domanda -> messaggi precedenti dal più recente -> pagina aperta
    private Optional<PortfolioProgettoDTO> progettoDiRiferimento(PortfolioDTO portfolio, ChatRichiestaReq richiesta) {

        List<PortfolioProgettoDTO> progetti = portfolio.getProgetti();

        Optional<PortfolioProgettoDTO> trovato = citato(progetti, richiesta.getDomanda());
        List<ChatMessaggioReq> storia = richiesta.getStoria() == null ? List.of() : richiesta.getStoria();
        for (int i = storia.size() - 1; i >= 0 && trovato.isEmpty(); i--) {
            trovato = citato(progetti, storia.get(i).getTesto());
        }
        if (trovato.isPresent() || richiesta.getProgetto() == null || richiesta.getProgetto().isBlank()) {
            return trovato;
        }
        String aperto = normalizza(richiesta.getProgetto());
        return progetti.stream().filter(p -> normalizza(p.getProjectName()).equals(aperto)).findFirst();
    }

    // nome completo citato; se manca, una parola che identifica UN solo progetto ("agrivalor" -> agrivalor_backend)
    private Optional<PortfolioProgettoDTO> citato(List<PortfolioProgettoDTO> progetti, String testo) {
        return primoCitato(progetti, testo).or(() -> citatoInParte(progetti, testo));
    }

    // il progetto citato per primo nel testo ("inizia da bdl, poi minw_vecchio" -> bdl);
    // a parità di posizione vince il nome più lungo (python-app-vulnerable batte un eventuale python-app)
    private Optional<PortfolioProgettoDTO> primoCitato(List<PortfolioProgettoDTO> progetti, String testo) {
        if (testo == null || testo.isBlank()) {
            return Optional.empty();
        }
        String t = normalizza(testo);
        return progetti.stream()
                .filter(p -> t.contains(normalizza(p.getProjectName())))
                .min(Comparator.comparingInt((PortfolioProgettoDTO p) -> t.indexOf(normalizza(p.getProjectName())))
                        .thenComparing(Comparator.comparingInt((PortfolioProgettoDTO p) -> p.getProjectName().length()).reversed()));
    }

    // parole di almeno 4 lettere che compaiono nel nome di un solo progetto; se una parola vale per più progetti
    // ("minw": minw_nuovo e minw_vecchio) è ambigua e viene ignorata, meglio nessun dettaglio che quello sbagliato
    private Optional<PortfolioProgettoDTO> citatoInParte(List<PortfolioProgettoDTO> progetti, String testo) {
        if (testo == null || testo.isBlank()) {
            return Optional.empty();
        }
        for (String parola : testo.toLowerCase(Locale.ROOT).split("[^a-z0-9]+")) {
            if (parola.length() < PAROLA_MINIMA) {
                continue;
            }
            List<PortfolioProgettoDTO> candidati = progetti.stream()
                    .filter(p -> normalizza(p.getProjectName()).contains(parola))
                    .toList();
            if (candidati.size() == 1) {
                return Optional.of(candidati.get(0));
            }
        }
        return Optional.empty();
    }

    // "Agrivalor-Backend", "agrivalor backend" e "agrivalor_backend" diventano tutti "agrivalorbackend"
    private String normalizza(String testo) {
        return testo.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }
}