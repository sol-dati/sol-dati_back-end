package com.soldati.service.impl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soldati.dto.output.KpiConfigDTO;
import com.soldati.mapper.KpiConfigMapper;
import com.soldati.models.Kpi;
import com.soldati.repository.KpiRepo;
import com.soldati.service.interfaces.KpiConfigService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class KpiConfigImpl implements KpiConfigService {

    private final KpiRepo kpiRepo;

    @Override
    @Transactional(readOnly = true)
    public Map<String, KpiConfigDTO> leggiCatalogo() {
        return perChiave(kpiRepo.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, KpiConfigDTO> leggiPianoQualita() {
        return perChiave(kpiRepo.findByPianoQualitaTrue());
    }

    private Map<String, KpiConfigDTO> perChiave(List<Kpi> kpi) {
        Map<String, KpiConfigDTO> mappa = new LinkedHashMap<>();
        for (Kpi k : kpi) {
            if (KpiConfigMapper.chiaveValida(k.getKeyKpi())) {
                KpiConfigDTO dto = KpiConfigMapper.buildKpiConfigDTO(k);
                mappa.put(dto.getChiave(), dto);
            }
        }
        return mappa;
    }
}