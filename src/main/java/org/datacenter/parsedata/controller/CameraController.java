package org.datacenter.parsedata.controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.datacenter.parsedata.manager.DeviceManager;
import org.datacenter.parsedata.device.camera.PanoramicCameraDevice;
import java.util.List;
import java.util.stream.Collectors;
/**
 * @author : [dou427]
 * @description : rtsp推流摄像头
 */
@RestController
@RequestMapping("/api")
public class CameraController {
    
    private final DeviceManager deviceManager;
    
    public CameraController(DeviceManager deviceManager) {
        this.deviceManager = deviceManager;
    }
    
    @GetMapping("/cameras")
    public List<CameraInfo> getCameras() {
        return deviceManager.getCameraDevices().stream()
            .map(device -> new CameraInfo(device.getDeviceId(), device.getDeviceName()))
            .collect(Collectors.toList());
    }
    
    public static class CameraInfo {
        private String deviceId;
        private String deviceName;
        
        public CameraInfo(String deviceId, String deviceName) {
            this.deviceId = deviceId;
            this.deviceName = deviceName;
        }
        
        // Getters
        public String getDeviceId() { return deviceId; }
        public String getDeviceName() { return deviceName; }
    }
} 