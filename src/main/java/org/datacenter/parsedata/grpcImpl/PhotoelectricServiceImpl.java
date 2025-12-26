package org.datacenter.parsedata.grpcImpl;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.device.photoelectric.PhotoelectricDevice;
import org.datacenter.parsedata.grpc.common.DeviceId;
import org.datacenter.parsedata.grpc.common.Empty;
import org.datacenter.parsedata.grpc.common.Response;
import org.datacenter.parsedata.grpc.photoelectric.*;
import org.datacenter.parsedata.manager.DeviceManager;
import org.springframework.stereotype.Service;
/**
 * @author : [dou427]
 * @description : grpc光电服务实现类
 */

@Service
@Slf4j
@RequiredArgsConstructor
public class PhotoelectricServiceImpl extends PhotoelectricServiceGrpc.PhotoelectricServiceImplBase {
    private final DeviceManager deviceManager;

    @Override
    public void getPhotoelectricDevices(Empty request, StreamObserver<DeviceList> responseObserver) {
        try {
            var devices = deviceManager.getPhotoelectricDevices();
            var builder = DeviceList.newBuilder();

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
            log.error("Error getting photoelectric devices", e);
            responseObserver.onError(e);
        }
    }

    @Override
    public void initNorth(InitNorthRequest request, StreamObserver<Response> responseObserver) {
        try {
            PhotoelectricDevice device = getPhotoelectricDevice(request.getDeviceId());
            device.initNorth(
                    request.getAzimuthDeflection()
            );
            responseObserver.onNext(Response.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleError(responseObserver, "Error init device", e);
        }
    }

    @Override
    public void setTargetParameters(TargetParameters request, StreamObserver<Response> responseObserver) {
        try {
            PhotoelectricDevice device = getPhotoelectricDevice(request.getDeviceId());
            device.setTargetParameters(request.getDistance(), request.getAzimuth(), request.getPitch());
            responseObserver.onNext(Response.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleError(responseObserver, "Error setting target parameters", e);
        }
    }

    @Override
    public void setCorrections(Corrections request, StreamObserver<Response> responseObserver) {
        try {
            PhotoelectricDevice device = getPhotoelectricDevice(request.getDeviceId());
            device.setCorrections(
                request.getAzimuthCorrection(),
                request.getPitchCorrection()
            );

            responseObserver.onNext(Response.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleError(responseObserver, "Error setting corrections", e);
        }
    }

    @Override
    public void setNavigationParameters(NavigationParameters request, StreamObserver<Response> responseObserver) {
        try {
            PhotoelectricDevice device = getPhotoelectricDevice(request.getDeviceId());
            device.setNavigationParameters(request.getAngle(), request.getNumber());
            responseObserver.onNext(Response.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleError(responseObserver, "Error setting navigation parameters", e);
        }
    }

    @Override
    public void controlServo(ServoControl request, StreamObserver<Response> responseObserver) {
        try {
            PhotoelectricDevice device = getPhotoelectricDevice(request.getDeviceId());
            device.controlServo(request.getIsOn());
            responseObserver.onNext(Response.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleError(responseObserver, "Error controlling servo", e);
        }
    }

    @Override
    public void setWorkMode(WorkMode request, StreamObserver<Response> responseObserver) {
        try {
            PhotoelectricDevice device = getPhotoelectricDevice(request.getDeviceId());
            device.setWorkMode(request.getIsAuto());
            responseObserver.onNext(Response.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleError(responseObserver, "Error setting work mode", e);
        }
    }
    // 红外电源控制
    @Override
    public void setIRPower(PowerControl request, StreamObserver<Response> responseObserver) {
        try {
            PhotoelectricDevice device = getPhotoelectricDevice(request.getDeviceId());
            device.setIRPower(request.getIsOn());
            responseObserver.onNext(Response.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleError(responseObserver, "Error setting IR power", e);
        }
    }
    // 激光电源控制
    @Override
    public void setLaserPower(PowerControl request, StreamObserver<Response> responseObserver) {
        try {
            PhotoelectricDevice device = getPhotoelectricDevice(request.getDeviceId());
            device.setLaserPower(request.getIsOn());
            responseObserver.onNext(Response.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleError(responseObserver, "Error setting laser power", e);
        }
    }
    // 激光能量设定
    @Override
    public void setLaserEnergy(LaserEnergy request, StreamObserver<Response> responseObserver) {
        try {
            PhotoelectricDevice device = getPhotoelectricDevice(request.getDeviceId());
            device.setLaserEnergy(request.getType());
            responseObserver.onNext(Response.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleError(responseObserver, "Error setting laser energy", e);
        }
    }

    @Override
    public void launchOrStop(LaunchControl request, StreamObserver<Response> responseObserver) {
        try {
            PhotoelectricDevice device = getPhotoelectricDevice(request.getDeviceId());
            device.launchOrStop(request.getIsLaunch());
            responseObserver.onNext(Response.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleError(responseObserver, "Error in launch/stop operation", e);
        }
    }

    @Override
    public void setZeroPosition(DeviceId request, StreamObserver<Response> responseObserver) {
        try {
            PhotoelectricDevice device = getPhotoelectricDevice(request.getDeviceId());
            device.setZeroPosition();
            responseObserver.onNext(Response.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleError(responseObserver, "Error setting zero position", e);
        }
    }

    @Override
    public void setTrackingMode(TrackingMode request, StreamObserver<Response> responseObserver) {
        try {
            PhotoelectricDevice device = getPhotoelectricDevice(request.getDeviceId());
            device.setTrackingMode(request.getIsTracking());
            responseObserver.onNext(Response.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleError(responseObserver, "Error setting tracking mode", e);
        }
    }

    @Override
    public void setCaptureMode(CaptureMode request, StreamObserver<Response> responseObserver) {
        try {
            PhotoelectricDevice device = getPhotoelectricDevice(request.getDeviceId());
            device.setCaptureMode(request.getIsCapture());
            responseObserver.onNext(Response.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleError(responseObserver, "Error setting capture mode", e);
        }
    }
    //雷达引导
    @Override
    public void setRadarGuidanceMode(RadarGuidanceParameters request, StreamObserver<Response> responseObserver) {
        try {
            PhotoelectricDevice device = getPhotoelectricDevice(request.getDeviceId());
            device.setRadarGuidanceMode(
                request.getTargetDistance(),
                request.getTargetAzimuth(),
                request.getTargetElevation()
            );
            responseObserver.onNext(Response.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleError(responseObserver, "Error setting guidance mode", e);
        }
    }
    //融合引导
    @Override
    public void setMixGuidanceMode(MixGuidanceParameters request, StreamObserver<Response> responseObserver) {
        try {
            PhotoelectricDevice device = getPhotoelectricDevice(request.getDeviceId());
            device.setMixGuidanceMode(
                    request.getTargetDistance(),
                    request.getTargetAzimuth(),
                    request.getTargetElevation()
            );
            responseObserver.onNext(Response.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleError(responseObserver, "Error setting guidance mode", e);
        }
    }
    @Override
    public void cancelGuidanceMode(DeviceId request, StreamObserver<Response> responseObserver) {
        try {
            PhotoelectricDevice device = getPhotoelectricDevice(request.getDeviceId());
            device.cancelGuidanceMode();
            responseObserver.onNext(Response.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleError(responseObserver, "Error canceling guidance mode", e);
        }
    }

    @Override
    public void manipulate(ManipulateCommand request, StreamObserver<Response> responseObserver) {
        try {
            PhotoelectricDevice device = getPhotoelectricDevice(request.getDeviceId());
            device.manipulate(request.getType(), request.getPressType());
            responseObserver.onNext(Response.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleError(responseObserver, "Error in manipulation command", e);
        }
    }

    @Override
    public void setChannel(ChannelControl request, StreamObserver<Response> responseObserver) {
        try {
            PhotoelectricDevice device = getPhotoelectricDevice(request.getDeviceId());
            device.setChannel(request.getIsTv());
            responseObserver.onNext(Response.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleError(responseObserver, "Error setting channel", e);
        }
    }

    @Override
    public void setTargetPolarity(PolarityControl request, StreamObserver<Response> responseObserver) {
        try {
            PhotoelectricDevice device = getPhotoelectricDevice(request.getDeviceId());
            device.setTargetPolarity(request.getIsWhite());
            responseObserver.onNext(Response.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleError(responseObserver, "Error setting target polarity", e);
        }
    }

    @Override
    public void setIRPolarity(PolarityControl request, StreamObserver<Response> responseObserver) {
        try {
            PhotoelectricDevice device = getPhotoelectricDevice(request.getDeviceId());
            device.setIRPolarity(request.getIsWhite());
            responseObserver.onNext(Response.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleError(responseObserver, "Error setting IR polarity", e);
        }
    }

    @Override
    public void getAngleData(AngleRequest request, StreamObserver<AngleData> responseObserver) {
        try {
            PhotoelectricDevice device = getPhotoelectricDevice(request.getDeviceId());
            double[] angles = device.getAngleData();

            AngleData.Builder builder = AngleData.newBuilder()
                    .setDeviceId(request.getDeviceId());

            if (angles != null && angles.length >= 2) {
                builder.setAzimuthAngle(angles[1])
                       .setPitchAngle(angles[0]);
            }
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Error getting AngleData for device {}: {}", request.getDeviceId(), e.getMessage(), e);
            responseObserver.onError(e);
        }
    }

    private PhotoelectricDevice getPhotoelectricDevice(String deviceId) {
        return deviceManager.getPhotoelectricDevice(deviceId);
    }

    private void handleError(StreamObserver<Response> responseObserver, String message, Exception e) {
        log.error(message, e);
        responseObserver.onNext(Response.newBuilder()
            .setSuccess(false)
            .setMessage(e.getMessage())
            .build());
        responseObserver.onCompleted();
    }
}
