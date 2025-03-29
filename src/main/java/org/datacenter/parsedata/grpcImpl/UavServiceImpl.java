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

    private ElectricInvestigationDevice getDevice() {
        var devices = deviceManager.getElectricInvestigationDevices();
        if (devices.isEmpty()) {
            throw new IllegalStateException("No Electric Investigation device available");
        }
        return devices.get(0);
    }

    @Override
    public void getDeviceList(Empty request, StreamObserver<DeviceListResponse> responseObserver) {
        try {
            ResponseDTO<ArrayNode> response = getDevice().getDeviceList();
            
            DeviceListResponse.Builder builder = DeviceListResponse.newBuilder()
                .setSuccess(response.getOk())
                .setMessage(response.getMsg());

            if (response.getData() != null) {
                for (JsonNode device : response.getData()) {
                    System.out.println(device.toString());
                    DeviceInfo deviceInfo = DeviceInfo.newBuilder()
                        .setDeviceId(device.get("deviceId").asText())
                        .setDeviceName(device.get("deviceName").asText())
                        .build();
                    builder.addDevices(deviceInfo);
                }
            }

            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Error getting device list", e);
            responseObserver.onError(e);
        }
    }

    @Override
    public void getSystemConfig(Empty request, StreamObserver<SystemConfigResponse> responseObserver) {
        try {
            ResponseDTO<JsonNode> response = getDevice().querySystemConfig();
            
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
            log.error("Error getting system config", e);
            responseObserver.onError(e);
        }
    }

    @Override
    public void setDefenseConfig(DefenseConfigRequest request, StreamObserver<Response> responseObserver) {
        try {
            ResponseDTO response = getDevice().setDefenseConfig(
                request.getDefenseDuration(),
                request.getDefenseDelay()
            );
            
            responseObserver.onNext(Response.newBuilder()
                .setSuccess(response.getOk())
                .setMessage(response.getMsg())
                .build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Error setting defense config", e);
            responseObserver.onError(e);
        }
    }

    @Override
    public void setAttackAuto(AttackAutoRequest request, StreamObserver<Response> responseObserver) {
        try {
            ResponseDTO response = getDevice().setAttackAuto(
                request.getDeviceId(),
                String.valueOf(request.getIsCancel())
            );
            
            responseObserver.onNext(Response.newBuilder()
                .setSuccess(response.getOk())
                .setMessage(response.getMsg())
                .build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Error setting attack auto", e);
            responseObserver.onError(e);
        }
    }

    @Override
    public void getUav(DeviceId request, StreamObserver<Response> responseObserver) {
        try {
            ResponseDTO response = getDevice().getUav();
            
            responseObserver.onNext(Response.newBuilder()
                .setSuccess(response.getOk())
                .setMessage(String.valueOf(response.getData()))
                .build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Error getting UAV data", e);
            responseObserver.onError(e);
        }
    }
} 