package org.datacenter.parsedata.grpcImpl;

import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.grpc.camera.CameraServiceGrpc;
import org.datacenter.parsedata.grpc.camera.DeviceListResponse;
import org.datacenter.parsedata.grpc.camera.DeviceInfo;
import org.datacenter.parsedata.grpc.common.Empty;
import org.datacenter.parsedata.manager.DeviceManager;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CameraServiceImpl extends CameraServiceGrpc.CameraServiceImplBase {

    private final DeviceManager deviceManager;

    public CameraServiceImpl(DeviceManager deviceManager) {
        this.deviceManager = deviceManager;
    }

    @Override
    public void getCameraDevices(Empty request, StreamObserver<DeviceListResponse> responseObserver) {
        try {
            var devices = deviceManager.getCameraDevices();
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
            log.error("Error getting camera devices", e);
            responseObserver.onError(e);
        }
    }
}
