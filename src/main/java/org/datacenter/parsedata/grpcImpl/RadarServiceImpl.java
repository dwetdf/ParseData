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

            // 转换参数类型
            byte[] radarIds = new byte[request.getRadarIdsList().size()];
            byte[] frequencies = new byte[request.getFrequenciesList().size()];
            byte[] controls = new byte[request.getControlsList().size()];
            double[] longitudes = request.getLongitudesList().stream().mapToDouble(d -> d).toArray();
            double[] latitudes = request.getLatitudesList().stream().mapToDouble(d -> d).toArray();
            double[] altitudes = request.getAltitudesList().stream().mapToDouble(d -> d).toArray();
            byte[] modes = new byte[request.getModesList().size()];

            // 填充数组
            for (int i = 0; i < request.getRadarIdsList().size(); i++) {
                radarIds[i] = (byte) request.getRadarIdsList().get(i).intValue();
            }
            for (int i = 0; i < request.getFrequenciesList().size(); i++) {
                frequencies[i] = (byte) request.getFrequenciesList().get(i).intValue();
            }
            for (int i = 0; i < request.getControlsList().size(); i++) {
                controls[i] = (byte) request.getControlsList().get(i).intValue();
            }
            for (int i = 0; i < request.getModesList().size(); i++) {
                modes[i] = (byte) request.getModesList().get(i).intValue();
            }

            ResponseDTO response = device.setSearchMode(
                (byte) request.getRadarCount(),
                radarIds,
                frequencies,
                controls,
                longitudes,
                latitudes,
                altitudes,
                modes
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