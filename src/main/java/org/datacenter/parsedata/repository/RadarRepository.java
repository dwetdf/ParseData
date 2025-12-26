package org.datacenter.parsedata.repository;

import org.datacenter.parsedata.entity.RadarEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RadarRepository extends JpaRepository<RadarEntity, Long> {
    List<RadarEntity> findByDeviceId(String deviceId);
    List<RadarEntity> findByTimestampBetween(LocalDateTime start, LocalDateTime end);
    List<RadarEntity> findTop100ByOrderByTimestampDesc();
} 