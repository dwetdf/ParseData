package org.datacenter.parsedata.controller;

import org.springframework.web.bind.annotation.*;
import org.datacenter.parsedata.manager.DeviceManager;
import org.datacenter.parsedata.device.photoelectric.PhotoelectricDevice;
import lombok.extern.slf4j.Slf4j;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.Operation;
import org.datacenter.parsedata.util.RadarAndElectricVo;
/**
 * @author : [dou427]
 * @description : 光电推流及控制
 */
@Slf4j
@RestController
@RequestMapping("/api/photoelectric")
public class PhotoelectricController {

    private final DeviceManager deviceManager;

    @Autowired
    public PhotoelectricController(DeviceManager deviceManager) {
        this.deviceManager = deviceManager;
    }

    @GetMapping("/devices")
    public List<DeviceInfo> getPhotoelectricDevices() {
        List<PhotoelectricDevice> devices = deviceManager.getPhotoelectricDevices();
        log.info("Found {} photoelectric devices", devices.size());
        return devices.stream()
                .map(device -> new DeviceInfo(device.getDeviceId(), device.getDeviceName()))
                .collect(Collectors.toList());
    }

    // 设置目标参数
    @PostMapping("/{deviceId}/target")
    public ResponseEntity<?> setTargetParameters(
            @PathVariable String deviceId,
            @RequestParam int distance,
            @RequestParam int azimuth,
            @RequestParam int pitch) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setTargetParameters(distance, azimuth, pitch);
            return ResponseEntity.ok().body("Target parameters set successfully");
        } catch (Exception e) {
            log.error("Failed to set target parameters: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Failed to set parameters");
        }
    }

    // 设置修正量
    @PostMapping("/{deviceId}/corrections")
    public ResponseEntity<?> setCorrections(
            @PathVariable String deviceId,
            @RequestParam int azimuthCorrection,
            @RequestParam int pitchCorrection) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setCorrections(azimuthCorrection, pitchCorrection);
            return ResponseEntity.ok().body("Corrections set successfully");
        } catch (Exception e) {
            log.error("Failed to set corrections: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Failed to set corrections");
        }
    }

    // 设置航向参数
    @PostMapping("/{deviceId}/navigation")
    public ResponseEntity<?> setNavigationParameters(
            @PathVariable String deviceId,
            @RequestParam int angle,
            @RequestParam int number) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setNavigationParameters(angle, number);
            return ResponseEntity.ok().body("Navigation parameters set successfully");
        } catch (Exception e) {
            log.error("Failed to set navigation parameters: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Failed to set parameters");
        }
    }

    // 伺服控制
    @PostMapping("/{deviceId}/servo")
    public ResponseEntity<?> controlServo(
            @PathVariable String deviceId,
            @RequestParam boolean isOn) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.controlServo(isOn);
            return ResponseEntity.ok().body("Servo control successful");
        } catch (Exception e) {
            log.error("Failed to control servo: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Failed to control servo");
        }
    }

    // 工作模式控制
    @PostMapping("/{deviceId}/work-mode")
    public ResponseEntity<?> setWorkMode(
            @PathVariable String deviceId,
            @RequestParam boolean isAuto) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setWorkMode(isAuto);
            return ResponseEntity.ok().body("Work mode set successfully");
        } catch (Exception e) {
            log.error("Failed to set work mode: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Failed to set work mode");
        }
    }


    // 红外极性控制
    @PostMapping("/{deviceId}/target-polarity")
    public ResponseEntity<?> setTargetPolarity(
            @PathVariable String deviceId,
            @RequestParam boolean isWhite) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setTargetPolarity(isWhite);
            return ResponseEntity.ok().body("Target polarity set successfully");
        } catch (Exception e) {
            log.error("Failed to set target polarity: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Failed to set polarity");
        }
    }



    // 红外电源控制
    @Operation(summary = "红外电源控制")
    @PostMapping("/{deviceId}/ir-power")
    public ResponseEntity<?> setIRPower(
            @PathVariable String deviceId,
            @RequestParam int status) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            boolean isOn = (status == 2);
            device.setIRPower(isOn);
            return ResponseEntity.ok().body("IR power set successfully");
        } catch (Exception e) {
            log.error("Failed to set IR power: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Failed to set IR power");
        }
    }

    // 激光电源控制
    @Operation(summary = "激光电源控制")
    @PostMapping("/{deviceId}/laser-power/{state}")
    public ResponseEntity<?> setLaserPower(
            @PathVariable String deviceId,
            @PathVariable String state) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            boolean isOn = "on".equalsIgnoreCase(state);
            device.setLaserPower(isOn);
            return ResponseEntity.ok().body("Laser power set successfully");
        } catch (Exception e) {
            log.error("Failed to set laser power: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Failed to set laser power");
        }
    }

    // 激光能量设定
    @Operation(summary = "激光能量设定")
    @PostMapping("/{deviceId}/laser-energy")
    public ResponseEntity<?> setLaserEnergy(
            @PathVariable String deviceId,
            @RequestParam int type) {
        try {
            if (type < 1 || type > 3) {
                return ResponseEntity.badRequest().body("Invalid laser energy type");
            }
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setLaserEnergy(type);
            return ResponseEntity.ok().body("Laser energy set successfully");
        } catch (Exception e) {
            log.error("Failed to set laser energy: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Failed to set laser energy");
        }
    }



 

    // 激光发射/停止
    @PostMapping("/{deviceId}/laser")
    public ResponseEntity<?> launchOrStop(
            @PathVariable String deviceId,
            @RequestParam boolean isLaunch) {
        log.info("Received laser launch control request: deviceId={}, isLaunch={}", deviceId, isLaunch);
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                log.warn("Device not found: {}", deviceId);
                return ResponseEntity.notFound().build();
            }
            device.launchOrStop(isLaunch);
            log.info("Laser launch control successful for device: {}", deviceId);
            return ResponseEntity.ok().body("Laser launch control successful");
        } catch (Exception e) {
            log.error("Failed to control laser launch for device {}: {}", deviceId, e.getMessage());
            return ResponseEntity.internalServerError().body("Failed to control laser");
        }
    }

    // 归零控制
    @PostMapping("/{deviceId}/zero")
    public ResponseEntity<?> setZeroPosition(@PathVariable String deviceId) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setZeroPosition();
            return ResponseEntity.ok().body("Zero position set successfully");
        } catch (Exception e) {
            log.error("Failed to set zero position: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Failed to set zero position");
        }
    }

    // 跟踪控制
    @Operation(summary = "跟踪控制")
    @PostMapping("/{deviceId}/tracking")
    public ResponseEntity<?> setTrackingMode(
            @PathVariable String deviceId,
            @RequestParam boolean isTracking) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setTrackingMode(isTracking);
            return ResponseEntity.ok().body("Tracking mode set successfully");
        } catch (Exception e) {
            log.error("Failed to set tracking mode: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Failed to set tracking mode");
        }
    }

    // 捕获/待机控制
    @Operation(summary = "捕获/待机控制")
    @PostMapping("/{deviceId}/capture")
    public ResponseEntity<?> setCaptureMode(
            @PathVariable String deviceId,
            @RequestParam boolean isCapture) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setCaptureMode(isCapture);
            return ResponseEntity.ok().body("Capture mode set successfully");
        } catch (Exception e) {
            log.error("Failed to set capture mode: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Failed to set capture mode");
        }
    }

    // 雷达/电侦引导控制
    @Operation(summary = "雷达/电侦引导控制")
    @PostMapping("/{deviceId}/guidance")
    public ResponseEntity<?> setGuidanceMode(
            @PathVariable String deviceId,
            @RequestBody RadarAndElectricVo radarAndElectricVo) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setGuidanceMode(
                radarAndElectricVo.getTargetDistance(),
                radarAndElectricVo.getTargetAzimuth(),
                radarAndElectricVo.getTargetElevation(),
                radarAndElectricVo.getType()
            );
            return ResponseEntity.ok().body("Guidance mode set successfully");
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            log.error("Failed to set guidance mode: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Failed to set guidance mode");
        }
    }

    // 取消雷达/电侦引导控制
    @Operation(summary = "取消雷达/电侦引导")
    @PostMapping("/{deviceId}/guidance/cancel")
    public ResponseEntity<?> cancelGuidanceMode(@PathVariable String deviceId) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.cancelGuidanceMode();
            return ResponseEntity.ok().body("Guidance mode cancelled successfully");
        } catch (Exception e) {
            log.error("Failed to cancel guidance mode: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Failed to cancel guidance mode");
        }
    }

    // 操纵控制
    @Operation(summary = "操纵控制")
    @PostMapping("/{deviceId}/manipulate")
    public ResponseEntity<?> manipulate(
            @PathVariable String deviceId,
            @RequestParam int type,
            @RequestParam(name = "pressType") int pressType) {
        try {
            if (type < 1 || type > 4) {
                return ResponseEntity.badRequest().body("Invalid manipulation type");
            }
            
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            
            device.manipulate(type, pressType);
            
            return ResponseEntity.ok().body("Manipulation set successfully");
        } catch (Exception e) {
            log.error("Failed to set manipulation: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Failed to set manipulation");
        }
    }




    @Operation(summary = "通道控制")
    @PostMapping("/{deviceId}/channel/{type}")
    public ResponseEntity<?> setChannel(
            @PathVariable String deviceId,
            @PathVariable String type) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            boolean isTV = "tv".equalsIgnoreCase(type);
            device.setChannel(isTV);
            return ResponseEntity.ok().body("Channel set successfully");
        } catch (Exception e) {
            log.error("Failed to set channel: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Failed to set channel");
        }
    }

    @Operation(summary = "目标极性控制")
    @PostMapping("/{deviceId}/target-polarity/{type}")
    public ResponseEntity<?> setTargetPolarity(
            @PathVariable String deviceId,
            @PathVariable String type) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            boolean isBlack = "black".equalsIgnoreCase(type);
            device.setTargetPolarity(isBlack);
            return ResponseEntity.ok().body("Target polarity set successfully");
        } catch (Exception e) {
            log.error("Failed to set target polarity: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Failed to set target polarity");
        }
    }

    @Operation(summary = "红外极性控制")
    @PostMapping("/{deviceId}/ir-polarity/{type}")
    public ResponseEntity<?> setIRPolarity(
            @PathVariable String deviceId,
            @PathVariable String type) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            boolean isWhite = "white".equalsIgnoreCase(type);
            device.setIRPolarity(isWhite);
            return ResponseEntity.ok().body("IR polarity set successfully");
        } catch (Exception e) {
            log.error("Failed to set IR polarity: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Failed to set IR polarity");
        }
    }

    // 停止操纵控制
    @Operation(summary = "停止操纵控制")
    @PostMapping("/{deviceId}/stop-manipulate")
    public ResponseEntity<?> stopManipulate(@PathVariable String deviceId) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            
            device.stopManipulate();
            
            return ResponseEntity.ok().body("Manipulation stopped successfully");
        } catch (Exception e) {
            log.error("Failed to stop manipulation: {}", e.getMessage());
            return ResponseEntity.internalServerError().body("Failed to stop manipulation");
        }
    }

    public static class DeviceInfo {
        private String deviceId;
        private String deviceName;
        
        public DeviceInfo(String deviceId, String deviceName) {
            this.deviceId = deviceId;
            this.deviceName = deviceName;
        }
        
        public String getDeviceId() { return deviceId; }
        public String getDeviceName() { return deviceName; }
    }
} 
