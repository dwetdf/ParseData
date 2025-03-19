package org.datacenter.parsedata.device.camera;

import lombok.Data;
import org.datacenter.parsedata.device.DeviceStatus;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
/**
 * @author : [dou427]
 * @description : 全景摄像头属性
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PanoramicCameraData {
    @Schema(description = "设备ID")
    private String deviceId;
    
    @Schema(description = "时间戳")
    private LocalDateTime timestamp;
    
    @Schema(description = "设备状态")
    private DeviceStatus status;
    
    @Schema(description = "最后一帧时间")
    private LocalDateTime lastFrameTime;
    
    // 主码流信息
    @Schema(description = "主码流RTSP地址")
    private String mainStreamUrl;    // 主码流RTSP地址
    @Schema(description = "主码流状态")
    private boolean mainStreamStatus; // 主码流状态
    @Schema(description = "主码流帧计数")
    private long mainStreamFrameCount;
    @Schema(description = "主码流分辨率")
    private String mainStreamResolution;
    @Schema(description = "主码流帧率")
    private int mainStreamFps;
    @Schema(description = "主码流编码格式")
    private String mainStreamCodec;
} 