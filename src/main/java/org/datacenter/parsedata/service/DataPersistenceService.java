package org.datacenter.parsedata.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.device.electricInvestigation.ElectricInvestigationData;
import org.datacenter.parsedata.device.photoelectric.PhotoelectricData;
import org.datacenter.parsedata.device.radar.RadarData;
import org.datacenter.parsedata.entity.ElectricInvestigationEntity;
import org.datacenter.parsedata.entity.MonthlyDroneDataEntity;
import org.datacenter.parsedata.entity.PhotoelectricEntity;
import org.datacenter.parsedata.entity.RadarEntity;
import org.datacenter.parsedata.entity.VideoFrameEntity;
import org.datacenter.parsedata.repository.ElectricInvestigationRepository;
import org.datacenter.parsedata.repository.MonthlyDroneDataRepository;
import org.datacenter.parsedata.repository.PhotoelectricRepository;
import org.datacenter.parsedata.repository.RadarRepository;
import org.datacenter.parsedata.repository.VideoFrameRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Service responsible for persisting data to the MySQL database
 */
@Slf4j
@Service
public class DataPersistenceService {

    private final RadarRepository radarRepository;
    private final ElectricInvestigationRepository electricInvestigationRepository;
    private final PhotoelectricRepository photoelectricRepository;
    private final VideoFrameRepository videoFrameRepository;
    private final MonthlyDroneDataRepository monthlyDroneDataRepository;
    private final ObjectMapper objectMapper;

    @Value("${video.database.enabled:false}")
    private boolean databaseEnabled;

    // 使用构造函数注入，但允许为null
    public DataPersistenceService(
            @org.springframework.beans.factory.annotation.Autowired(required = false) RadarRepository radarRepository,
            @org.springframework.beans.factory.annotation.Autowired(required = false) ElectricInvestigationRepository electricInvestigationRepository,
            @org.springframework.beans.factory.annotation.Autowired(required = false) PhotoelectricRepository photoelectricRepository,
            @org.springframework.beans.factory.annotation.Autowired(required = false) VideoFrameRepository videoFrameRepository,
            @org.springframework.beans.factory.annotation.Autowired(required = false) MonthlyDroneDataRepository monthlyDroneDataRepository,
            ObjectMapper objectMapper) {
        this.radarRepository = radarRepository;
        this.electricInvestigationRepository = electricInvestigationRepository;
        this.photoelectricRepository = photoelectricRepository;
        this.videoFrameRepository = videoFrameRepository;
        this.monthlyDroneDataRepository = monthlyDroneDataRepository;
        this.objectMapper = objectMapper;
    }

    @Value("${video.frame.storage.save-interval:10}")
    private int videoFrameSaveInterval;

    // 用于控制存储频率的计数器
    private int photoelectricFrameCounter = 0;
    private int cameraFrameCounter = 0;

    /**
     * Save data to the database based on its type
     * @param data The data object to save
     */
    public void saveData(Object data) {
        // 如果数据库被禁用，则直接返回
        if (!databaseEnabled) {
            log.debug("Database storage is disabled, skipping data persistence");
            return;
        }

        try {
            if (data instanceof ObjectNode jsonNode) {
                String dataType = jsonNode.path("type").asText();
                String jsonStr = objectMapper.writeValueAsString(jsonNode);
//                saveMonthlyDroneData();
                switch (dataType) {
                    case "RADAR" -> saveRadarData(jsonNode, jsonStr);
                    case "ELECTRIC_UAV" -> saveElectricInvestigationData(jsonNode, jsonStr);
                    case "PE_UDP" ->
                        savePhotoelectricData(jsonNode, jsonStr, dataType);

                    default -> log.warn("Unrecognized data type for persistence: {}", dataType);
                }
            } else if (data instanceof RadarData radarData) {
                saveRadarData(radarData);
            } else if (data instanceof ElectricInvestigationData electricData) {
                saveElectricInvestigationData(electricData);
            } else if (data instanceof PhotoelectricData photoelectricData) {
                savePhotoelectricData(photoelectricData);
            } else {
                log.warn("Unsupported data type for persistence: {}", data.getClass().getName());
            }
        } catch (Exception e) {
            log.error("Error saving data to database: {}", e.getMessage(), e);
        }
    }

