package com.soldati.dto.output;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

// un progetto del portfolio
@Getter
@Setter
@Builder
public class PortfolioProgettoDTO {

    private String projectName;
    private Long ultimoTagId;
    private String ultimoTag;
    private LocalDateTime dataUltimaAnalisi;
    private BigDecimal compliance;
    private BigDecimal variazione;
    private boolean sottoSoglia;
    private int tagAnalizzati;
    private List<ProjectDTO> storia;
    private BigDecimal variazioneDalPrimo;
}