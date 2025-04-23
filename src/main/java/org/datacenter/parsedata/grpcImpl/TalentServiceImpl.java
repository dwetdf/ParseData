package org.datacenter.parsedata.grpcImpl;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.device.talent.TalentDevice;
import org.datacenter.parsedata.grpc.common.DeviceId;
import org.datacenter.parsedata.grpc.common.Empty;
import org.datacenter.parsedata.grpc.common.Response;
import org.datacenter.parsedata.grpc.talent.*;
import org.datacenter.parsedata.manager.DeviceManager;
import org.springframework.stereotype.Service;
import com.alibaba.fastjson2.JSONObject;

/**
 * 诱骗设备gRPC服务实现
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class TalentServiceImpl extends TalentServiceGrpc.TalentServiceImplBase {
    private final DeviceManager deviceManager;

    /**
     * 获取所有诱骗设备
     */
    @Override
    public void getTalentDevices(Empty request, StreamObserver<DeviceListResponse> responseObserver) {
        try {
            log.info("获取诱骗设备列表");
            var devices = deviceManager.getTalentDevices();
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
            log.info("成功获取 {} 个诱骗设备", devices.size());
        } catch (Exception e) {
            log.error("获取诱骗设备列表失败: {}", e.getMessage(), e);
            responseObserver.onError(e);
        }
    }

    /**
     * 更新连接设置
     */
    @Override
    public void updateConnectSetting(DeceptionRequest request, StreamObserver<Response> responseObserver) {
        try {
            log.info("更新诱骗设备 {} 的连接设置", request.getDeviceId());
            
            TalentDevice device = getTalentDevice(request.getDeviceId());
            String result = device.updateConnectSetting(request.getJsonData());
            boolean isSuccess = "Success".equals(result);
            
            responseObserver.onNext(Response.newBuilder()
                .setSuccess(isSuccess)
                .setMessage(isSuccess ? "成功更新连接设置" : result)
                .build());
            responseObserver.onCompleted();
            
            log.info("诱骗设备 {} 的连接设置更新结果: {}", request.getDeviceId(), result);
        } catch (Exception e) {
            handleError(responseObserver, "更新连接设置失败", e);
        }
    }

    /**
     * 更新命令
     */
    @Override
    public void updateCommand(DeceptionRequest request, StreamObserver<Response> responseObserver) {
        try {
            log.info("更新诱骗设备 {} 的命令", request.getDeviceId());
            
            TalentDevice device = getTalentDevice(request.getDeviceId());
            JSONObject result = device.updateCommand(request.getJsonData());
            boolean isSuccess = result != null && result.getBooleanValue("isSuccess");
            
            responseObserver.onNext(Response.newBuilder()
                .setSuccess(isSuccess)
                .setMessage(isSuccess ? "成功更新命令" : (result != null ? result.toString() : "未知错误"))
                .build());
            responseObserver.onCompleted();
            
            log.info("诱骗设备 {} 的命令更新结果: {}", request.getDeviceId(), result);
        } catch (Exception e) {
            handleError(responseObserver, "更新命令失败", e);
        }
    }

    /**
     * 获取模拟状态
     */
    @Override
    public void getSimulationStatus(DeviceId request, StreamObserver<SimulationStatus> responseObserver) {
        try {
            log.info("获取诱骗设备 {} 的模拟状态", request.getDeviceId());
            
            TalentDevice device = getTalentDevice(request.getDeviceId());
            JSONObject status = device.getSimulationStatus();
            
            SimulationStatus.Builder statusBuilder = SimulationStatus.newBuilder();
            if (status != null) {
                statusBuilder.setSuccess(true)
                            .setStatusData(status.toString());
                log.info("成功获取诱骗设备 {} 的模拟状态", request.getDeviceId());
            } else {
                statusBuilder.setSuccess(false)
                            .setStatusData("{}");
                log.warn("获取诱骗设备 {} 的模拟状态失败", request.getDeviceId());
            }
            
            responseObserver.onNext(statusBuilder.build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("获取模拟状态失败: {}", e.getMessage(), e);
            SimulationStatus errorStatus = SimulationStatus.newBuilder()
                .setSuccess(false)
                .setStatusData("{\"error\": \"" + e.getMessage() + "\"}")
                .build();
            responseObserver.onNext(errorStatus);
            responseObserver.onCompleted();
        }
    }

    /**
     * 发送捕获命令
     */
    @Override
    public void sendCaptureCommand(CaptureRequest request, StreamObserver<Response> responseObserver) {
        try {
            log.info("发送捕获命令到诱骗设备 {}: lat={}, lon={}, alt={}, simLevel={}, captureType={}", 
                    request.getDeviceId(), request.getLatitude(), request.getLongitude(), 
                    request.getAltitude(), request.getSimulationLevel(), request.getCaptureType());
            
            TalentDevice device = getTalentDevice(request.getDeviceId());
            boolean success = device.sendCaptureCommand(
                request.getLatitude(),
                request.getLongitude(),
                request.getAltitude(),
                request.getSimulationLevel(),
                request.getCaptureType()
            );
            
            responseObserver.onNext(Response.newBuilder()
                .setSuccess(success)
                .setMessage(success ? "成功发送捕获命令" : "发送捕获命令失败")
                .build());
            responseObserver.onCompleted();
            
            log.info("捕获命令发送结果: {}", success ? "成功" : "失败");
        } catch (Exception e) {
            handleError(responseObserver, "发送捕获命令失败", e);
        }
    }

    /**
     * 发送驱动角度命令
     */
    @Override
    public void sendDriveAngleCommand(DriveAngleRequest request, StreamObserver<Response> responseObserver) {
        try {
            log.info("发送驱动角度命令到诱骗设备 {}: angle={}", 
                    request.getDeviceId(), request.getAngle());
            
            TalentDevice device = getTalentDevice(request.getDeviceId());
            boolean success = device.sendDriveAngleCommand(request.getAngle());
            
            responseObserver.onNext(Response.newBuilder()
                .setSuccess(success)
                .setMessage(success ? "成功发送驱动角度命令" : "发送驱动角度命令失败")
                .build());
            responseObserver.onCompleted();
            
            log.info("驱动角度命令发送结果: {}", success ? "成功" : "失败");
        } catch (Exception e) {
            handleError(responseObserver, "发送驱动角度命令失败", e);
        }
    }

    /**
     * 发送目标位置引导命令
     */
    @Override
    public void sendBootstrapPositionCommand(PositionRequest request, StreamObserver<Response> responseObserver) {
        try {
            log.info("发送目标位置引导命令到诱骗设备 {}: lat={}, lon={}, alt={}", 
                    request.getDeviceId(), request.getLatitude(), request.getLongitude(), request.getAltitude());
            
            TalentDevice device = getTalentDevice(request.getDeviceId());
            boolean success = device.sendBootstrapPositionCommand(
                request.getLatitude(),
                request.getLongitude(),
                request.getAltitude()
            );
            
            responseObserver.onNext(Response.newBuilder()
                .setSuccess(success)
                .setMessage(success ? "成功发送目标位置引导命令" : "发送目标位置引导命令失败")
                .build());
            responseObserver.onCompleted();
            
            log.info("目标位置引导命令发送结果: {}", success ? "成功" : "失败");
        } catch (Exception e) {
            handleError(responseObserver, "发送目标位置引导命令失败", e);
        }
    }

    /**
     * 发送防御命令
     */
    @Override
    public void sendDefenseCommand(DeviceId request, StreamObserver<Response> responseObserver) {
        try {
            log.info("发送防御命令到诱骗设备 {}", request.getDeviceId());
            
            TalentDevice device = getTalentDevice(request.getDeviceId());
            boolean success = device.sendDefenseCommand();
            
            responseObserver.onNext(Response.newBuilder()
                .setSuccess(success)
                .setMessage(success ? "成功发送防御命令" : "发送防御命令失败")
                .build());
            responseObserver.onCompleted();
            
            log.info("防御命令发送结果: {}", success ? "成功" : "失败");
        } catch (Exception e) {
            handleError(responseObserver, "发送防御命令失败", e);
        }
    }

    /**
     * 发送干扰命令
     */
    @Override
    public void sendInterferenceCommand(DeviceId request, StreamObserver<Response> responseObserver) {
        try {
            log.info("发送干扰命令到诱骗设备 {}", request.getDeviceId());
            
            TalentDevice device = getTalentDevice(request.getDeviceId());
            boolean success = device.sendInterferenceCommand();
            
            responseObserver.onNext(Response.newBuilder()
                .setSuccess(success)
                .setMessage(success ? "成功发送干扰命令" : "发送干扰命令失败")
                .build());
            responseObserver.onCompleted();
            
            log.info("干扰命令发送结果: {}", success ? "成功" : "失败");
        } catch (Exception e) {
            handleError(responseObserver, "发送干扰命令失败", e);
        }
    }

    /**
     * 发送禁飞命令
     */
    @Override
    public void sendNoFlyCommand(DeviceId request, StreamObserver<Response> responseObserver) {
        try {
            log.info("发送禁飞命令到诱骗设备 {}", request.getDeviceId());
            
            TalentDevice device = getTalentDevice(request.getDeviceId());
            boolean success = device.sendNoFlyCommand();
            
            responseObserver.onNext(Response.newBuilder()
                .setSuccess(success)
                .setMessage(success ? "成功发送禁飞命令" : "发送禁飞命令失败")
                .build());
            responseObserver.onCompleted();
            
            log.info("禁飞命令发送结果: {}", success ? "成功" : "失败");
        } catch (Exception e) {
            handleError(responseObserver, "发送禁飞命令失败", e);
        }
    }

    /**
     * 发送功率设置命令
     */
    @Override
    public void sendTransmitPowerCommand(TransmitPowerRequest request, StreamObserver<Response> responseObserver) {
        try {
            log.info("发送功率设置命令到诱骗设备 {}: power={}", 
                    request.getDeviceId(), request.getPower());
            
            TalentDevice device = getTalentDevice(request.getDeviceId());
            boolean success = device.sendTransmitPowerCommand(request.getPower());
            
            responseObserver.onNext(Response.newBuilder()
                .setSuccess(success)
                .setMessage(success ? "成功发送功率设置命令" : "发送功率设置命令失败")
                .build());
            responseObserver.onCompleted();
            
            log.info("功率设置命令发送结果: {}", success ? "成功" : "失败");
        } catch (Exception e) {
            handleError(responseObserver, "发送功率设置命令失败", e);
        }
    }

    /**
     * 停止发射
     */
    @Override
    public void stopLaunch(DeviceId request, StreamObserver<Response> responseObserver) {
        try {
            log.info("发送停止发射命令到诱骗设备 {}", request.getDeviceId());
            
            TalentDevice device = getTalentDevice(request.getDeviceId());
            boolean success = device.stopLaunch();
            
            responseObserver.onNext(Response.newBuilder()
                .setSuccess(success)
                .setMessage(success ? "成功发送停止发射命令" : "发送停止发射命令失败")
                .build());
            responseObserver.onCompleted();
            
            log.info("停止发射命令发送结果: {}", success ? "成功" : "失败");
        } catch (Exception e) {
            handleError(responseObserver, "发送停止发射命令失败", e);
        }
    }

    /**
     * 检查设备是否已连接
     */
    @Override
    public void isConnected(DeviceId request, StreamObserver<ConnectionStatus> responseObserver) {
        try {
            log.info("检查诱骗设备 {} 的连接状态", request.getDeviceId());
            
            TalentDevice device = getTalentDevice(request.getDeviceId());
            boolean connected = device.isConnected();
            
            ConnectionStatus status = ConnectionStatus.newBuilder()
                .setConnected(connected)
                .build();
                
            responseObserver.onNext(status);
            responseObserver.onCompleted();
            
            log.info("诱骗设备 {} 的连接状态: {}", request.getDeviceId(), connected ? "已连接" : "未连接");
        } catch (Exception e) {
            log.error("检查连接状态失败: {}", e.getMessage(), e);
            responseObserver.onError(e);
        }
    }

    /**
     * 获取指定ID的诱骗设备
     * 
     * @param deviceId 设备ID
     * @return 诱骗设备对象
     */
    private TalentDevice getTalentDevice(String deviceId) {
        TalentDevice device = deviceManager.getTalentDevice(deviceId);
        if (device == null) {
            throw new IllegalArgumentException("诱骗设备不存在或ID无效: " + deviceId);
        }
        return device;
    }
    
    /**
     * 处理错误并返回响应
     * 
     * @param responseObserver 响应观察者
     * @param message 错误消息
     * @param e 异常
     */
    private void handleError(StreamObserver<Response> responseObserver, String message, Exception e) {
        log.error(message + ": {}", e.getMessage(), e);
        responseObserver.onNext(Response.newBuilder()
            .setSuccess(false)
            .setMessage(e.getMessage())
            .build());
        responseObserver.onCompleted();
    }
}
