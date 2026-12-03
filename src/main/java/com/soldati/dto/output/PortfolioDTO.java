package com.soldati.dto.output;

import java.math.BigDecimal;
import java.util.List;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

// risposta GET /portfolio
@Getter
@Setter
@Builder
public class PortfolioDTO {

    private int numeroProgetti;
    private BigDecimal complianceMedia;
    private long sottoSoglia;
    private long daAnalizzare;
    private BigDecimal soglia;
    private List<PortfolioProgettoDTO> progetti;
}