package com.soldati.service.interfaces;

import java.util.Map;

import com.soldati.dto.output.KpiConfigDTO;

public interface KpiConfigService {

    // tutto il catalogo, per chiave
    Map<String, KpiConfigDTO> leggiCatalogo();

    // solo i KPI del piano qualità, per chiave
    Map<String, KpiConfigDTO> leggiPianoQualita();
}
