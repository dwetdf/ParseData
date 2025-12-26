package org.datacenter.parsedata.repository;

import org.datacenter.parsedata.entity.ElectricInvestigationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ElectricInvestigationRepository extends JpaRepository<ElectricInvestigationEntity, Long> {

    List<ElectricInvestigationEntity> findByTimestampBetween(LocalDateTime start, LocalDateTime end);
    List<ElectricInvestigationEntity> findTop100ByOrderByTimestampDesc();
} 