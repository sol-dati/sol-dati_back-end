package com.soldati.service.impl;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soldati.dto.output.PortfolioDTO;
import com.soldati.dto.output.PortfolioProgettoDTO;
import com.soldati.enums.StatoAnalisi;
import com.soldati.mapper.PortfolioMapper;
import com.soldati.regole.PortfolioCalculator;
import com.soldati.repository.ProjectRepo;
import com.soldati.service.interfaces.PortfolioService;
import com.soldati.service.interfaces.ProjectService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PortfolioImpl implements PortfolioService {

    private final ProjectService projectService;
    private final ProjectRepo projectRepo;

    @Value("${portfolio.soglia.compliance}")
    private BigDecimal soglia;

    @Override
    @Transactional(readOnly = true)
    public PortfolioDTO portfolio() {

        List<PortfolioProgettoDTO> progetti = PortfolioCalculator.raggruppaPerProgetto(projectService.findAnalizzati())
                .values().stream()
                .map(storia -> PortfolioMapper.buildPortfolioProgettoDTO(storia, soglia))
                .sorted(Comparator.comparing(PortfolioProgettoDTO::getProjectName, String.CASE_INSENSITIVE_ORDER))
                .toList();

        long daAnalizzare = projectRepo.countByStato_Id(StatoAnalisi.DA_ANALIZZARE.getIdStato());

        return PortfolioMapper.buildPortfolioDTO(progetti, daAnalizzare, soglia);
    }
}