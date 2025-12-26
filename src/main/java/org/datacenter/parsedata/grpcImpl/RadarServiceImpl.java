package org.datacenter.parsedata.grpcImpl;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.device.radar.RadarDevice;
import org.datacenter.parsedata.grpc.common.DeviceId;
import org.datacenter.parsedata.grpc.common.Empty;
import org.datacenter.parsedata.grpc.common.Response;
import org.datacenter.parsedata.grpc.radar.*;
import org.datacenter.parsedata.manager.DeviceManager;
import org.datacenter.parsedata.util.ResponseDTO;
import org.springframework.stereotype.Service;
/**
 * @author : [dou427]
 * @description : grpc光电服务实现类
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class RadarServiceImpl extends RadarServiceGrpc.RadarServiceImplBase {
    private final DeviceManager deviceManager;

    @Override
    public void getRadarDevices(Empty request, StreamObserver<DeviceListResponse> responseObserver) {
        try {
            var devices = deviceManager.getRadarDevices();
            var builder = DeviceListResponse.newBuilder();

            devices.forEach(device -> {
                DeviceInfo deviceInfo = DeviceInfo.newBuilder()
                    .setDeviceId(device.getDeviceId())
                    .setDeviceName(device.getDeviceName())
                    .build();
                builder.addDevices(deviceInfo);
            });

            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Error getting radar devices", e);
            responseObserver.onError(e);
        }
    }

    @Override
    public void setStandbyMode(DeviceId request, StreamObserver<Response> responseObserver) {
        try {
            RadarDevice device = deviceManager.getRadarDevice(request.getDeviceId());
            if (device == null) {
                responseObserver.onNext(Response.newBuilder()
                    .setSuccess(false)
                    .setMessage("Device not found: " + request.getDeviceId())
                    .build());
                responseObserver.onCompleted();
                return;
            }

            ResponseDTO response = device.setStandbyMode();
            responseObserver.onNext(Response.newBuilder()
                .setSuccess(response.getOk())
                .setMessage(response.getMsg())
                .build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Error setting standby mode", e);
            responseObserver.onError(e);
        }
    }

    @Override
    public void setSearchMode(SearchModeRequest request, StreamObserver<Response> responseObserver) {
        try {
            RadarDevice device = deviceManager.getRadarDevice(request.getDeviceId());
            if (device == null) {
                responseObserver.onNext(Response.newBuilder()
                    .setSuccess(false)
                    .setMessage("Device not found: " + request.getDeviceId())
                    .build());
                responseObserver.onCompleted();
                return;
            }

            // 从请求中提取参数
            byte radarCount = (byte) request.getRadarCount();

            // 初始化所需的数组
            byte[] radarIds = new byte[request.getRadarIdsCount()];
            byte[] frequencies = new byte[request.getFrequenciesCount()];
            byte[] controls = new byte[request.getControlsCount()];

            // 转换雷达ID、频率和控制列表
            for (int i = 0; i < request.getRadarIdsCount(); i++) {
                radarIds[i] = (byte) request.getRadarIds(i);
            }

            for (int i = 0; i < request.getFrequenciesCount(); i++) {
                frequencies[i] = (byte) request.getFrequencies(i);
            }

            for (int i = 0; i < request.getControlsCount(); i++) {
                controls[i] = (byte) request.getControls(i);
            }

            // 设置其他参数 - detection_range现在是double类型
            double detectionRange = request.getDetectionRange();

            // 转换高度限制参数 - 使用单一值而非数组
            short heightLimitsLowNear = (short) request.getHeightLimitsLowNear();
            short heightLimitsLowFar = (short) request.getHeightLimitsLowFar();
            short heightLimitsHigh = (short) request.getHeightLimitsHigh();

            // 转换速度限制参数 - 使用单一值而非数组
            short speedLimitsHigh = (short) request.getSpeedLimitsHigh();
            short speedLimitsLow = (short) request.getSpeedLimitsLow();

            // 转换距离限制参数 - 使用单一值而非数组
            short distanceLimitsHigh = (short) request.getDistanceLimitsHigh();
            short distanceLimitsLow = (short) request.getDistanceLimitsLow();

            // 转换数组类型的参数
            short[] azimuthOffsets = new short[request.getAzimuthOffsetsCount()];
            short[] pitchOffsets = new  short[request.getPitchOffsetsCount()];
            short[] distanceOffsets = new  short[request.getDistanceOffsetsCount()];
            double[] longitudes = new double[request.getLongitudesCount()];
            double[] latitudes = new double[request.getLatitudesCount()];
            double[] altitudes = new double[request.getAltitudesCount()];
            short[] installPitchAngles = new  short[request.getInstallPitchAnglesCount()];
            short[] installRollAngles = new  short[request.getInstallRollAnglesCount()];
            short[] installAngles = new  short[request.getInstallAnglesCount()];

            // 填充偏移数组
            for (int i = 0; i < request.getAzimuthOffsetsCount(); i++) {
                azimuthOffsets[i] = (short) request.getAzimuthOffsets(i);
            }

            for (int i = 0; i < request.getPitchOffsetsCount(); i++) {
                pitchOffsets[i] = (short) request.getPitchOffsets(i);
            }

            for (int i = 0; i < request.getDistanceOffsetsCount(); i++) {
                distanceOffsets[i] = (short) request.getDistanceOffsets(i);
            }

            // 填充位置数组
            for (int i = 0; i < request.getLongitudesCount(); i++) {
                longitudes[i] = request.getLongitudes(i);
            }

            for (int i = 0; i < request.getLatitudesCount(); i++) {
                latitudes[i] = request.getLatitudes(i);
            }

            for (int i = 0; i < request.getAltitudesCount(); i++) {
                altitudes[i] = request.getAltitudes(i);
            }

            // 填充安装角度数组
            for (int i = 0; i < request.getInstallPitchAnglesCount(); i++) {
                installPitchAngles[i] = (short) request.getInstallPitchAngles(i);
            }

            for (int i = 0; i < request.getInstallRollAnglesCount(); i++) {
                installRollAngles[i] = (short) request.getInstallRollAngles(i);
            }
            for (int i = 0; i < request.getInstallAnglesCount(); i++) {
                installAngles[i] = (short) request.getInstallAngles(i);
            }
            // 获取校北角
            double northCalibrationAngle = request.getNorthCalibrationAngle();

            // 调用设备的setSearchMode方法
            ResponseDTO response = device.setSearchMode(
                radarCount,
                radarIds,
                frequencies,
                controls,
                detectionRange,
                heightLimitsLowNear,
                heightLimitsLowFar,
                heightLimitsHigh,
                speedLimitsHigh,
                speedLimitsLow,
                distanceLimitsHigh,
                distanceLimitsLow,
                azimuthOffsets,
                pitchOffsets,
                distanceOffsets,
                longitudes,
                latitudes,
                altitudes,
                installPitchAngles,
                installRollAngles,
                    installAngles,
                northCalibrationAngle
            );

            responseObserver.onNext(Response.newBuilder()
                .setSuccess(response.getOk())
                .setMessage(response.getMsg())
                .build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Error setting search mode", e);
            responseObserver.onError(e);
        }
    }

    @Override
    public void enterTrackMode(TrackModeRequest request, StreamObserver<Response> responseObserver) {
        try {
            RadarDevice device = deviceManager.getRadarDevice(request.getDeviceId());
            if (device == null) {
                responseObserver.onNext(Response.newBuilder()
                    .setSuccess(false)
                    .setMessage("Device not found: " + request.getDeviceId())
                    .build());
                responseObserver.onCompleted();
                return;
            }

            ResponseDTO response = device.enterTrackMode(
                (byte) request.getRadarId(),
                (short) request.getTargetId(),
                request.getDistance(),
                request.getAzimuth(),
                request.getPitch(),
                request.getHeight(),
                request.getVelocity()
            );

            responseObserver.onNext(Response.newBuilder()
                .setSuccess(response.getOk())
                .setMessage(response.getMsg())
                .build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Error entering track mode", e);
            responseObserver.onError(e);
        }
    }

    @Override
    public void exitTrackMode(ExitTrackRequest request, StreamObserver<Response> responseObserver) {
        try {
            RadarDevice device = deviceManager.getRadarDevice(request.getDeviceId());
            if (device == null) {
                responseObserver.onNext(Response.newBuilder()
                    .setSuccess(false)
                    .setMessage("Device not found: " + request.getDeviceId())
                    .build());
                responseObserver.onCompleted();
                return;
            }

            ResponseDTO response = device.exitTrackMode(
                    (byte) request.getRadarId(),
                    (short) request.getTargetId(),
                    request.getDistance(),
                    request.getAzimuth(),
                    request.getPitch(),
                    request.getHeight(),
                    request.getVelocity()
            );

            responseObserver.onNext(Response.newBuilder()
                .setSuccess(response.getOk())
                .setMessage(response.getMsg())
                .build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Error exiting track mode", e);
            responseObserver.onError(e);
        }
    }

    @Override
    public void getTargets(DeviceId request, StreamObserver<Response> responseObserver) {
        try {
            String timestamp2 = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
            log.info("Received gRPC getTargets request at timestamp: {} for device {}", timestamp2, request.getDeviceId());

            String deviceId = request.getDeviceId();
            if (deviceId == null || deviceId.isEmpty()) {
                responseObserver.onNext(Response.newBuilder()
                    .setSuccess(false)
                    .setMessage("Device ID cannot be empty")
                    .build());
                responseObserver.onCompleted();
                return;
            }

            RadarDevice device = deviceManager.getRadarDevice(deviceId);
            if (device == null) {
                responseObserver.onNext(Response.newBuilder()
                    .setSuccess(false)
                    .setMessage("Device not found: " + deviceId)
                    .build());
                responseObserver.onCompleted();
                return;
            }

            ResponseDTO response = device.getTarget();
            responseObserver.onNext(Response.newBuilder()
                .setSuccess(response.getOk())
                .setMessage(String.valueOf(response.getData()))
                .build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Error getting radar targets", e);
            responseObserver.onError(e);
        }
    }
}
