package com.soldati.models;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

// catalogo unico dei KPI (ex kpi_compliance + ex kpi_others)
@Getter
@Setter
@Entity
@Table(name = "kpi")
public class Kpi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "key_kpi", length = 200, unique = true)
    private String keyKpi;

    @Column(name = "kpi_name", length = 200, nullable = false)
    private String kpiName;

    @Column(name = "iso_code", nullable = false)
    private String isoCode;

    @Column(name = "type_kpi_cod", length = 2)
    private String typeKpiCod;

    @Column(name = "target_min", precision = 10, scale = 2)
    private BigDecimal targetMin;

    @Column(name = "target_max", precision = 10, scale = 2)
    private BigDecimal targetMax;

    // il KPI fa parte del piano qualità
    @Column(name = "piano_qualita", nullable = false)
    private Boolean pianoQualita;

    // il KPI concorre al calcolo della compliance
    @Column(name = "calc_compliance", nullable = false)
    private Boolean calcCompliance;

    @Column(name = "severity", length = 20)
    private String severity;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
}