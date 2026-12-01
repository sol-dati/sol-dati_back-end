package com.soldati.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.soldati.models.Kpi;

@Repository
public interface KpiRepo extends JpaRepository<Kpi, Long> {

    List<Kpi> findByPianoQualitaTrue();
}