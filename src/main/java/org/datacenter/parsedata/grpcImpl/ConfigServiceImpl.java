package org.datacenter.parsedata.grpcImpl;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.config.DeviceConfig;
import org.datacenter.parsedata.grpc.config.ConfigServiceGrpc;
import org.datacenter.parsedata.grpc.config.Device;
import org.datacenter.parsedata.grpc.common.DeviceId;
import org.datacenter.parsedata.grpc.common.Empty;
import org.datacenter.parsedata.grpc.common.Response;
import org.datacenter.parsedata.service.ConfigManagementService;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;
/**
 * @author : [dou427]
 * @description : grpc配置服务实现类
 */

@Service
@Slf4j
@RequiredArgsConstructor
public class ConfigServiceImpl extends ConfigServiceGrpc.ConfigServiceImplBase {
    private final ConfigManagementService configManagementService;

    @Override
    public void getConfig(Empty request, StreamObserver<org.datacenter.parsedata.grpc.config.DeviceConfig> responseObserver) {
        try {
            DeviceConfig config = configManagementService.readConfig();
            org.datacenter.parsedata.grpc.config.DeviceConfig grpcConfig = convertToGrpcConfig(config);
            responseObserver.onNext(grpcConfig);
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Error getting config", e);
            responseObserver.onError(e);
        }
    }

//    @Override
//    public void updateConfig(org.datacenter.parsedata.grpc.config.DeviceConfig request, StreamObserver<Response> responseObserver) {
//        try {
//            DeviceConfig config = convertFromGrpcConfig(request);
//            configManagementService.updateConfig(config);
//            responseObserver.onNext(Response.newBuilder().setSuccess(true).build());
//            responseObserver.onCompleted();
//        } catch (Exception e) {
//            log.error("Error updating config", e);
//            responseObserver.onNext(Response.newBuilder().setSuccess(false).setMessage(e.getMessage()).build());
//            responseObserver.onCompleted();
//        }
//    }

    @Override
    public void addDevices(org.datacenter.parsedata.grpc.config.DeviceConfig request, StreamObserver<Response> responseObserver) {
        try {
            DeviceConfig config = convertFromGrpcConfig(request);
            configManagementService.updateConfig(config);
            responseObserver.onNext(Response.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Error adding devices", e);
            responseObserver.onNext(Response.newBuilder().setSuccess(false).setMessage(e.getMessage()).build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void addDevice(Device request, StreamObserver<Response> responseObserver) {
        try {
            DeviceConfig.DeviceProperties deviceProperties = convertFromGrpcDevice(request);
            DeviceConfig config = new DeviceConfig();
            config.setDevices(java.util.Collections.singletonList(deviceProperties));
            configManagementService.updateConfig(config);
            responseObserver.onNext(Response.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Error adding device", e);
            responseObserver.onNext(Response.newBuilder().setSuccess(false).setMessage(e.getMessage()).build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void removeDevice(DeviceId request, StreamObserver<Response> responseObserver) {
        try {
            configManagementService.removeDevice(request.getDeviceId());
            responseObserver.onNext(Response.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Error removing device", e);
            responseObserver.onNext(Response.newBuilder().setSuccess(false).setMessage(e.getMessage()).build());
            responseObserver.onCompleted();
        }
    }

    private org.datacenter.parsedata.grpc.config.DeviceConfig convertToGrpcConfig(DeviceConfig config) {
        return org.datacenter.parsedata.grpc.config.DeviceConfig.newBuilder()
                .addAllDevices(config.getDevices().stream()
                        .map(this::convertToGrpcDevice)
                        .collect(Collectors.toList()))
                .build();
    }

    private Device convertToGrpcDevice(DeviceConfig.DeviceProperties device) {
        Device.Builder builder = Device.newBuilder();
        
        if (device.getDeviceId() != null) {
            builder.setDeviceId(device.getDeviceId());
        }
        if (device.getDeviceName() != null) {
            builder.setDeviceName(device.getDeviceName());
        }
        if (device.getDeviceType() != null) {
            builder.setDeviceType(device.getDeviceType());
        }
        if (device.getIpAddress() != null) {
            builder.setIpAddress(device.getIpAddress());
        }
        if (device.getPort() != 0) {  // assuming 0 is default/unset value
            builder.setPort(device.getPort());
        }
        if (device.getProtocolType() != null) {
            builder.setProtocolType(device.getProtocolType());
        }
        if (device.getMainStreamUrl() != null) {
            builder.setMainStreamUrl(device.getMainStreamUrl());
        }
        if (device.getVisibleLightUrl() != null) {
            builder.setVisibleLightUrl(device.getVisibleLightUrl());
        }
        if (device.getUsername() != null) {
            builder.setUsername(device.getUsername());
        }
        if (device.getPassword() != null) {
            builder.setPassword(device.getPassword());
        }
        if (device.getApiBaseUrl() != null) {
            builder.setApiBaseUrl(device.getApiBaseUrl());
        }
        
        return builder.build();
    }

    private DeviceConfig convertFromGrpcConfig(org.datacenter.parsedata.grpc.config.DeviceConfig grpcConfig) {
        DeviceConfig config = new DeviceConfig();
        config.setDevices(grpcConfig.getDevicesList().stream()
                .map(this::convertFromGrpcDevice)
                .collect(Collectors.toList()));
        return config;
    }

    private DeviceConfig.DeviceProperties convertFromGrpcDevice(Device grpcDevice) {
        DeviceConfig.DeviceProperties device = new DeviceConfig.DeviceProperties();
        device.setDeviceId(grpcDevice.getDeviceId());
        device.setDeviceName(grpcDevice.getDeviceName());
        device.setDeviceType(grpcDevice.getDeviceType());
        device.setIpAddress(grpcDevice.getIpAddress());
        device.setPort(grpcDevice.getPort());
        device.setProtocolType(grpcDevice.getProtocolType());
        device.setMainStreamUrl(grpcDevice.getMainStreamUrl());
        device.setVisibleLightUrl(grpcDevice.getVisibleLightUrl());
        device.setUsername(grpcDevice.getUsername());
        device.setPassword(grpcDevice.getPassword());
        device.setApiBaseUrl(grpcDevice.getApiBaseUrl());
        return device;
    }
}
