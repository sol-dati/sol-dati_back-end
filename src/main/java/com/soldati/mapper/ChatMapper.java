package com.soldati.mapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import com.soldati.dto.input.ChatMessaggioReq;
import com.soldati.dto.output.ChatRispostaDTO;
import com.soldati.dto.output.IssueKpiDTO;
import com.soldati.dto.output.LlmChatDTO;
import com.soldati.dto.output.PortfolioDTO;
import com.soldati.dto.output.PortfolioProgettoDTO;
import com.soldati.dto.output.ProjectDTO;

// dati di SOL-DATI -> contesto testuale per il modello, e conversazione nel formato "stile OpenAI"
// principio: Java calcola (classifiche, verdetti, differenze, conteggi), il modello racconta;
// ogni progetto è UNA riga completa da sola (nome, verdetto, numeri): niente colonne da allineare,
// testo corto e solo quello che serve alla domanda: il tempo di risposta di un modello locale cresce con la lunghezza
// (con un progetto in discussione l'elenco degli altri non si manda; KPI limitati ai più gravi)
public final class ChatMapper {

    private static final int MAX_STORIA = 4;
    private static final int MAX_TAG = 5;
    private static final int MAX_KPI = 10;

    private static final String ISTRUZIONI = """
            Sei l'assistente di SOL-DATI, l'applicazione che misura la qualità del codice dei progetti \
            con SonarQube e con il piano qualità basato sulla ISO 25010.

            REGOLE
            - Rispondi in italiano, in modo breve e concreto; usa un elenco solo se aiuta.
            - Usa SOLO i dati del CONTESTO. Se non bastano, dillo chiaramente: non inventare numeri.
            - Classifiche, verdetti e differenze sono già calcolati nel CONTESTO: riportali così come sono, \
            senza rifare calcoli e senza riordinare.
            - Non contraddire mai un verdetto "SOTTO SOGLIA" / "sopra soglia" scritto nel CONTESTO.
            - I nomi dei progetti sono quelli del CONTESTO; se l'utente ne nomina uno che non c'è, \
            dillo e suggerisci il più simile, senza usarne i dati.
            - A saluti e ringraziamenti rispondi con una frase breve e cordiale, senza dati.
            - Se un dato non è nel CONTESTO, dillo in una frase e non sostituirlo con elenchi o consigli generici.

            GLOSSARIO
            - Compliance: media, sulle 8 categorie ISO 25010, della quota di KPI del piano qualità entro soglia.
            - SOTTO SOGLIA (critico): compliance più bassa della soglia del portfolio.
            - Punti: differenza di compliance in punti percentuali.
            - Tag analizzati: tag del progetto con almeno un'analisi; i tag non ancora analizzati non sono contati.
            - Da analizzare: progetti con tag non ancora analizzati; non c'entra con la soglia.
            - KPI che non pesa sulla compliance: fuori soglia, ma escluso dal calcolo della compliance.
            """;

    private ChatMapper() {
    }

