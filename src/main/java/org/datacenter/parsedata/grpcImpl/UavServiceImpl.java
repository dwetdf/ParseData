package org.datacenter.parsedata.grpcImpl;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.device.electricInvestigation.ElectricInvestigationDevice;
import org.datacenter.parsedata.grpc.common.DeviceId;
import org.datacenter.parsedata.grpc.common.Empty;
import org.datacenter.parsedata.grpc.common.Response;
import org.datacenter.parsedata.grpc.uav.*;
import org.datacenter.parsedata.manager.DeviceManager;
import org.datacenter.parsedata.util.ResponseDTO;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
/**
 * @author : [dou427]
 * @description : grpc电侦服务实现类
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class UavServiceImpl extends UavServiceGrpc.UavServiceImplBase {
    private final DeviceManager deviceManager;


    @Override
    public void getElectricInvestigationDevices(Empty request, StreamObserver<DeviceListResponse> responseObserver) {
        try {
            var devices = deviceManager.getElectricInvestigationDevices();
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
            log.error("Error getting electric devices", e);
            responseObserver.onError(e);
        }
    }

    @Override
    public void getSystemConfig(DeviceId request, StreamObserver<SystemConfigResponse> responseObserver) {
        try {
            ElectricInvestigationDevice device = deviceManager.getElectricInvestigationDevice(request.getDeviceId());
            if (device == null) {
                responseObserver.onNext(SystemConfigResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Device not found")
                    .build());
                responseObserver.onCompleted();
                return;
            }
            
            ResponseDTO<JsonNode> response = device.querySystemConfig();
            
            SystemConfigResponse.Builder builder = SystemConfigResponse.newBuilder()
                .setSuccess(response.getOk())
                .setMessage(response.getMsg());

            if (response.getData() != null) {
                response.getData().fields().forEachRemaining(entry -> 
                    builder.putConfig(entry.getKey(), entry.getValue().asText()));
            }

            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Error getting system config for device {}: {}", request.getDeviceId(), e.getMessage(), e);
            responseObserver.onError(e);
        }
    }

    @Override
    public void setDefenseConfig(DefenseConfigRequest request, StreamObserver<Response> responseObserver) {
        try {
            ElectricInvestigationDevice device = deviceManager.getElectricInvestigationDevice(request.getDeviceId());
            if (device == null) {
                responseObserver.onNext(Response.newBuilder()
                    .setSuccess(false)
                    .setMessage("Device not found")
                    .build());
                responseObserver.onCompleted();
                return;
            }

            ResponseDTO response = device.setDefenseConfig(
                request.getDefenseDuration(),
                request.getDefenseDelay()
            );
            
            responseObserver.onNext(Response.newBuilder()
                .setSuccess(response.getOk())
                .setMessage(response.getMsg())
                .build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Error setting defense config for device {}: {}", request.getDeviceId(), e.getMessage(), e);
            responseObserver.onError(e);
        }
    }

    @Override
    public void setAttackAuto(AttackAutoRequest request, StreamObserver<Response> responseObserver) {
        try {
            ElectricInvestigationDevice device = deviceManager.getElectricInvestigationDevice(request.getDeviceId());
            if (device == null) {
                responseObserver.onNext(Response.newBuilder()
                    .setSuccess(false)
                    .setMessage("Device not found")
                    .build());
                responseObserver.onCompleted();
                return;
            }

            ResponseDTO response = device.setAttackAuto(
                request.getDeviceId(),
                String.valueOf(request.getIsCancel())
            );
            
            responseObserver.onNext(Response.newBuilder()
                .setSuccess(response.getOk())
                .setMessage(response.getMsg())
                .build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Error setting attack auto for device {}: {}", request.getDeviceId(), e.getMessage(), e);
            responseObserver.onError(e);
        }
    }

    @Override
    public void getUav(DeviceId request, StreamObserver<Response> responseObserver) {
        try {
            ElectricInvestigationDevice device = deviceManager.getElectricInvestigationDevice(request.getDeviceId());
            if (device == null) {
                responseObserver.onNext(Response.newBuilder()
                    .setSuccess(false)
                    .setMessage("Device not found")
                    .build());
                responseObserver.onCompleted();
                return;
            }

            ResponseDTO response = device.getUav();
            
            responseObserver.onNext(Response.newBuilder()
                .setSuccess(response.getOk())
                .setMessage(String.valueOf(response.getData()))
                .build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Error getting UAV data for device {}: {}", request.getDeviceId(), e.getMessage(), e);
            responseObserver.onError(e);
        }
    }
} 