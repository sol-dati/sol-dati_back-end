package com.soldati.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.soldati.service.interfaces.PortfolioService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/portfolio")
public class PortfolioController {

    private final PortfolioService portfolioService;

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
}