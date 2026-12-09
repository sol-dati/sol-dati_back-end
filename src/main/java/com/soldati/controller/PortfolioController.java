package com.soldati.controller;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.soldati.service.interfaces.ComplianceService;
import com.soldati.service.interfaces.PortfolioService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/portfolio")
public class PortfolioController {

    private final PortfolioService portfolioService;
    private final ComplianceService complianceService;

    // numeri di sintesi e un progetto per riga con la storia dei tag analizzati
    @GetMapping
    public ResponseEntity<Object> portfolio() {
        Object r;
        HttpStatus status = HttpStatus.OK;
        try {
            r = portfolioService.portfolio();
        } catch (Exception e) {
            log.error("Errore", e);
            r = e.getMessage();
            status = HttpStatus.BAD_REQUEST;
        }
        return ResponseEntity.status(status).body(r);
    }

    @GetMapping("/{nome}/iso")
    public ResponseEntity<Map<Long, Map<String, BigDecimal>>> quoteIso(@PathVariable String nome) {
        try {
            return ResponseEntity.status(HttpStatus.OK).body(complianceService.quoteIsoPerTag(nome));
        } catch (Exception e) {
            log.error("Errore quote ISO per il progetto {}", nome, e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}