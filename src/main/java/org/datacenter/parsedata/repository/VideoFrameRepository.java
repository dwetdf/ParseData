package org.datacenter.parsedata.repository;

import org.datacenter.parsedata.entity.VideoFrameEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VideoFrameRepository extends JpaRepository<VideoFrameEntity, Long> {
    List<VideoFrameEntity> findByDeviceId(String deviceId);
    List<VideoFrameEntity> findByTimestampBetween(LocalDateTime start, LocalDateTime end);
    List<VideoFrameEntity> findBySourceType(String sourceType);
    List<VideoFrameEntity> findTop100ByOrderByTimestampDesc();
} 