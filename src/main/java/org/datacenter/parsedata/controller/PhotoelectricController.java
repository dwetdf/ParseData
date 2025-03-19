package org.datacenter.parsedata.controller;

import org.springframework.web.bind.annotation.*;
import org.datacenter.parsedata.manager.DeviceManager;
import org.datacenter.parsedata.device.photoelectric.PhotoelectricDevice;
import lombok.extern.slf4j.Slf4j;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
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

    @GetMapping("/photoelectric1")
    public List<DeviceInfo> getPhotoelectricDevices() {
        List<PhotoelectricDevice> devices = deviceManager.getPhotoelectricDevices();
        log.info("Found {} photoelectric devices", devices.size());
        if (devices.isEmpty()) {
            log.warn("No photoelectric devices found");
        }
        return devices.stream()
                .map(device -> {
                    log.info("Device: id={}, name={}, status={}",
                            device.getDeviceId(), device.getDeviceName(), device.getStatus());
                    return new DeviceInfo(device.getDeviceId(), device.getDeviceName());
                })
                .collect(Collectors.toList());
    }




    // TODO:设置目标参数
    // 目标参数设置：目标距离、方位角、俯仰角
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
            return ResponseEntity.ok().body("Target parameters set");
        }
        catch (Exception e) {
            log.error("Target parameters set failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Parameters set failed: " + e.getMessage());
        }
    }

    // TODO:添加设置修正量
    // 修正量设置：方位修正量、俯仰修正量
    @PostMapping("/{deviceId}/correction")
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
            return ResponseEntity.ok().body("Correction parameters set");
        } catch (Exception e) {
            log.error("Correction parameters set failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Parameters set failed: " + e.getMessage());
        }
    }

    // TODO:添加设置航向参数
    // 航向参数设置：航向参数
    @PostMapping("/{deviceId}/nevigation_parameters")
    public ResponseEntity<?> setNevigationParameters(
            @PathVariable String deviceId,
            @RequestParam int angle,
            @RequestParam int number) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setNavigationParameters(angle, number);
            return ResponseEntity.ok().body("Nevigation parameters set");
        } catch (Exception e) {
            log.error("Nevigation parameters set failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Parameters set failed: " + e.getMessage());
        }
    }

    // 伺服控制：开机/关机
    @PostMapping("/{deviceId}/servo")
    public ResponseEntity<?> controlServo(
            @PathVariable String deviceId,
            @RequestParam boolean powerOn) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.controlServo(powerOn);   // 调用设备控制方法
            return ResponseEntity.ok().body("Servo control command sent");
        } catch (Exception e) {
            log.error("Servo control failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Control failed: " + e.getMessage());
        }
    }

    // TODO：添加火控控制
    // 火控控制：开火/停火
    @PostMapping("/{deviceId}/fire-control")
    public ResponseEntity<?> controlFire(
            @PathVariable String deviceId,
            @RequestParam boolean isFireOn) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.controlFire(isFireOn);
            return ResponseEntity.ok().body("Fire control command sent");
        } catch (Exception e) {
            log.error("Fire control failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Control failed: " + e.getMessage());
        }
    }

    // 工作方式切换：自动/人工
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
            return ResponseEntity.ok().body("Work mode changed");
        } catch (Exception e) {
            log.error("Work mode change failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Mode change failed: " + e.getMessage());
        }
    }

    // GD指令执行
    @PostMapping("/{deviceId}/gd-command")
    public ResponseEntity<?> executeGDCommand(
            @PathVariable String deviceId,
            @RequestParam String command) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.executeGDCommand(command);
            return ResponseEntity.ok().body("GD command executed");
        } catch (Exception e) {
            log.error("GD command failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Command failed: " + e.getMessage());
        }
    }

    // TODO:添加检查模式控制
    // 检查模式切换：状态检查/标定检查
    @PostMapping("/{deviceId}/check-mode")
    public ResponseEntity<?> setCheckMode(
            @PathVariable String deviceId,
            @RequestParam boolean isStatusCheck) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setCheckMode(isStatusCheck);
            return ResponseEntity.ok().body("Check mode changed");
        } catch (Exception e) {
            log.error("Check mode change failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Mode change failed: " + e.getMessage());
        }
    }


    // TODO:添加工作状态切换
    // 工作状态切换：战斗/检查
    @PostMapping("/{deviceId}/work-state")
    public ResponseEntity<?> setWorkState(
            @PathVariable String deviceId,
            @RequestParam boolean isCombat) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setWorkState(isCombat);
            return ResponseEntity.ok().body("Work state changed");
        } catch (Exception e) {
            log.error("Work state change failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("State change failed: " + e.getMessage());
        }
    }

    // TODO:添加设置伺服微调模式：不移动，备用X4
    // 伺服微调模式设置：不移动，备用X4
    @PostMapping("/{deviceId}/servo-tune")
    public ResponseEntity<?> setServoAdjustMode(
            @PathVariable String deviceId,
            @RequestParam String servoTuneMode) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setServoAdjustMode(servoTuneMode);
            return ResponseEntity.ok().body("Servo tune mode set");
        } catch (Exception e) {
            log.error("Servo tune mode set failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Mode set failed: " + e.getMessage());
        }
    }

    //TODO:添加标定状态检查
    // 标定状态检查：有效/保存
    @PostMapping("/{deviceId}/calibration")
    public ResponseEntity<?> setCalibration(
            @PathVariable String deviceId,
            @RequestParam String state) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setCalibration(state);
            return ResponseEntity.ok().body("Calibration state set");
        } catch (Exception e) {
            log.error("Calibration state set failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Status set failed: " + e.getMessage());
        }
    }

    // 跟踪通道切换
    @PostMapping("/{deviceId}/track-channel")
    public ResponseEntity<?> switchTrackChannel(
            @PathVariable String deviceId,
            @RequestParam boolean isIR) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.switchTrackChannel(isIR);    // 切换红外可见光通道
            return ResponseEntity.ok().body("Track channel switched");
        } catch (Exception e) {
            log.error("Channel switch failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Switch failed: " + e.getMessage());
        }
    }

    // TODO:添加跟踪器工作模式控制
    // 跟踪器工作模式切换：跟踪/待机
    @PostMapping("/{deviceId}/tracker-working-mode")
    public ResponseEntity<?> setTrackerWorkingMode(
            @PathVariable String deviceId,
            @RequestParam boolean isTracking) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setTrackerWorkingMode(isTracking);
            return ResponseEntity.ok().body("Track mode changed");
        } catch (Exception e) {
            log.error("Track mode change failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Mode change failed: " + e.getMessage());
        }
    }

    // TODO:添加跟踪目标极性选择
    // 跟踪目标极性选择：白/黑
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
            return ResponseEntity.ok().body("Target polarity changed");
        } catch (Exception e) {
            log.error("Target polarity change failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Polarity change failed: " + e.getMessage());
        }
    }

    // TODO:添加跟踪模式选择
    // 跟踪模式选择：对空/备用
    @PostMapping("/{deviceId}/track-mode")
    public ResponseEntity<?> setTrackMode(
            @PathVariable String deviceId,
            @RequestParam String mode) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setTrackMode(mode);
            return ResponseEntity.ok().body("Track mode changed");
        } catch (Exception e) {
            log.error("Track mode change failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Mode change failed: " + e.getMessage());
        }
    }

    // TODO:添加跟踪算法选择
    // 跟踪算法选择：质心/相关
    @PostMapping("/{deviceId}/track-algorithm")
    public ResponseEntity<?> setTrackAlgorithm(
            @PathVariable String deviceId,
            @RequestParam String algorithm) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setTrackAlgorithm(algorithm);
            return ResponseEntity.ok().body("Track algorithm changed");
        } catch (Exception e) {
            log.error("Track algorithm change failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Algorithm change failed: " + e.getMessage());
        }
    }

    // TODO:添加校轴命令
    // 校轴命令：左移/右移/上移/下移/保存/恢复默认
    @PostMapping("/{deviceId}/axis-command")
    public ResponseEntity<?> setAxisCommand(
            @PathVariable String deviceId,
            @RequestParam String command) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setAxisCommand(command);
            return ResponseEntity.ok().body("Axis command sent");
        } catch (Exception e) {
            log.error("Axis command failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Command failed: " + e.getMessage());
        }
    }

    // TODO:添加校轴开关
    // 校轴开关：开/关
    @PostMapping("/{deviceId}/axis-switch")
    public ResponseEntity<?> setAxisSwitch(
            @PathVariable String deviceId,
            @RequestParam boolean isOn) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setAxisSwitch(isOn);
            return ResponseEntity.ok().body("Axis switch changed");
        } catch (Exception e) {
            log.error("Axis switch change failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Switch change failed: " + e.getMessage());
        }
    }

    // TODO:添加海天线开关
    // 海天线开关：开/关
    @PostMapping("/{deviceId}/sky-line-switch")
    public ResponseEntity<?> setSkyLineSwitch(
            @PathVariable String deviceId,
            @RequestParam boolean isOn) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setSkyLineSwitch(isOn);
            return ResponseEntity.ok().body("Sky line switch changed");
        } catch (Exception e) {
            log.error("Sky line switch change failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Switch change failed: " + e.getMessage());
        }
    }

    // TODO:添加跟踪器字符显示
    // 跟踪器字符显示：全显示/全消隐
    @PostMapping("/{deviceId}/display-mode")
    public ResponseEntity<?> setDisplayMode(
            @PathVariable String deviceId,
            @RequestParam String displayMode) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setDisplayMode(displayMode);
            return ResponseEntity.ok().body("Display changed");
        } catch (Exception e) {
            log.error("Display change failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Change failed: " + e.getMessage());
        }
    }

    // TODO:添加设置十字线控制
    // 设置十字线控制
    @PostMapping("/{deviceId}/cross-hair-position")
    public ResponseEntity<?> setCrossHairPosition(
            @PathVariable String deviceId,
            @RequestParam boolean isAzimuth,
            @RequestParam boolean isIncrease) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setCrossHairPosition(isAzimuth, isIncrease);
            return ResponseEntity.ok().body("Cross hair position changed");
        } catch (Exception e) {
            log.error("Cross hair position change failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Position change failed: " + e.getMessage());
        }
    }

    // TODO:添加视场切换（待定）
    // 视场切换：
    @PostMapping("/{deviceId}/field-of-view")
    public ResponseEntity<?> setFieldOfView(
            @PathVariable String deviceId,
            @RequestParam String fieldOfView) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.switchFieldOfView(fieldOfView);
            return ResponseEntity.ok().body("Field of view changed");
        }
        catch (Exception e) {
            log.error("Field of view change failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Change failed: " + e.getMessage());
        }
    }


    // TODO:添加设置激光加电状态
    // 设置激光加电状态：
    @PostMapping("/{deviceId}/laser/laser-power")
    public ResponseEntity<?> setLaserPower(
            @PathVariable String deviceId,
            @RequestParam boolean isOn) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setLaserPower(isOn);
            return ResponseEntity.ok().body("Laser power changed");
        } catch (Exception e) {
            log.error("Laser power change failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Change failed: " + e.getMessage());
        }
    }

    // TODO:添加设置激光先导距离有效性
    // 设置激光先导距离有效性：
    @PostMapping("/{deviceId}/laser/laser-guide")
    public ResponseEntity<?> setLaserGuide(
            @PathVariable String deviceId,
            @RequestParam boolean isValid) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setLaserGuide(isValid);
            return ResponseEntity.ok().body("Laser guide changed");
        }
        catch (Exception e) {
            log.error("Laser guide change failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Change failed: " + e.getMessage());
        }
    }

    // TODO:添加设置激光能量
    // 设置激光能量：
    @PostMapping("/{deviceId}/laser/laser-energy-mode")
    public ResponseEntity<?> setLaserEnergyMode(
            @PathVariable String deviceId,
            @RequestParam String energyMode) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setLaserEnergy(energyMode);
            return ResponseEntity.ok().body("Laser energy mode changed");
        } catch (Exception e) {
            log.error("Laser energy mode change failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Change failed: " + e.getMessage());
        }
    }

    // TODO:添加设置激光测距状态
    // 设置激光测距状态：
    @PostMapping("/{deviceId}/laser/laser-distance-mode")
    public ResponseEntity<?> setLaserDistanceMode(
            @PathVariable String deviceId,
            @RequestParam boolean isStart) {
        try {
            PhotoelectricDevice device = deviceManager.getPhotoelectricDevice(deviceId);
            if (device == null) {
                return ResponseEntity.notFound().build();
            }
            device.setLaserControl(isStart);
            return ResponseEntity.ok().body("Laser distance mode changed");
        } catch (Exception e) {
            log.error("Laser distance mode change failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Change failed: " + e.getMessage());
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