    /**
     * 保存视频帧数据到数据库
     * @param deviceId 设备ID
     * @param frameData 图像字节数据
     * @param width 图像宽度
     * @param height 图像高度
     * @param sourceType 来源类型 (CAMERA or PHOTOELECTRIC)
     */
    public void saveVideoFrame(String deviceId, byte[] frameData, int width, int height, String sourceType) {
        // 如果数据库被禁用，则直接返回
        if (!databaseEnabled) {
            log.debug("Database storage is disabled, skipping video frame persistence");
            return;
        }

        try {
            // 根据来源类型控制存储频率
            boolean shouldSave = false;

            if ("CAMERA".equals(sourceType)) {
                cameraFrameCounter++;
                if (cameraFrameCounter >= videoFrameSaveInterval) {
                    cameraFrameCounter = 0;
                    shouldSave = true;
                }
            } else if ("PHOTOELECTRIC".equals(sourceType)) {
                photoelectricFrameCounter++;
                if (photoelectricFrameCounter >= videoFrameSaveInterval) {
                    photoelectricFrameCounter = 0;
                    shouldSave = true;
                }
            }

            if (shouldSave) {
                VideoFrameEntity videoFrame = VideoFrameEntity.builder()
                        .deviceId(deviceId)
                        .timestamp(LocalDateTime.now())
                        .width(width)
                        .height(height)
                        .sourceType(sourceType)
                        .frameData(frameData)
                        .build();

                if (videoFrameRepository != null) {
                    videoFrameRepository.save(videoFrame);
                    log.debug("Saved video frame to database for device {}", deviceId);
                }
            }
        } catch (Exception e) {
            log.error("Error saving video frame to database: {}", e.getMessage(), e);
        }
    }

    /**
     * Save radar data from JSON node
     */
    private void saveRadarData(ObjectNode jsonNode, String jsonStr) throws JsonProcessingException {
        RadarEntity entity = RadarEntity.builder()
                .deviceId(jsonNode.path("deviceId").asText())
                .timestamp(LocalDateTime.now())
                .type("RADAR")
                .originalJson(jsonStr)
                .build();


        if (jsonNode.has("targets")) {
            entity.setTargetsJson(jsonNode.path("targets").toString());
        }

        if (radarRepository != null) {
            radarRepository.save(entity);
            log.debug("Saved radar data to database");
        }
    }

    /**
     * Save radar data from RadarData object
     */
    private void saveRadarData(RadarData radarData) throws JsonProcessingException {
        RadarEntity entity = RadarEntity.builder()
                .deviceId(radarData.getDeviceId())
                .timestamp(radarData.getTimestamp() != null ? radarData.getTimestamp() : LocalDateTime.now())
                .targetsJson(radarData.getTargets() != null ? objectMapper.writeValueAsString(radarData.getTargets()) : null)
                .type("RADAR")
                .originalJson(objectMapper.writeValueAsString(radarData))
                .build();

        if (radarRepository != null) {
            radarRepository.save(entity);
            log.debug("Saved radar data object to database");
        }
    }

    /**
     * Save electric investigation data from JSON node
     */
    private void saveElectricInvestigationData(ObjectNode jsonNode, String jsonStr) throws JsonProcessingException {
        ElectricInvestigationEntity entity = ElectricInvestigationEntity.builder()
                .timestamp(LocalDateTime.now())
                .type("ELECTRIC_UAV")
                .originalJson(jsonStr)
                .build();


        if (electricInvestigationRepository != null) {
            electricInvestigationRepository.save(entity);
            log.debug("Saved electric investigation data to database");
        }
    }

