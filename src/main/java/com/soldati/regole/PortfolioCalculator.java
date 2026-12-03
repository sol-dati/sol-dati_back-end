package com.soldati.regole;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.soldati.dto.output.ProjectDTO;

import lombok.NoArgsConstructor;

// raggruppamento per progetto, ordine dei tag, variazione, media, soglia
@NoArgsConstructor
public final class PortfolioCalculator {

    // ordine dei tag: release e sprint, poi il tag stesso
    private static final Comparator<ProjectDTO> PER_RELEASE = Comparator
            .comparing(ProjectDTO::getReleaseNumber, Comparator.nullsFirst(Comparator.naturalOrder()))
            .thenComparing(ProjectDTO::getSprintNumber, Comparator.nullsFirst(Comparator.naturalOrder()))
            .thenComparing(ProjectDTO::getTag);

    // in ogni lista i tag sono in ordine
    public static Map<String, List<ProjectDTO>> raggruppaPerProgetto(List<ProjectDTO> analizzati) {
        return analizzati.stream()
                .filter(p -> p.getCompliance() != null)
                .sorted(PER_RELEASE.reversed())
                .collect(Collectors.groupingBy(ProjectDTO::getProjectName, LinkedHashMap::new, Collectors.toList()));
    }

    // compliance dell'ultimo tag meno quella del precedente
    public static BigDecimal variazione(List<ProjectDTO> storia) {
        if (storia.size() < 2) {
            return null;
        }
        return storia.get(0).getCompliance().subtract(storia.get(1).getCompliance());
    }

    // sotto soglia solo se strettamente minore
    public static boolean sottoSoglia(BigDecimal compliance, BigDecimal soglia) {
        return compliance.compareTo(soglia) < 0;
    }

    // media con 4 decimali, come la compliance
    public static BigDecimal media(List<BigDecimal> valori) {
        if (valori.isEmpty()) {
            return null;
        }
        return valori.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(valori.size()), 4, RoundingMode.HALF_UP);
    }
    
    // compliance dell'ultimo tag meno quella del primo analizzato; null se i tag sono meno di due
    public static BigDecimal variazioneDalPrimo(List<ProjectDTO> storia) {
        if (storia.size() < 2) {
            return null;
        }
        return storia.get(0).getCompliance().subtract(storia.get(storia.size() - 1).getCompliance());
    }
}