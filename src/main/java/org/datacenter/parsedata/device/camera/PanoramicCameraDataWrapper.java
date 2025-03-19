package org.datacenter.parsedata.device.camera;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
/**
 * @author : [dou427]
 * @description : 全景摄像头状态数据封装
 */
@Slf4j
public class PanoramicCameraDataWrapper {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static ObjectNode wrapCameraData(PanoramicCameraData data) {
        try {
            ObjectNode root = objectMapper.createObjectNode();
            
            // 基本信息
            root.put("type", "PANORAMIC_CAMERA");
            root.put("deviceId", data.getDeviceId());
            root.put("timestamp", data.getTimestamp().toString());
            
            // 主码流信息
            ObjectNode mainStreamNode = objectMapper.createObjectNode();
            mainStreamNode.put("url", data.getMainStreamUrl());
            mainStreamNode.put("status", data.isMainStreamStatus());
            mainStreamNode.put("frameCount", data.getMainStreamFrameCount());
            if (data.getMainStreamResolution() != null) {
                mainStreamNode.put("resolution", data.getMainStreamResolution());
            }
            if (data.getMainStreamFps() > 0) {
                mainStreamNode.put("fps", data.getMainStreamFps());
            }
            if (data.getMainStreamCodec() != null) {
                mainStreamNode.put("codec", data.getMainStreamCodec());
            }
            root.set("mainStream", mainStreamNode);
            
            // 设备状态信息
            root.put("status", data.getStatus().toString());
            root.put("lastFrameTime", data.getLastFrameTime().toString());
            
            return root;
        } catch (Exception e) {
            log.error("Error wrapping camera data: {}", e.getMessage(), e);
            return null;
        }
    }
} 