    // sintesi del portfolio: numeri generali e classifiche già pronte;
    // conElenco = false quando la domanda riguarda un progetto: la riga di ogni altro progetto non serve e rallenta
    public static String contestoPortfolio(PortfolioDTO portfolio, boolean conElenco) {

        BigDecimal soglia = portfolio.getSoglia();
        List<PortfolioProgettoDTO> perCriticita = portfolio.getProgetti().stream()
                .sorted(Comparator.comparing(PortfolioProgettoDTO::getCompliance, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();

        StringBuilder sb = new StringBuilder("## PORTFOLIO\n")
                .append("- soglia di compliance: ").append(pct(soglia)).append('\n')
                .append("- progetti analizzati: ").append(portfolio.getNumeroProgetti())
                .append(" · sotto soglia: ").append(portfolio.getSottoSoglia())
                .append(" · progetti con tag da analizzare: ").append(portfolio.getDaAnalizzare()).append('\n')
                .append("- compliance media: ").append(pct(portfolio.getComplianceMedia())).append('\n')
                .append("- sotto soglia, dal più critico: ")
                .append(elenco(perCriticita.stream().filter(PortfolioProgettoDTO::isSottoSoglia)
                        .map(p -> p.getProjectName() + " " + pct(p.getCompliance())).toList())).append('\n')
                .append("- peggiorati rispetto al tag precedente, dal calo maggiore: ")
                .append(variati(perCriticita, v -> v.signum() < 0, Comparator.naturalOrder())).append('\n')
                .append("- migliorati rispetto al tag precedente, dal miglioramento maggiore: ")
                .append(variati(perCriticita, v -> v.signum() > 0, Comparator.reverseOrder())).append('\n');

        if (!conElenco) {
            return sb.toString();
        }
        sb.append("\n## PROGETTI, dal più critico (la posizione è la classifica di criticità)\n");
        for (int i = 0; i < perCriticita.size(); i++) {
            sb.append(schedaProgetto(perCriticita.get(i), i + 1));
        }
        return sb.toString();
    }

    // dettaglio di un progetto: numero di tag, andamento, categorie ISO dell'ultimo tag, KPI fuori soglia divisi per peso
    public static String contestoProgetto(PortfolioProgettoDTO p, BigDecimal soglia,
                                          Map<Long, Map<String, BigDecimal>> quote, List<IssueKpiDTO> fuori) {

        List<ProjectDTO> storia = p.getStoria();
        Map<String, BigDecimal> ultimo = storia.isEmpty() ? Map.of() : quote.getOrDefault(storia.get(0).getId(), Map.of());
        Map<String, BigDecimal> precedente = storia.size() < 2 ? Map.of() : quote.getOrDefault(storia.get(1).getId(), Map.of());

        StringBuilder sb = new StringBuilder("\n## DETTAGLIO DI ").append(p.getProjectName()).append('\n')
                .append("- stato: ").append(stato(p.isSottoSoglia(), p.getCompliance(), soglia)).append('\n')
                .append("- tag analizzati: ").append(p.getTagAnalizzati())
                .append(" · ultimo tag: ").append(p.getUltimoTag()).append('\n')
                .append("- compliance per tag, dal più recente")
                .append(storia.size() > MAX_TAG ? " (ultimi " + MAX_TAG + ")" : "").append(": ")
                .append(elenco(storia.stream().limit(MAX_TAG).map(t -> t.getTag() + " " + pct(t.getCompliance())).toList()))
                .append('\n')
                .append("- categorie ISO nel tag ").append(p.getUltimoTag()).append(", dalla più critica:\n");

        ultimo.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.nullsFirst(Comparator.naturalOrder())))
                .forEach(e -> sb.append("  - ").append(e.getKey()).append(": ").append(pct(e.getValue()))
                        .append(soglia != null && e.getValue() != null && e.getValue().compareTo(soglia) < 0 ? " → SOTTO SOGLIA" : " → sopra soglia")
                        .append(differenza(e.getValue(), precedente.get(e.getKey()))).append('\n'));
        if (ultimo.isEmpty()) {
            sb.append("  - dati non disponibili\n");
        }

        sb.append("- KPI fuori soglia che pesano sulla compliance, dal più grave:\n")
          .append(righeKpi(fuori, IssueKpiDTO::isCalcCompliance))
          .append("- KPI fuori soglia che NON pesano sulla compliance:\n")
          .append(righeKpi(fuori, k -> !k.isCalcCompliance()));
        return sb.toString();
    }

    // istruzioni + contesto, ultimi messaggi della chat, nuova domanda
    public static List<LlmChatDTO.Messaggio> messaggi(String contesto, List<ChatMessaggioReq> storia, String domanda) {

        List<LlmChatDTO.Messaggio> messaggi = new ArrayList<>();
        messaggi.add(new LlmChatDTO.Messaggio("system", ISTRUZIONI + "\nCONTESTO\n" + contesto));

        if (storia != null) {
            storia.stream()
                  .skip(Math.max(0, storia.size() - MAX_STORIA))
                  .forEach(m -> messaggi.add(new LlmChatDTO.Messaggio(ruolo(m.getRuolo()), m.getTesto())));
        }
        messaggi.add(new LlmChatDTO.Messaggio("user", domanda.trim()));
        return messaggi;
    }

