package com.soldati.mapper;

import java.math.BigDecimal;
import java.util.List;

import com.soldati.dto.output.PortfolioDTO;
import com.soldati.dto.output.PortfolioProgettoDTO;
import com.soldati.dto.output.ProjectDTO;
import com.soldati.regole.PortfolioCalculator;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public final class PortfolioMapper {

    //dati del tag più recente
    public static PortfolioProgettoDTO buildPortfolioProgettoDTO(List<ProjectDTO> storia, BigDecimal soglia) {
        ProjectDTO ultimo = storia.get(0);
        return PortfolioProgettoDTO.builder()
                .projectName(ultimo.getProjectName())
                .ultimoTagId(ultimo.getId())
                .ultimoTag(ultimo.getTag())
                .dataUltimaAnalisi(ultimo.getDataUltimaAnalisi())
                .compliance(ultimo.getCompliance())
                .variazione(PortfolioCalculator.variazione(storia))
                .sottoSoglia(PortfolioCalculator.sottoSoglia(ultimo.getCompliance(), soglia))
                .tagAnalizzati(storia.size())
                .storia(storia)
                .variazioneDalPrimo(PortfolioCalculator.variazioneDalPrimo(storia))
                .build();
    }

    //numeri di sintesi calcolati sui progetti già costruiti
    public static PortfolioDTO buildPortfolioDTO(List<PortfolioProgettoDTO> progetti, long daAnalizzare, BigDecimal soglia) {
        return PortfolioDTO.builder()
                .numeroProgetti(progetti.size())
                .complianceMedia(PortfolioCalculator.media(progetti.stream().map(PortfolioProgettoDTO::getCompliance).toList()))
                .sottoSoglia(progetti.stream().filter(PortfolioProgettoDTO::isSottoSoglia).count())
                .daAnalizzare(daAnalizzare)
                .soglia(soglia)
                .progetti(progetti)
                .build();
    }
}