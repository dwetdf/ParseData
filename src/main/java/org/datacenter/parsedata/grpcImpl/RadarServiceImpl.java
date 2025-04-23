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

            // 检查基本参数
            if (request.getRadarIdsList().isEmpty() || request.getFrequenciesList().isEmpty() || 
                request.getControlsList().isEmpty() || request.getLongitudesList().isEmpty() || 
                request.getLatitudesList().isEmpty() || request.getAltitudesList().isEmpty()) {
                responseObserver.onNext(Response.newBuilder()
                    .setSuccess(false)
                    .setMessage("缺少必要参数")
                    .build());
                responseObserver.onCompleted();
                return;
            }

            // 转换参数类型
            byte radarCount = (byte) request.getRadarCount();
            byte[] radarIds = new byte[request.getRadarIdsList().size()];
            byte[] frequencies = new byte[request.getFrequenciesList().size()];
            byte[] controls = new byte[request.getControlsList().size()];
            double[] longitudes = request.getLongitudesList().stream().mapToDouble(d -> d).toArray();
            double[] latitudes = request.getLatitudesList().stream().mapToDouble(d -> d).toArray();
            double[] altitudes = request.getAltitudesList().stream().mapToDouble(d -> d).toArray();
            
            // 1-4. 基本参数
            for (int i = 0; i < request.getRadarIdsList().size(); i++) {
                radarIds[i] = (byte) request.getRadarIdsList().get(i).intValue();
            }
            for (int i = 0; i < request.getFrequenciesList().size(); i++) {
                frequencies[i] = (byte) request.getFrequenciesList().get(i).intValue();
            }
            for (int i = 0; i < request.getControlsList().size(); i++) {
                controls[i] = (byte) request.getControlsList().get(i).intValue();
            }
            
            // 5. 雷达侦测里程
            double detectionRange = request.getDetectionRange() != 0 ? request.getDetectionRange() : 7.5; // 默认7.5km
            
            // 6-8. 高度限制
            int[] heightLimitsLowNear = new int[radarCount];
            int[] heightLimitsLowFar = new int[radarCount];
            int[] heightLimitsHigh = new int[radarCount];
            
            // 如果请求中包含高度限制参数，则使用请求中的值，否则使用默认值
            if (request.getHeightLimitsLowNearList().size() == radarCount) {
                for (int i = 0; i < radarCount; i++) {
                    heightLimitsLowNear[i] = request.getHeightLimitsLowNearList().get(i);
                }
            } else {
                // 默认值50m
                for (int i = 0; i < radarCount; i++) {
                    heightLimitsLowNear[i] = 50;
                }
            }
            
            if (request.getHeightLimitsLowFarList().size() == radarCount) {
                for (int i = 0; i < radarCount; i++) {
                    heightLimitsLowFar[i] = request.getHeightLimitsLowFarList().get(i);
                }
            } else {
                // 默认值50m
                for (int i = 0; i < radarCount; i++) {
                    heightLimitsLowFar[i] = 50;
                }
            }
            
            if (request.getHeightLimitsHighList().size() == radarCount) {
                for (int i = 0; i < radarCount; i++) {
                    heightLimitsHigh[i] = request.getHeightLimitsHighList().get(i);
                }
            } else {
                // 默认值500m
                for (int i = 0; i < radarCount; i++) {
                    heightLimitsHigh[i] = 500;
                }
            }
            
            // 9-10. 速度限制
            double[] speedLimitsHigh = new double[radarCount];
            double[] speedLimitsLow = new double[radarCount];
            
            if (request.getSpeedLimitsHighList().size() == radarCount) {
                for (int i = 0; i < radarCount; i++) {
                    speedLimitsHigh[i] = request.getSpeedLimitsHighList().get(i);
                }
            } else {
                // 默认值30.0 m/s
                for (int i = 0; i < radarCount; i++) {
                    speedLimitsHigh[i] = 30.0;
                }
            }
            
            if (request.getSpeedLimitsLowList().size() == radarCount) {
                for (int i = 0; i < radarCount; i++) {
                    speedLimitsLow[i] = request.getSpeedLimitsLowList().get(i);
                }
            } else {
                // 默认值0.0 m/s
                for (int i = 0; i < radarCount; i++) {
                    speedLimitsLow[i] = 0.0;
                }
            }
            
            // 11-12. 距离限制
            int[] distanceLimitsHigh = new int[radarCount];
            int[] distanceLimitsLow = new int[radarCount];
            
            if (request.getDistanceLimitsHighList().size() == radarCount) {
                for (int i = 0; i < radarCount; i++) {
                    distanceLimitsHigh[i] = request.getDistanceLimitsHighList().get(i);
                }
            } else {
                // 默认值8000m
                for (int i = 0; i < radarCount; i++) {
                    distanceLimitsHigh[i] = 8000;
                }
            }
            
            if (request.getDistanceLimitsLowList().size() == radarCount) {
                for (int i = 0; i < radarCount; i++) {
                    distanceLimitsLow[i] = request.getDistanceLimitsLowList().get(i);
                }
            } else {
                // 默认值200m
                for (int i = 0; i < radarCount; i++) {
                    distanceLimitsLow[i] = 200;
                }
            }
            
            // 13-15. 补偿参数
            double[] azimuthOffsets = new double[radarCount];
            double[] pitchOffsets = new double[radarCount];
            double[] distanceOffsets = new double[radarCount];
            
            if (request.getAzimuthOffsetsList().size() == radarCount) {
                for (int i = 0; i < radarCount; i++) {
                    azimuthOffsets[i] = request.getAzimuthOffsetsList().get(i);
                }
            } else {
                // 默认值0.0
                for (int i = 0; i < radarCount; i++) {
                    azimuthOffsets[i] = 0.0;
                }
            }
            
            if (request.getPitchOffsetsList().size() == radarCount) {
                for (int i = 0; i < radarCount; i++) {
                    pitchOffsets[i] = request.getPitchOffsetsList().get(i);
                }
            } else {
                // 默认值0.0
                for (int i = 0; i < radarCount; i++) {
                    pitchOffsets[i] = 0.0;
                }
            }
            
            if (request.getDistanceOffsetsList().size() == radarCount) {
                for (int i = 0; i < radarCount; i++) {
                    distanceOffsets[i] = request.getDistanceOffsetsList().get(i);
                }
            } else {
                // 默认值0.0
                for (int i = 0; i < radarCount; i++) {
                    distanceOffsets[i] = 0.0;
                }
            }
            
            // 19-20. 安装角度
            double[] installPitchAngles = new double[radarCount];
            double[] installRollAngles = new double[radarCount];
            
            if (request.getInstallPitchAnglesList().size() == radarCount) {
                for (int i = 0; i < radarCount; i++) {
                    installPitchAngles[i] = request.getInstallPitchAnglesList().get(i);
                }
            } else {
                // 默认值0.0
                for (int i = 0; i < radarCount; i++) {
                    installPitchAngles[i] = 0.0;
                }
            }
            
            if (request.getInstallRollAnglesList().size() == radarCount) {
                for (int i = 0; i < radarCount; i++) {
                    installRollAngles[i] = request.getInstallRollAnglesList().get(i);
                }
            } else {
                // 默认值0.0
                for (int i = 0; i < radarCount; i++) {
                    installRollAngles[i] = 0.0;
                }
            }
            
            // 21. 校北角
            double northCalibrationAngle = request.getNorthCalibrationAngle() != 0.0 ? 
                                          request.getNorthCalibrationAngle() : 0.0;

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
                (short) request.getTargetId()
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