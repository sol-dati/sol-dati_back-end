package com.soldati.mapper;

import com.soldati.dto.output.KpiConfigDTO;
import com.soldati.models.Kpi;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public final class KpiConfigMapper {

    public static KpiConfigDTO buildKpiConfigDTO(Kpi k) {
        String severita = k.getSeverity();
        return KpiConfigDTO.builder()
                .chiave(k.getKeyKpi().trim())
                .nome(k.getKpiName())
                .isoCode(k.getIsoCode())
                .sogliaMin(k.getTargetMin())
                .sogliaMax(k.getTargetMax())
                .pianoQualita(Boolean.TRUE.equals(k.getPianoQualita()))
                .calcCompliance(Boolean.TRUE.equals(k.getCalcCompliance()))
                .tipoKpi(k.getTypeKpiCod())
                .severita(severita == null || severita.isBlank() ? null : severita.trim().toUpperCase())
                .descrizione(k.getDescription())
                .build();
    }

    // chiave vuota o nulla: la riga non si puo' collegare a sonar_fact
    public static boolean chiaveValida(String chiave) {
        return chiave != null && !chiave.isBlank();
    }
}