    /**
     * Save electric investigation data from ElectricInvestigationData object
     */
    private void saveElectricInvestigationData(ElectricInvestigationData electricData) throws JsonProcessingException {
        ElectricInvestigationEntity entity = ElectricInvestigationEntity.builder()
                .timestamp(LocalDateTime.now())
                .updateTime(electricData.getUpdateTime())
                .type("ELECTRIC_UAV")
                .originalJson(objectMapper.writeValueAsString(electricData))
                .build();

        if (electricInvestigationRepository != null) {
            electricInvestigationRepository.save(entity);
            log.debug("Saved electric investigation data object to database");
        }
    }

    /**
     * Save photoelectric data from JSON node
     */
    private void savePhotoelectricData(ObjectNode jsonNode, String jsonStr, String dataType) {
        PhotoelectricEntity entity = PhotoelectricEntity.builder()
                .deviceId(jsonNode.path("deviceId").asText())
                .timestamp(LocalDateTime.now())
                .type(dataType)
                .originalJson(jsonStr)
                .build();

        // Extract more properties if they exist

        if (photoelectricRepository != null) {
            photoelectricRepository.save(entity);
            log.debug("Saved photoelectric data ({}) to database", dataType);
        }
    }

    /**
     * Save photoelectric data from PhotoelectricData object
     */
    private void savePhotoelectricData(PhotoelectricData photoelectricData) throws JsonProcessingException {
        PhotoelectricEntity entity = PhotoelectricEntity.builder()
                .deviceId(photoelectricData.getDeviceId())
                .timestamp(photoelectricData.getTimestamp() != null ? photoelectricData.getTimestamp() : LocalDateTime.now())
                .type("PE_UDP")  // Default type
                .originalJson(objectMapper.writeValueAsString(photoelectricData))
                .build();

        if (photoelectricRepository != null) {
            photoelectricRepository.save(entity);
            log.debug("Saved photoelectric data object to database");
        }
    }

    /**
     * Save monthly drone data from JSON node
     */
        private void saveMonthlyDroneData() throws JsonProcessingException {
        if (monthlyDroneDataRepository == null) {
            log.debug("Database is disabled, skipping monthly drone data save");
            return;
        }

        String yearMonth = "2025-06";

        // 查找现有记录或创建新记录
        MonthlyDroneDataEntity entity = monthlyDroneDataRepository.findByYearMonth(yearMonth)
                .orElse(MonthlyDroneDataEntity.builder()
                        .yearMonth(yearMonth)
                        .droneCount(0)
                        .illegalDroneCount(0)
                        .disposedDroneCount(0)
                        .build());

        monthlyDroneDataRepository.save(entity);
        log.debug("Saved monthly drone data to database for {}", yearMonth);
    }

    /**
     * Save monthly drone data from MonthlyDroneData object
     */
    public void saveMonthlyDroneData(MonthlyDroneDataEntity monthlyDroneDataEntity) {
        if (monthlyDroneDataRepository != null) {
            monthlyDroneDataRepository.save(monthlyDroneDataEntity);
            log.debug("Saved monthly drone data object to database for {}", monthlyDroneDataEntity.getYearMonth());
        }
    }

    /**
     * Update or create monthly drone data
     */
    public MonthlyDroneDataEntity updateMonthlyDroneData(String yearMonth, Integer droneCount,
                                                         Integer illegalDroneCount, Integer disposedDroneCount) {
        if (monthlyDroneDataRepository == null) {
            log.warn("Database is disabled, cannot update monthly drone data");
            return null;
        }

        MonthlyDroneDataEntity entity = monthlyDroneDataRepository.findByYearMonth(yearMonth)
                .orElse(MonthlyDroneDataEntity.builder()
                        .yearMonth(yearMonth)
                        .droneCount(0)
                        .illegalDroneCount(0)
                        .disposedDroneCount(0)
                        .build());

        if (droneCount != null) entity.setDroneCount(droneCount);
        if (illegalDroneCount != null) entity.setIllegalDroneCount(illegalDroneCount);
        if (disposedDroneCount != null) entity.setDisposedDroneCount(disposedDroneCount);

        entity.setUpdatedAt(LocalDateTime.now());

        return monthlyDroneDataRepository.save(entity);
    }
}
