package org.datacenter.parsedata.grpc.talent;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.51.0)",
    comments = "Source: talent.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class TalentServiceGrpc {

  private TalentServiceGrpc() {}

  public static final String SERVICE_NAME = "talent.TalentService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.Empty,
      org.datacenter.parsedata.grpc.talent.DeviceListResponse> getGetTalentDevicesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetTalentDevices",
      requestType = org.datacenter.parsedata.grpc.common.Empty.class,
      responseType = org.datacenter.parsedata.grpc.talent.DeviceListResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.Empty,
      org.datacenter.parsedata.grpc.talent.DeviceListResponse> getGetTalentDevicesMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.Empty, org.datacenter.parsedata.grpc.talent.DeviceListResponse> getGetTalentDevicesMethod;
    if ((getGetTalentDevicesMethod = TalentServiceGrpc.getGetTalentDevicesMethod) == null) {
      synchronized (TalentServiceGrpc.class) {
        if ((getGetTalentDevicesMethod = TalentServiceGrpc.getGetTalentDevicesMethod) == null) {
          TalentServiceGrpc.getGetTalentDevicesMethod = getGetTalentDevicesMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.common.Empty, org.datacenter.parsedata.grpc.talent.DeviceListResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetTalentDevices"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Empty.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.talent.DeviceListResponse.getDefaultInstance()))
              .setSchemaDescriptor(new TalentServiceMethodDescriptorSupplier("GetTalentDevices"))
              .build();
        }
      }
    }
    return getGetTalentDevicesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.talent.DeceptionRequest,
      org.datacenter.parsedata.grpc.common.Response> getUpdateConnectSettingMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "UpdateConnectSetting",
      requestType = org.datacenter.parsedata.grpc.talent.DeceptionRequest.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.talent.DeceptionRequest,
      org.datacenter.parsedata.grpc.common.Response> getUpdateConnectSettingMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.talent.DeceptionRequest, org.datacenter.parsedata.grpc.common.Response> getUpdateConnectSettingMethod;
    if ((getUpdateConnectSettingMethod = TalentServiceGrpc.getUpdateConnectSettingMethod) == null) {
      synchronized (TalentServiceGrpc.class) {
        if ((getUpdateConnectSettingMethod = TalentServiceGrpc.getUpdateConnectSettingMethod) == null) {
          TalentServiceGrpc.getUpdateConnectSettingMethod = getUpdateConnectSettingMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.talent.DeceptionRequest, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "UpdateConnectSetting"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.talent.DeceptionRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new TalentServiceMethodDescriptorSupplier("UpdateConnectSetting"))
              .build();
        }
      }
    }
    return getUpdateConnectSettingMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.talent.DeceptionRequest,
      org.datacenter.parsedata.grpc.common.Response> getUpdateCommandMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "UpdateCommand",
      requestType = org.datacenter.parsedata.grpc.talent.DeceptionRequest.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.talent.DeceptionRequest,
      org.datacenter.parsedata.grpc.common.Response> getUpdateCommandMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.talent.DeceptionRequest, org.datacenter.parsedata.grpc.common.Response> getUpdateCommandMethod;
    if ((getUpdateCommandMethod = TalentServiceGrpc.getUpdateCommandMethod) == null) {
      synchronized (TalentServiceGrpc.class) {
        if ((getUpdateCommandMethod = TalentServiceGrpc.getUpdateCommandMethod) == null) {
          TalentServiceGrpc.getUpdateCommandMethod = getUpdateCommandMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.talent.DeceptionRequest, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "UpdateCommand"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.talent.DeceptionRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new TalentServiceMethodDescriptorSupplier("UpdateCommand"))
              .build();
        }
      }
    }
    return getUpdateCommandMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.talent.SimulationStatus> getGetSimulationStatusMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetSimulationStatus",
      requestType = org.datacenter.parsedata.grpc.common.DeviceId.class,
      responseType = org.datacenter.parsedata.grpc.talent.SimulationStatus.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.talent.SimulationStatus> getGetSimulationStatusMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.talent.SimulationStatus> getGetSimulationStatusMethod;
    if ((getGetSimulationStatusMethod = TalentServiceGrpc.getGetSimulationStatusMethod) == null) {
      synchronized (TalentServiceGrpc.class) {
        if ((getGetSimulationStatusMethod = TalentServiceGrpc.getGetSimulationStatusMethod) == null) {
          TalentServiceGrpc.getGetSimulationStatusMethod = getGetSimulationStatusMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.talent.SimulationStatus>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetSimulationStatus"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.DeviceId.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.talent.SimulationStatus.getDefaultInstance()))
              .setSchemaDescriptor(new TalentServiceMethodDescriptorSupplier("GetSimulationStatus"))
              .build();
        }
      }
    }
    return getGetSimulationStatusMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.talent.CaptureRequest,
      org.datacenter.parsedata.grpc.common.Response> getSendCaptureCommandMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SendCaptureCommand",
      requestType = org.datacenter.parsedata.grpc.talent.CaptureRequest.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.talent.CaptureRequest,
      org.datacenter.parsedata.grpc.common.Response> getSendCaptureCommandMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.talent.CaptureRequest, org.datacenter.parsedata.grpc.common.Response> getSendCaptureCommandMethod;
    if ((getSendCaptureCommandMethod = TalentServiceGrpc.getSendCaptureCommandMethod) == null) {
      synchronized (TalentServiceGrpc.class) {
        if ((getSendCaptureCommandMethod = TalentServiceGrpc.getSendCaptureCommandMethod) == null) {
          TalentServiceGrpc.getSendCaptureCommandMethod = getSendCaptureCommandMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.talent.CaptureRequest, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SendCaptureCommand"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.talent.CaptureRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new TalentServiceMethodDescriptorSupplier("SendCaptureCommand"))
              .build();
        }
      }
    }
    return getSendCaptureCommandMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.talent.DriveAngleRequest,
      org.datacenter.parsedata.grpc.common.Response> getSendDriveAngleCommandMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SendDriveAngleCommand",
      requestType = org.datacenter.parsedata.grpc.talent.DriveAngleRequest.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.talent.DriveAngleRequest,
      org.datacenter.parsedata.grpc.common.Response> getSendDriveAngleCommandMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.talent.DriveAngleRequest, org.datacenter.parsedata.grpc.common.Response> getSendDriveAngleCommandMethod;
    if ((getSendDriveAngleCommandMethod = TalentServiceGrpc.getSendDriveAngleCommandMethod) == null) {
      synchronized (TalentServiceGrpc.class) {
        if ((getSendDriveAngleCommandMethod = TalentServiceGrpc.getSendDriveAngleCommandMethod) == null) {
          TalentServiceGrpc.getSendDriveAngleCommandMethod = getSendDriveAngleCommandMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.talent.DriveAngleRequest, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SendDriveAngleCommand"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.talent.DriveAngleRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new TalentServiceMethodDescriptorSupplier("SendDriveAngleCommand"))
              .build();
        }
      }
    }
    return getSendDriveAngleCommandMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.talent.PositionRequest,
      org.datacenter.parsedata.grpc.common.Response> getSendBootstrapPositionCommandMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SendBootstrapPositionCommand",
      requestType = org.datacenter.parsedata.grpc.talent.PositionRequest.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.talent.PositionRequest,
      org.datacenter.parsedata.grpc.common.Response> getSendBootstrapPositionCommandMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.talent.PositionRequest, org.datacenter.parsedata.grpc.common.Response> getSendBootstrapPositionCommandMethod;
    if ((getSendBootstrapPositionCommandMethod = TalentServiceGrpc.getSendBootstrapPositionCommandMethod) == null) {
      synchronized (TalentServiceGrpc.class) {
        if ((getSendBootstrapPositionCommandMethod = TalentServiceGrpc.getSendBootstrapPositionCommandMethod) == null) {
          TalentServiceGrpc.getSendBootstrapPositionCommandMethod = getSendBootstrapPositionCommandMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.talent.PositionRequest, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SendBootstrapPositionCommand"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.talent.PositionRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new TalentServiceMethodDescriptorSupplier("SendBootstrapPositionCommand"))
              .build();
        }
      }
    }
    return getSendBootstrapPositionCommandMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.common.Response> getSendDefenseCommandMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SendDefenseCommand",
      requestType = org.datacenter.parsedata.grpc.common.DeviceId.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.common.Response> getSendDefenseCommandMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.common.Response> getSendDefenseCommandMethod;
    if ((getSendDefenseCommandMethod = TalentServiceGrpc.getSendDefenseCommandMethod) == null) {
      synchronized (TalentServiceGrpc.class) {
        if ((getSendDefenseCommandMethod = TalentServiceGrpc.getSendDefenseCommandMethod) == null) {
          TalentServiceGrpc.getSendDefenseCommandMethod = getSendDefenseCommandMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SendDefenseCommand"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.DeviceId.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new TalentServiceMethodDescriptorSupplier("SendDefenseCommand"))
              .build();
        }
      }
    }
    return getSendDefenseCommandMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.common.Response> getSendInterferenceCommandMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SendInterferenceCommand",
      requestType = org.datacenter.parsedata.grpc.common.DeviceId.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.common.Response> getSendInterferenceCommandMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.common.Response> getSendInterferenceCommandMethod;
    if ((getSendInterferenceCommandMethod = TalentServiceGrpc.getSendInterferenceCommandMethod) == null) {
      synchronized (TalentServiceGrpc.class) {
        if ((getSendInterferenceCommandMethod = TalentServiceGrpc.getSendInterferenceCommandMethod) == null) {
          TalentServiceGrpc.getSendInterferenceCommandMethod = getSendInterferenceCommandMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SendInterferenceCommand"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.DeviceId.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new TalentServiceMethodDescriptorSupplier("SendInterferenceCommand"))
              .build();
        }
      }
    }
    return getSendInterferenceCommandMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.common.Response> getSendNoFlyCommandMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SendNoFlyCommand",
      requestType = org.datacenter.parsedata.grpc.common.DeviceId.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.common.Response> getSendNoFlyCommandMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.common.Response> getSendNoFlyCommandMethod;
    if ((getSendNoFlyCommandMethod = TalentServiceGrpc.getSendNoFlyCommandMethod) == null) {
      synchronized (TalentServiceGrpc.class) {
        if ((getSendNoFlyCommandMethod = TalentServiceGrpc.getSendNoFlyCommandMethod) == null) {
          TalentServiceGrpc.getSendNoFlyCommandMethod = getSendNoFlyCommandMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SendNoFlyCommand"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.DeviceId.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new TalentServiceMethodDescriptorSupplier("SendNoFlyCommand"))
              .build();
        }
      }
    }
    return getSendNoFlyCommandMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.talent.TransmitPowerRequest,
      org.datacenter.parsedata.grpc.common.Response> getSendTransmitPowerCommandMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SendTransmitPowerCommand",
      requestType = org.datacenter.parsedata.grpc.talent.TransmitPowerRequest.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.talent.TransmitPowerRequest,
      org.datacenter.parsedata.grpc.common.Response> getSendTransmitPowerCommandMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.talent.TransmitPowerRequest, org.datacenter.parsedata.grpc.common.Response> getSendTransmitPowerCommandMethod;
    if ((getSendTransmitPowerCommandMethod = TalentServiceGrpc.getSendTransmitPowerCommandMethod) == null) {
      synchronized (TalentServiceGrpc.class) {
        if ((getSendTransmitPowerCommandMethod = TalentServiceGrpc.getSendTransmitPowerCommandMethod) == null) {
          TalentServiceGrpc.getSendTransmitPowerCommandMethod = getSendTransmitPowerCommandMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.talent.TransmitPowerRequest, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SendTransmitPowerCommand"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.talent.TransmitPowerRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new TalentServiceMethodDescriptorSupplier("SendTransmitPowerCommand"))
              .build();
        }
      }
    }
    return getSendTransmitPowerCommandMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.common.Response> getStopLaunchMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "StopLaunch",
      requestType = org.datacenter.parsedata.grpc.common.DeviceId.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.common.Response> getStopLaunchMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.common.Response> getStopLaunchMethod;
    if ((getStopLaunchMethod = TalentServiceGrpc.getStopLaunchMethod) == null) {
      synchronized (TalentServiceGrpc.class) {
        if ((getStopLaunchMethod = TalentServiceGrpc.getStopLaunchMethod) == null) {
          TalentServiceGrpc.getStopLaunchMethod = getStopLaunchMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "StopLaunch"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.DeviceId.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new TalentServiceMethodDescriptorSupplier("StopLaunch"))
              .build();
        }
      }
    }
    return getStopLaunchMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.talent.ConnectionStatus> getIsConnectedMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "IsConnected",
      requestType = org.datacenter.parsedata.grpc.common.DeviceId.class,
      responseType = org.datacenter.parsedata.grpc.talent.ConnectionStatus.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.talent.ConnectionStatus> getIsConnectedMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.talent.ConnectionStatus> getIsConnectedMethod;
    if ((getIsConnectedMethod = TalentServiceGrpc.getIsConnectedMethod) == null) {
      synchronized (TalentServiceGrpc.class) {
        if ((getIsConnectedMethod = TalentServiceGrpc.getIsConnectedMethod) == null) {
          TalentServiceGrpc.getIsConnectedMethod = getIsConnectedMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.talent.ConnectionStatus>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "IsConnected"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.DeviceId.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.talent.ConnectionStatus.getDefaultInstance()))
              .setSchemaDescriptor(new TalentServiceMethodDescriptorSupplier("IsConnected"))
              .build();
        }
      }
    }
    return getIsConnectedMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static TalentServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<TalentServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<TalentServiceStub>() {
        @java.lang.Override
        public TalentServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new TalentServiceStub(channel, callOptions);
        }
      };
    return TalentServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static TalentServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<TalentServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<TalentServiceBlockingStub>() {
        @java.lang.Override
        public TalentServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new TalentServiceBlockingStub(channel, callOptions);
        }
      };
    return TalentServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static TalentServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<TalentServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<TalentServiceFutureStub>() {
        @java.lang.Override
        public TalentServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new TalentServiceFutureStub(channel, callOptions);
        }
      };
    return TalentServiceFutureStub.newStub(factory, channel);
  }

  /**
   */
  public static abstract class TalentServiceImplBase implements io.grpc.BindableService {

    /**
     * <pre>
     * 获取所有诱骗设备
     * </pre>
     */
    public void getTalentDevices(org.datacenter.parsedata.grpc.common.Empty request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.talent.DeviceListResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetTalentDevicesMethod(), responseObserver);
    }

    /**
     * <pre>
     * 更新连接设置
     * </pre>
     */
    public void updateConnectSetting(org.datacenter.parsedata.grpc.talent.DeceptionRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getUpdateConnectSettingMethod(), responseObserver);
    }

    /**
     * <pre>
     * 更新命令
     * </pre>
     */
    public void updateCommand(org.datacenter.parsedata.grpc.talent.DeceptionRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getUpdateCommandMethod(), responseObserver);
    }

    /**
     * <pre>
     * 获取模拟状态
     * </pre>
     */
    public void getSimulationStatus(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.talent.SimulationStatus> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetSimulationStatusMethod(), responseObserver);
    }

    /**
     * <pre>
     * 发送捕获命令
     * </pre>
     */
    public void sendCaptureCommand(org.datacenter.parsedata.grpc.talent.CaptureRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSendCaptureCommandMethod(), responseObserver);
    }

    /**
     * <pre>
     * 发送驱动角度命令
     * </pre>
     */
    public void sendDriveAngleCommand(org.datacenter.parsedata.grpc.talent.DriveAngleRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSendDriveAngleCommandMethod(), responseObserver);
    }

    /**
     * <pre>
     * 发送目标位置引导命令
     * </pre>
     */
    public void sendBootstrapPositionCommand(org.datacenter.parsedata.grpc.talent.PositionRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSendBootstrapPositionCommandMethod(), responseObserver);
    }

    /**
     * <pre>
     * 发送防御命令
     * </pre>
     */
    public void sendDefenseCommand(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSendDefenseCommandMethod(), responseObserver);
    }

    /**
     * <pre>
     * 发送干扰命令
     * </pre>
     */
    public void sendInterferenceCommand(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSendInterferenceCommandMethod(), responseObserver);
    }

    /**
     * <pre>
     * 发送禁飞命令
     * </pre>
     */
    public void sendNoFlyCommand(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSendNoFlyCommandMethod(), responseObserver);
    }

    /**
     * <pre>
     * 发送功率设置命令
     * </pre>
     */
    public void sendTransmitPowerCommand(org.datacenter.parsedata.grpc.talent.TransmitPowerRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSendTransmitPowerCommandMethod(), responseObserver);
    }

    /**
     * <pre>
     * 停止发射
     * </pre>
     */
    public void stopLaunch(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getStopLaunchMethod(), responseObserver);
    }

    /**
     * <pre>
     * 检查设备是否已连接
     * </pre>
     */
    public void isConnected(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.talent.ConnectionStatus> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getIsConnectedMethod(), responseObserver);
    }

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
          .addMethod(
            getGetTalentDevicesMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.common.Empty,
                org.datacenter.parsedata.grpc.talent.DeviceListResponse>(
                  this, METHODID_GET_TALENT_DEVICES)))
          .addMethod(
            getUpdateConnectSettingMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.talent.DeceptionRequest,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_UPDATE_CONNECT_SETTING)))
          .addMethod(
            getUpdateCommandMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.talent.DeceptionRequest,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_UPDATE_COMMAND)))
          .addMethod(
            getGetSimulationStatusMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.common.DeviceId,
                org.datacenter.parsedata.grpc.talent.SimulationStatus>(
                  this, METHODID_GET_SIMULATION_STATUS)))
          .addMethod(
            getSendCaptureCommandMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.talent.CaptureRequest,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SEND_CAPTURE_COMMAND)))
          .addMethod(
            getSendDriveAngleCommandMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.talent.DriveAngleRequest,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SEND_DRIVE_ANGLE_COMMAND)))
          .addMethod(
            getSendBootstrapPositionCommandMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.talent.PositionRequest,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SEND_BOOTSTRAP_POSITION_COMMAND)))
          .addMethod(
            getSendDefenseCommandMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.common.DeviceId,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SEND_DEFENSE_COMMAND)))
          .addMethod(
            getSendInterferenceCommandMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.common.DeviceId,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SEND_INTERFERENCE_COMMAND)))
          .addMethod(
            getSendNoFlyCommandMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.common.DeviceId,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SEND_NO_FLY_COMMAND)))
          .addMethod(
            getSendTransmitPowerCommandMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.talent.TransmitPowerRequest,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SEND_TRANSMIT_POWER_COMMAND)))
          .addMethod(
            getStopLaunchMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.common.DeviceId,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_STOP_LAUNCH)))
          .addMethod(
            getIsConnectedMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.common.DeviceId,
                org.datacenter.parsedata.grpc.talent.ConnectionStatus>(
                  this, METHODID_IS_CONNECTED)))
          .build();
    }
  }

  /**
   */
  public static final class TalentServiceStub extends io.grpc.stub.AbstractAsyncStub<TalentServiceStub> {
    private TalentServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected TalentServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new TalentServiceStub(channel, callOptions);
    }

    /**
     * <pre>
     * 获取所有诱骗设备
     * </pre>
     */
    public void getTalentDevices(org.datacenter.parsedata.grpc.common.Empty request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.talent.DeviceListResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetTalentDevicesMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 更新连接设置
     * </pre>
     */
    public void updateConnectSetting(org.datacenter.parsedata.grpc.talent.DeceptionRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getUpdateConnectSettingMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 更新命令
     * </pre>
     */
    public void updateCommand(org.datacenter.parsedata.grpc.talent.DeceptionRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getUpdateCommandMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 获取模拟状态
     * </pre>
     */
    public void getSimulationStatus(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.talent.SimulationStatus> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetSimulationStatusMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 发送捕获命令
     * </pre>
     */
    public void sendCaptureCommand(org.datacenter.parsedata.grpc.talent.CaptureRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSendCaptureCommandMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 发送驱动角度命令
     * </pre>
     */
    public void sendDriveAngleCommand(org.datacenter.parsedata.grpc.talent.DriveAngleRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSendDriveAngleCommandMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 发送目标位置引导命令
     * </pre>
     */
    public void sendBootstrapPositionCommand(org.datacenter.parsedata.grpc.talent.PositionRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSendBootstrapPositionCommandMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 发送防御命令
     * </pre>
     */
    public void sendDefenseCommand(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSendDefenseCommandMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 发送干扰命令
     * </pre>
     */
    public void sendInterferenceCommand(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSendInterferenceCommandMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 发送禁飞命令
     * </pre>
     */
    public void sendNoFlyCommand(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSendNoFlyCommandMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 发送功率设置命令
     * </pre>
     */
    public void sendTransmitPowerCommand(org.datacenter.parsedata.grpc.talent.TransmitPowerRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSendTransmitPowerCommandMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 停止发射
     * </pre>
     */
    public void stopLaunch(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getStopLaunchMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 检查设备是否已连接
     * </pre>
     */
    public void isConnected(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.talent.ConnectionStatus> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getIsConnectedMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   */
  public static final class TalentServiceBlockingStub extends io.grpc.stub.AbstractBlockingStub<TalentServiceBlockingStub> {
    private TalentServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected TalentServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new TalentServiceBlockingStub(channel, callOptions);
    }

    /**
     * <pre>
     * 获取所有诱骗设备
     * </pre>
     */
    public org.datacenter.parsedata.grpc.talent.DeviceListResponse getTalentDevices(org.datacenter.parsedata.grpc.common.Empty request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetTalentDevicesMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 更新连接设置
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response updateConnectSetting(org.datacenter.parsedata.grpc.talent.DeceptionRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getUpdateConnectSettingMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 更新命令
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response updateCommand(org.datacenter.parsedata.grpc.talent.DeceptionRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getUpdateCommandMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 获取模拟状态
     * </pre>
     */
    public org.datacenter.parsedata.grpc.talent.SimulationStatus getSimulationStatus(org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetSimulationStatusMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 发送捕获命令
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response sendCaptureCommand(org.datacenter.parsedata.grpc.talent.CaptureRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSendCaptureCommandMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 发送驱动角度命令
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response sendDriveAngleCommand(org.datacenter.parsedata.grpc.talent.DriveAngleRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSendDriveAngleCommandMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 发送目标位置引导命令
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response sendBootstrapPositionCommand(org.datacenter.parsedata.grpc.talent.PositionRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSendBootstrapPositionCommandMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 发送防御命令
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response sendDefenseCommand(org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSendDefenseCommandMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 发送干扰命令
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response sendInterferenceCommand(org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSendInterferenceCommandMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 发送禁飞命令
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response sendNoFlyCommand(org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSendNoFlyCommandMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 发送功率设置命令
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response sendTransmitPowerCommand(org.datacenter.parsedata.grpc.talent.TransmitPowerRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSendTransmitPowerCommandMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 停止发射
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response stopLaunch(org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getStopLaunchMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 检查设备是否已连接
     * </pre>
     */
    public org.datacenter.parsedata.grpc.talent.ConnectionStatus isConnected(org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getIsConnectedMethod(), getCallOptions(), request);
    }
  }

  /**
   */
  public static final class TalentServiceFutureStub extends io.grpc.stub.AbstractFutureStub<TalentServiceFutureStub> {
    private TalentServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected TalentServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new TalentServiceFutureStub(channel, callOptions);
    }

    /**
     * <pre>
     * 获取所有诱骗设备
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.talent.DeviceListResponse> getTalentDevices(
        org.datacenter.parsedata.grpc.common.Empty request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetTalentDevicesMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 更新连接设置
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> updateConnectSetting(
        org.datacenter.parsedata.grpc.talent.DeceptionRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getUpdateConnectSettingMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 更新命令
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> updateCommand(
        org.datacenter.parsedata.grpc.talent.DeceptionRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getUpdateCommandMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 获取模拟状态
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.talent.SimulationStatus> getSimulationStatus(
        org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetSimulationStatusMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 发送捕获命令
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> sendCaptureCommand(
        org.datacenter.parsedata.grpc.talent.CaptureRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSendCaptureCommandMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 发送驱动角度命令
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> sendDriveAngleCommand(
        org.datacenter.parsedata.grpc.talent.DriveAngleRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSendDriveAngleCommandMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 发送目标位置引导命令
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> sendBootstrapPositionCommand(
        org.datacenter.parsedata.grpc.talent.PositionRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSendBootstrapPositionCommandMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 发送防御命令
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> sendDefenseCommand(
        org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSendDefenseCommandMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 发送干扰命令
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> sendInterferenceCommand(
        org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSendInterferenceCommandMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 发送禁飞命令
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> sendNoFlyCommand(
        org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSendNoFlyCommandMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 发送功率设置命令
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> sendTransmitPowerCommand(
        org.datacenter.parsedata.grpc.talent.TransmitPowerRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSendTransmitPowerCommandMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 停止发射
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> stopLaunch(
        org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getStopLaunchMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 检查设备是否已连接
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.talent.ConnectionStatus> isConnected(
        org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getIsConnectedMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_GET_TALENT_DEVICES = 0;
  private static final int METHODID_UPDATE_CONNECT_SETTING = 1;
  private static final int METHODID_UPDATE_COMMAND = 2;
  private static final int METHODID_GET_SIMULATION_STATUS = 3;
  private static final int METHODID_SEND_CAPTURE_COMMAND = 4;
  private static final int METHODID_SEND_DRIVE_ANGLE_COMMAND = 5;
  private static final int METHODID_SEND_BOOTSTRAP_POSITION_COMMAND = 6;
  private static final int METHODID_SEND_DEFENSE_COMMAND = 7;
  private static final int METHODID_SEND_INTERFERENCE_COMMAND = 8;
  private static final int METHODID_SEND_NO_FLY_COMMAND = 9;
  private static final int METHODID_SEND_TRANSMIT_POWER_COMMAND = 10;
  private static final int METHODID_STOP_LAUNCH = 11;
  private static final int METHODID_IS_CONNECTED = 12;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final TalentServiceImplBase serviceImpl;
    private final int methodId;

    MethodHandlers(TalentServiceImplBase serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_GET_TALENT_DEVICES:
          serviceImpl.getTalentDevices((org.datacenter.parsedata.grpc.common.Empty) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.talent.DeviceListResponse>) responseObserver);
          break;
        case METHODID_UPDATE_CONNECT_SETTING:
          serviceImpl.updateConnectSetting((org.datacenter.parsedata.grpc.talent.DeceptionRequest) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_UPDATE_COMMAND:
          serviceImpl.updateCommand((org.datacenter.parsedata.grpc.talent.DeceptionRequest) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_GET_SIMULATION_STATUS:
          serviceImpl.getSimulationStatus((org.datacenter.parsedata.grpc.common.DeviceId) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.talent.SimulationStatus>) responseObserver);
          break;
        case METHODID_SEND_CAPTURE_COMMAND:
          serviceImpl.sendCaptureCommand((org.datacenter.parsedata.grpc.talent.CaptureRequest) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_SEND_DRIVE_ANGLE_COMMAND:
          serviceImpl.sendDriveAngleCommand((org.datacenter.parsedata.grpc.talent.DriveAngleRequest) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_SEND_BOOTSTRAP_POSITION_COMMAND:
          serviceImpl.sendBootstrapPositionCommand((org.datacenter.parsedata.grpc.talent.PositionRequest) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_SEND_DEFENSE_COMMAND:
          serviceImpl.sendDefenseCommand((org.datacenter.parsedata.grpc.common.DeviceId) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_SEND_INTERFERENCE_COMMAND:
          serviceImpl.sendInterferenceCommand((org.datacenter.parsedata.grpc.common.DeviceId) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_SEND_NO_FLY_COMMAND:
          serviceImpl.sendNoFlyCommand((org.datacenter.parsedata.grpc.common.DeviceId) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_SEND_TRANSMIT_POWER_COMMAND:
          serviceImpl.sendTransmitPowerCommand((org.datacenter.parsedata.grpc.talent.TransmitPowerRequest) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_STOP_LAUNCH:
          serviceImpl.stopLaunch((org.datacenter.parsedata.grpc.common.DeviceId) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_IS_CONNECTED:
          serviceImpl.isConnected((org.datacenter.parsedata.grpc.common.DeviceId) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.talent.ConnectionStatus>) responseObserver);
          break;
        default:
          throw new AssertionError();
      }
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public io.grpc.stub.StreamObserver<Req> invoke(
        io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        default:
          throw new AssertionError();
      }
    }
  }

  private static abstract class TalentServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    TalentServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return org.datacenter.parsedata.grpc.talent.TalentProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("TalentService");
    }
  }

  private static final class TalentServiceFileDescriptorSupplier
      extends TalentServiceBaseDescriptorSupplier {
    TalentServiceFileDescriptorSupplier() {}
  }

  private static final class TalentServiceMethodDescriptorSupplier
      extends TalentServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final String methodName;

    TalentServiceMethodDescriptorSupplier(String methodName) {
      this.methodName = methodName;
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
      return getServiceDescriptor().findMethodByName(methodName);
    }
  }

  private static volatile io.grpc.ServiceDescriptor serviceDescriptor;

  public static io.grpc.ServiceDescriptor getServiceDescriptor() {
    io.grpc.ServiceDescriptor result = serviceDescriptor;
    if (result == null) {
      synchronized (TalentServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new TalentServiceFileDescriptorSupplier())
              .addMethod(getGetTalentDevicesMethod())
              .addMethod(getUpdateConnectSettingMethod())
              .addMethod(getUpdateCommandMethod())
              .addMethod(getGetSimulationStatusMethod())
              .addMethod(getSendCaptureCommandMethod())
              .addMethod(getSendDriveAngleCommandMethod())
              .addMethod(getSendBootstrapPositionCommandMethod())
              .addMethod(getSendDefenseCommandMethod())
              .addMethod(getSendInterferenceCommandMethod())
              .addMethod(getSendNoFlyCommandMethod())
              .addMethod(getSendTransmitPowerCommandMethod())
              .addMethod(getStopLaunchMethod())
              .addMethod(getIsConnectedMethod())
              .build();
        }
      }
    }
    return result;
  }
}