    public static ChatRispostaDTO buildRisposta(String testo) {
        return ChatRispostaDTO.builder().risposta(testo).build();
    }

    // una riga per progetto, completa da sola: nome, verdetto e numeri insieme
    private static String schedaProgetto(PortfolioProgettoDTO p, int posizione) {
        return posizione + ". " + p.getProjectName() + ": "
                + (p.isSottoSoglia() ? "SOTTO SOGLIA" : "sopra soglia")
                + ", compliance " + pct(p.getCompliance())
                + ", ultimo tag " + p.getUltimoTag()
                + ", tag analizzati " + p.getTagAnalizzati()
                + ", " + punti(p.getVariazione()) + " sul precedente"
                + ", " + punti(p.getVariazioneDalPrimo()) + " sul primo\n";
    }

    // progetti con variazione che rispetta il filtro, ordinati per entità della variazione
    private static String variati(List<PortfolioProgettoDTO> progetti, Predicate<BigDecimal> filtro, Comparator<BigDecimal> ordine) {
        return elenco(progetti.stream()
                .filter(p -> p.getVariazione() != null && filtro.test(p.getVariazione()))
                .sorted(Comparator.comparing(PortfolioProgettoDTO::getVariazione, ordine))
                .map(p -> p.getProjectName() + " " + punti(p.getVariazione()))
                .toList());
    }

    // l'ordine (severità, poi chi pesa) arriva già dal backend: qui si divide e si tengono solo i più gravi
    private static String righeKpi(List<IssueKpiDTO> kpi, Predicate<IssueKpiDTO> filtro) {
        List<IssueKpiDTO> scelti = kpi.stream().filter(filtro).toList();
        if (scelti.isEmpty()) {
            return "  - nessuno\n";
        }
        StringBuilder sb = new StringBuilder();
        scelti.stream().limit(MAX_KPI)
              .forEach(k -> sb.append("  - ").append(k.getNome()).append(" (").append(k.getIsoDescrizione())
                      .append("): valore ").append(k.getValore())
                      .append(", soglia ").append(soglia(k.getSogliaMin(), k.getSogliaMax()))
                      .append(", ").append(k.getSeverita() != null ? k.getSeverita() : "metrica").append('\n'));
        if (scelti.size() > MAX_KPI) {
            sb.append("  - e altri ").append(scelti.size() - MAX_KPI).append(" meno gravi (elenco completo nella pagina del progetto)\n");
        }
        return sb.toString();
    }

    // verdetto in parole: il modello non deve confrontare da solo i numeri
    private static String stato(boolean sottoSoglia, BigDecimal compliance, BigDecimal soglia) {
        return (sottoSoglia ? "SOTTO SOGLIA" : "sopra soglia")
                + " (compliance " + pct(compliance) + ", soglia " + pct(soglia) + ")";
    }

    private static String differenza(BigDecimal attuale, BigDecimal precedente) {
        return attuale == null || precedente == null ? "" : " (" + punti(attuale.subtract(precedente)) + " rispetto al tag precedente)";
    }

    private static String elenco(List<String> voci) {
        return voci.isEmpty() ? "nessuno" : String.join(", ", voci);
    }

    // dal browser accettiamo solo "user" e "assistant": un "system" finto potrebbe cambiare le istruzioni
    private static String ruolo(String ruolo) {
        return "assistant".equals(ruolo) ? "assistant" : "user";
    }

    // 0.5833 -> "58%" (per difetto, come la pipe del frontend)
    private static String pct(BigDecimal v) {
        return v == null ? "n.d." : v.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.FLOOR) + "%";
    }

    // 0.05 -> "+5 punti"; null -> "nessun confronto"
    private static String punti(BigDecimal v) {
        if (v == null) {
            return "nessun confronto";
        }
        int n = v.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).intValue();
        return (n > 0 ? "+" : "") + n + " punti";
    }

    private static String soglia(BigDecimal min, BigDecimal max) {
        if (min != null && max != null) {
            return min.compareTo(max) == 0 ? "= " + min : min + " – " + max;
        }
        if (min != null) {
            return "≥ " + min;
        }
        return max != null ? "≤ " + max : "non definita";
    }
}