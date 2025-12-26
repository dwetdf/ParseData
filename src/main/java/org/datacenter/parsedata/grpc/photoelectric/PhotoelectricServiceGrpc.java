package org.datacenter.parsedata.grpc.photoelectric;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.51.0)",
    comments = "Source: photoelectric.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class PhotoelectricServiceGrpc {

  private PhotoelectricServiceGrpc() {}

  public static final String SERVICE_NAME = "photoelectric.PhotoelectricService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.Empty,
      org.datacenter.parsedata.grpc.photoelectric.DeviceList> getGetPhotoelectricDevicesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetPhotoelectricDevices",
      requestType = org.datacenter.parsedata.grpc.common.Empty.class,
      responseType = org.datacenter.parsedata.grpc.photoelectric.DeviceList.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.Empty,
      org.datacenter.parsedata.grpc.photoelectric.DeviceList> getGetPhotoelectricDevicesMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.Empty, org.datacenter.parsedata.grpc.photoelectric.DeviceList> getGetPhotoelectricDevicesMethod;
    if ((getGetPhotoelectricDevicesMethod = PhotoelectricServiceGrpc.getGetPhotoelectricDevicesMethod) == null) {
      synchronized (PhotoelectricServiceGrpc.class) {
        if ((getGetPhotoelectricDevicesMethod = PhotoelectricServiceGrpc.getGetPhotoelectricDevicesMethod) == null) {
          PhotoelectricServiceGrpc.getGetPhotoelectricDevicesMethod = getGetPhotoelectricDevicesMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.common.Empty, org.datacenter.parsedata.grpc.photoelectric.DeviceList>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetPhotoelectricDevices"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Empty.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.photoelectric.DeviceList.getDefaultInstance()))
              .setSchemaDescriptor(new PhotoelectricServiceMethodDescriptorSupplier("GetPhotoelectricDevices"))
              .build();
        }
      }
    }
    return getGetPhotoelectricDevicesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.InitNorthRequest,
      org.datacenter.parsedata.grpc.common.Response> getInitNorthMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "InitNorth",
      requestType = org.datacenter.parsedata.grpc.photoelectric.InitNorthRequest.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.InitNorthRequest,
      org.datacenter.parsedata.grpc.common.Response> getInitNorthMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.InitNorthRequest, org.datacenter.parsedata.grpc.common.Response> getInitNorthMethod;
    if ((getInitNorthMethod = PhotoelectricServiceGrpc.getInitNorthMethod) == null) {
      synchronized (PhotoelectricServiceGrpc.class) {
        if ((getInitNorthMethod = PhotoelectricServiceGrpc.getInitNorthMethod) == null) {
          PhotoelectricServiceGrpc.getInitNorthMethod = getInitNorthMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.photoelectric.InitNorthRequest, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "InitNorth"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.photoelectric.InitNorthRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new PhotoelectricServiceMethodDescriptorSupplier("InitNorth"))
              .build();
        }
      }
    }
    return getInitNorthMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.TargetParameters,
      org.datacenter.parsedata.grpc.common.Response> getSetTargetParametersMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SetTargetParameters",
      requestType = org.datacenter.parsedata.grpc.photoelectric.TargetParameters.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.TargetParameters,
      org.datacenter.parsedata.grpc.common.Response> getSetTargetParametersMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.TargetParameters, org.datacenter.parsedata.grpc.common.Response> getSetTargetParametersMethod;
    if ((getSetTargetParametersMethod = PhotoelectricServiceGrpc.getSetTargetParametersMethod) == null) {
      synchronized (PhotoelectricServiceGrpc.class) {
        if ((getSetTargetParametersMethod = PhotoelectricServiceGrpc.getSetTargetParametersMethod) == null) {
          PhotoelectricServiceGrpc.getSetTargetParametersMethod = getSetTargetParametersMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.photoelectric.TargetParameters, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SetTargetParameters"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.photoelectric.TargetParameters.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new PhotoelectricServiceMethodDescriptorSupplier("SetTargetParameters"))
              .build();
        }
      }
    }
    return getSetTargetParametersMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.Corrections,
      org.datacenter.parsedata.grpc.common.Response> getSetCorrectionsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SetCorrections",
      requestType = org.datacenter.parsedata.grpc.photoelectric.Corrections.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.Corrections,
      org.datacenter.parsedata.grpc.common.Response> getSetCorrectionsMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.Corrections, org.datacenter.parsedata.grpc.common.Response> getSetCorrectionsMethod;
    if ((getSetCorrectionsMethod = PhotoelectricServiceGrpc.getSetCorrectionsMethod) == null) {
      synchronized (PhotoelectricServiceGrpc.class) {
        if ((getSetCorrectionsMethod = PhotoelectricServiceGrpc.getSetCorrectionsMethod) == null) {
          PhotoelectricServiceGrpc.getSetCorrectionsMethod = getSetCorrectionsMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.photoelectric.Corrections, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SetCorrections"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.photoelectric.Corrections.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new PhotoelectricServiceMethodDescriptorSupplier("SetCorrections"))
              .build();
        }
      }
    }
    return getSetCorrectionsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.NavigationParameters,
      org.datacenter.parsedata.grpc.common.Response> getSetNavigationParametersMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SetNavigationParameters",
      requestType = org.datacenter.parsedata.grpc.photoelectric.NavigationParameters.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.NavigationParameters,
      org.datacenter.parsedata.grpc.common.Response> getSetNavigationParametersMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.NavigationParameters, org.datacenter.parsedata.grpc.common.Response> getSetNavigationParametersMethod;
    if ((getSetNavigationParametersMethod = PhotoelectricServiceGrpc.getSetNavigationParametersMethod) == null) {
      synchronized (PhotoelectricServiceGrpc.class) {
        if ((getSetNavigationParametersMethod = PhotoelectricServiceGrpc.getSetNavigationParametersMethod) == null) {
          PhotoelectricServiceGrpc.getSetNavigationParametersMethod = getSetNavigationParametersMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.photoelectric.NavigationParameters, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SetNavigationParameters"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.photoelectric.NavigationParameters.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new PhotoelectricServiceMethodDescriptorSupplier("SetNavigationParameters"))
              .build();
        }
      }
    }
    return getSetNavigationParametersMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.ServoControl,
      org.datacenter.parsedata.grpc.common.Response> getControlServoMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ControlServo",
      requestType = org.datacenter.parsedata.grpc.photoelectric.ServoControl.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.ServoControl,
      org.datacenter.parsedata.grpc.common.Response> getControlServoMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.ServoControl, org.datacenter.parsedata.grpc.common.Response> getControlServoMethod;
    if ((getControlServoMethod = PhotoelectricServiceGrpc.getControlServoMethod) == null) {
      synchronized (PhotoelectricServiceGrpc.class) {
        if ((getControlServoMethod = PhotoelectricServiceGrpc.getControlServoMethod) == null) {
          PhotoelectricServiceGrpc.getControlServoMethod = getControlServoMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.photoelectric.ServoControl, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ControlServo"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.photoelectric.ServoControl.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new PhotoelectricServiceMethodDescriptorSupplier("ControlServo"))
              .build();
        }
      }
    }
    return getControlServoMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.WorkMode,
      org.datacenter.parsedata.grpc.common.Response> getSetWorkModeMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SetWorkMode",
      requestType = org.datacenter.parsedata.grpc.photoelectric.WorkMode.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.WorkMode,
      org.datacenter.parsedata.grpc.common.Response> getSetWorkModeMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.WorkMode, org.datacenter.parsedata.grpc.common.Response> getSetWorkModeMethod;
    if ((getSetWorkModeMethod = PhotoelectricServiceGrpc.getSetWorkModeMethod) == null) {
      synchronized (PhotoelectricServiceGrpc.class) {
        if ((getSetWorkModeMethod = PhotoelectricServiceGrpc.getSetWorkModeMethod) == null) {
          PhotoelectricServiceGrpc.getSetWorkModeMethod = getSetWorkModeMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.photoelectric.WorkMode, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SetWorkMode"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.photoelectric.WorkMode.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new PhotoelectricServiceMethodDescriptorSupplier("SetWorkMode"))
              .build();
        }
      }
    }
    return getSetWorkModeMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.PowerControl,
      org.datacenter.parsedata.grpc.common.Response> getSetIRPowerMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SetIRPower",
      requestType = org.datacenter.parsedata.grpc.photoelectric.PowerControl.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.PowerControl,
      org.datacenter.parsedata.grpc.common.Response> getSetIRPowerMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.PowerControl, org.datacenter.parsedata.grpc.common.Response> getSetIRPowerMethod;
    if ((getSetIRPowerMethod = PhotoelectricServiceGrpc.getSetIRPowerMethod) == null) {
      synchronized (PhotoelectricServiceGrpc.class) {
        if ((getSetIRPowerMethod = PhotoelectricServiceGrpc.getSetIRPowerMethod) == null) {
          PhotoelectricServiceGrpc.getSetIRPowerMethod = getSetIRPowerMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.photoelectric.PowerControl, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SetIRPower"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.photoelectric.PowerControl.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new PhotoelectricServiceMethodDescriptorSupplier("SetIRPower"))
              .build();
        }
      }
    }
    return getSetIRPowerMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.PowerControl,
      org.datacenter.parsedata.grpc.common.Response> getSetLaserPowerMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SetLaserPower",
      requestType = org.datacenter.parsedata.grpc.photoelectric.PowerControl.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.PowerControl,
      org.datacenter.parsedata.grpc.common.Response> getSetLaserPowerMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.PowerControl, org.datacenter.parsedata.grpc.common.Response> getSetLaserPowerMethod;
    if ((getSetLaserPowerMethod = PhotoelectricServiceGrpc.getSetLaserPowerMethod) == null) {
      synchronized (PhotoelectricServiceGrpc.class) {
        if ((getSetLaserPowerMethod = PhotoelectricServiceGrpc.getSetLaserPowerMethod) == null) {
          PhotoelectricServiceGrpc.getSetLaserPowerMethod = getSetLaserPowerMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.photoelectric.PowerControl, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SetLaserPower"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.photoelectric.PowerControl.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new PhotoelectricServiceMethodDescriptorSupplier("SetLaserPower"))
              .build();
        }
      }
    }
    return getSetLaserPowerMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.LaserEnergy,
      org.datacenter.parsedata.grpc.common.Response> getSetLaserEnergyMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SetLaserEnergy",
      requestType = org.datacenter.parsedata.grpc.photoelectric.LaserEnergy.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.LaserEnergy,
      org.datacenter.parsedata.grpc.common.Response> getSetLaserEnergyMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.LaserEnergy, org.datacenter.parsedata.grpc.common.Response> getSetLaserEnergyMethod;
    if ((getSetLaserEnergyMethod = PhotoelectricServiceGrpc.getSetLaserEnergyMethod) == null) {
      synchronized (PhotoelectricServiceGrpc.class) {
        if ((getSetLaserEnergyMethod = PhotoelectricServiceGrpc.getSetLaserEnergyMethod) == null) {
          PhotoelectricServiceGrpc.getSetLaserEnergyMethod = getSetLaserEnergyMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.photoelectric.LaserEnergy, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SetLaserEnergy"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.photoelectric.LaserEnergy.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new PhotoelectricServiceMethodDescriptorSupplier("SetLaserEnergy"))
              .build();
        }
      }
    }
    return getSetLaserEnergyMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.LaunchControl,
      org.datacenter.parsedata.grpc.common.Response> getLaunchOrStopMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "LaunchOrStop",
      requestType = org.datacenter.parsedata.grpc.photoelectric.LaunchControl.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.LaunchControl,
      org.datacenter.parsedata.grpc.common.Response> getLaunchOrStopMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.LaunchControl, org.datacenter.parsedata.grpc.common.Response> getLaunchOrStopMethod;
    if ((getLaunchOrStopMethod = PhotoelectricServiceGrpc.getLaunchOrStopMethod) == null) {
      synchronized (PhotoelectricServiceGrpc.class) {
        if ((getLaunchOrStopMethod = PhotoelectricServiceGrpc.getLaunchOrStopMethod) == null) {
          PhotoelectricServiceGrpc.getLaunchOrStopMethod = getLaunchOrStopMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.photoelectric.LaunchControl, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "LaunchOrStop"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.photoelectric.LaunchControl.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new PhotoelectricServiceMethodDescriptorSupplier("LaunchOrStop"))
              .build();
        }
      }
    }
    return getLaunchOrStopMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.common.Response> getSetZeroPositionMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SetZeroPosition",
      requestType = org.datacenter.parsedata.grpc.common.DeviceId.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.common.Response> getSetZeroPositionMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.common.Response> getSetZeroPositionMethod;
    if ((getSetZeroPositionMethod = PhotoelectricServiceGrpc.getSetZeroPositionMethod) == null) {
      synchronized (PhotoelectricServiceGrpc.class) {
        if ((getSetZeroPositionMethod = PhotoelectricServiceGrpc.getSetZeroPositionMethod) == null) {
          PhotoelectricServiceGrpc.getSetZeroPositionMethod = getSetZeroPositionMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SetZeroPosition"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.DeviceId.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new PhotoelectricServiceMethodDescriptorSupplier("SetZeroPosition"))
              .build();
        }
      }
    }
    return getSetZeroPositionMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.TrackingMode,
      org.datacenter.parsedata.grpc.common.Response> getSetTrackingModeMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SetTrackingMode",
      requestType = org.datacenter.parsedata.grpc.photoelectric.TrackingMode.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.TrackingMode,
      org.datacenter.parsedata.grpc.common.Response> getSetTrackingModeMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.TrackingMode, org.datacenter.parsedata.grpc.common.Response> getSetTrackingModeMethod;
    if ((getSetTrackingModeMethod = PhotoelectricServiceGrpc.getSetTrackingModeMethod) == null) {
      synchronized (PhotoelectricServiceGrpc.class) {
        if ((getSetTrackingModeMethod = PhotoelectricServiceGrpc.getSetTrackingModeMethod) == null) {
          PhotoelectricServiceGrpc.getSetTrackingModeMethod = getSetTrackingModeMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.photoelectric.TrackingMode, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SetTrackingMode"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.photoelectric.TrackingMode.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new PhotoelectricServiceMethodDescriptorSupplier("SetTrackingMode"))
              .build();
        }
      }
    }
    return getSetTrackingModeMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.CaptureMode,
      org.datacenter.parsedata.grpc.common.Response> getSetCaptureModeMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SetCaptureMode",
      requestType = org.datacenter.parsedata.grpc.photoelectric.CaptureMode.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.CaptureMode,
      org.datacenter.parsedata.grpc.common.Response> getSetCaptureModeMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.CaptureMode, org.datacenter.parsedata.grpc.common.Response> getSetCaptureModeMethod;
    if ((getSetCaptureModeMethod = PhotoelectricServiceGrpc.getSetCaptureModeMethod) == null) {
      synchronized (PhotoelectricServiceGrpc.class) {
        if ((getSetCaptureModeMethod = PhotoelectricServiceGrpc.getSetCaptureModeMethod) == null) {
          PhotoelectricServiceGrpc.getSetCaptureModeMethod = getSetCaptureModeMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.photoelectric.CaptureMode, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SetCaptureMode"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.photoelectric.CaptureMode.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new PhotoelectricServiceMethodDescriptorSupplier("SetCaptureMode"))
              .build();
        }
      }
    }
    return getSetCaptureModeMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.RadarGuidanceParameters,
      org.datacenter.parsedata.grpc.common.Response> getSetRadarGuidanceModeMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SetRadarGuidanceMode",
      requestType = org.datacenter.parsedata.grpc.photoelectric.RadarGuidanceParameters.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.RadarGuidanceParameters,
      org.datacenter.parsedata.grpc.common.Response> getSetRadarGuidanceModeMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.RadarGuidanceParameters, org.datacenter.parsedata.grpc.common.Response> getSetRadarGuidanceModeMethod;
    if ((getSetRadarGuidanceModeMethod = PhotoelectricServiceGrpc.getSetRadarGuidanceModeMethod) == null) {
      synchronized (PhotoelectricServiceGrpc.class) {
        if ((getSetRadarGuidanceModeMethod = PhotoelectricServiceGrpc.getSetRadarGuidanceModeMethod) == null) {
          PhotoelectricServiceGrpc.getSetRadarGuidanceModeMethod = getSetRadarGuidanceModeMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.photoelectric.RadarGuidanceParameters, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SetRadarGuidanceMode"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.photoelectric.RadarGuidanceParameters.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new PhotoelectricServiceMethodDescriptorSupplier("SetRadarGuidanceMode"))
              .build();
        }
      }
    }
    return getSetRadarGuidanceModeMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.MixGuidanceParameters,
      org.datacenter.parsedata.grpc.common.Response> getSetMixGuidanceModeMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SetMixGuidanceMode",
      requestType = org.datacenter.parsedata.grpc.photoelectric.MixGuidanceParameters.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.MixGuidanceParameters,
      org.datacenter.parsedata.grpc.common.Response> getSetMixGuidanceModeMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.MixGuidanceParameters, org.datacenter.parsedata.grpc.common.Response> getSetMixGuidanceModeMethod;
    if ((getSetMixGuidanceModeMethod = PhotoelectricServiceGrpc.getSetMixGuidanceModeMethod) == null) {
      synchronized (PhotoelectricServiceGrpc.class) {
        if ((getSetMixGuidanceModeMethod = PhotoelectricServiceGrpc.getSetMixGuidanceModeMethod) == null) {
          PhotoelectricServiceGrpc.getSetMixGuidanceModeMethod = getSetMixGuidanceModeMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.photoelectric.MixGuidanceParameters, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SetMixGuidanceMode"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.photoelectric.MixGuidanceParameters.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new PhotoelectricServiceMethodDescriptorSupplier("SetMixGuidanceMode"))
              .build();
        }
      }
    }
    return getSetMixGuidanceModeMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.common.Response> getCancelGuidanceModeMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CancelGuidanceMode",
      requestType = org.datacenter.parsedata.grpc.common.DeviceId.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.common.Response> getCancelGuidanceModeMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.common.Response> getCancelGuidanceModeMethod;
    if ((getCancelGuidanceModeMethod = PhotoelectricServiceGrpc.getCancelGuidanceModeMethod) == null) {
      synchronized (PhotoelectricServiceGrpc.class) {
        if ((getCancelGuidanceModeMethod = PhotoelectricServiceGrpc.getCancelGuidanceModeMethod) == null) {
          PhotoelectricServiceGrpc.getCancelGuidanceModeMethod = getCancelGuidanceModeMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "CancelGuidanceMode"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.DeviceId.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new PhotoelectricServiceMethodDescriptorSupplier("CancelGuidanceMode"))
              .build();
        }
      }
    }
    return getCancelGuidanceModeMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.ManipulateCommand,
      org.datacenter.parsedata.grpc.common.Response> getManipulateMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "Manipulate",
      requestType = org.datacenter.parsedata.grpc.photoelectric.ManipulateCommand.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.ManipulateCommand,
      org.datacenter.parsedata.grpc.common.Response> getManipulateMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.ManipulateCommand, org.datacenter.parsedata.grpc.common.Response> getManipulateMethod;
    if ((getManipulateMethod = PhotoelectricServiceGrpc.getManipulateMethod) == null) {
      synchronized (PhotoelectricServiceGrpc.class) {
        if ((getManipulateMethod = PhotoelectricServiceGrpc.getManipulateMethod) == null) {
          PhotoelectricServiceGrpc.getManipulateMethod = getManipulateMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.photoelectric.ManipulateCommand, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "Manipulate"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.photoelectric.ManipulateCommand.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new PhotoelectricServiceMethodDescriptorSupplier("Manipulate"))
              .build();
        }
      }
    }
    return getManipulateMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.ChannelControl,
      org.datacenter.parsedata.grpc.common.Response> getSetChannelMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SetChannel",
      requestType = org.datacenter.parsedata.grpc.photoelectric.ChannelControl.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.ChannelControl,
      org.datacenter.parsedata.grpc.common.Response> getSetChannelMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.ChannelControl, org.datacenter.parsedata.grpc.common.Response> getSetChannelMethod;
    if ((getSetChannelMethod = PhotoelectricServiceGrpc.getSetChannelMethod) == null) {
      synchronized (PhotoelectricServiceGrpc.class) {
        if ((getSetChannelMethod = PhotoelectricServiceGrpc.getSetChannelMethod) == null) {
          PhotoelectricServiceGrpc.getSetChannelMethod = getSetChannelMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.photoelectric.ChannelControl, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SetChannel"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.photoelectric.ChannelControl.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new PhotoelectricServiceMethodDescriptorSupplier("SetChannel"))
              .build();
        }
      }
    }
    return getSetChannelMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.PolarityControl,
      org.datacenter.parsedata.grpc.common.Response> getSetTargetPolarityMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SetTargetPolarity",
      requestType = org.datacenter.parsedata.grpc.photoelectric.PolarityControl.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.PolarityControl,
      org.datacenter.parsedata.grpc.common.Response> getSetTargetPolarityMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.PolarityControl, org.datacenter.parsedata.grpc.common.Response> getSetTargetPolarityMethod;
    if ((getSetTargetPolarityMethod = PhotoelectricServiceGrpc.getSetTargetPolarityMethod) == null) {
      synchronized (PhotoelectricServiceGrpc.class) {
        if ((getSetTargetPolarityMethod = PhotoelectricServiceGrpc.getSetTargetPolarityMethod) == null) {
          PhotoelectricServiceGrpc.getSetTargetPolarityMethod = getSetTargetPolarityMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.photoelectric.PolarityControl, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SetTargetPolarity"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.photoelectric.PolarityControl.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new PhotoelectricServiceMethodDescriptorSupplier("SetTargetPolarity"))
              .build();
        }
      }
    }
    return getSetTargetPolarityMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.PolarityControl,
      org.datacenter.parsedata.grpc.common.Response> getSetIRPolarityMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SetIRPolarity",
      requestType = org.datacenter.parsedata.grpc.photoelectric.PolarityControl.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.PolarityControl,
      org.datacenter.parsedata.grpc.common.Response> getSetIRPolarityMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.PolarityControl, org.datacenter.parsedata.grpc.common.Response> getSetIRPolarityMethod;
    if ((getSetIRPolarityMethod = PhotoelectricServiceGrpc.getSetIRPolarityMethod) == null) {
      synchronized (PhotoelectricServiceGrpc.class) {
        if ((getSetIRPolarityMethod = PhotoelectricServiceGrpc.getSetIRPolarityMethod) == null) {
          PhotoelectricServiceGrpc.getSetIRPolarityMethod = getSetIRPolarityMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.photoelectric.PolarityControl, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SetIRPolarity"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.photoelectric.PolarityControl.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new PhotoelectricServiceMethodDescriptorSupplier("SetIRPolarity"))
              .build();
        }
      }
    }
    return getSetIRPolarityMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.AngleRequest,
      org.datacenter.parsedata.grpc.photoelectric.AngleData> getGetAngleDataMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetAngleData",
      requestType = org.datacenter.parsedata.grpc.photoelectric.AngleRequest.class,
      responseType = org.datacenter.parsedata.grpc.photoelectric.AngleData.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.AngleRequest,
      org.datacenter.parsedata.grpc.photoelectric.AngleData> getGetAngleDataMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.photoelectric.AngleRequest, org.datacenter.parsedata.grpc.photoelectric.AngleData> getGetAngleDataMethod;
    if ((getGetAngleDataMethod = PhotoelectricServiceGrpc.getGetAngleDataMethod) == null) {
      synchronized (PhotoelectricServiceGrpc.class) {
        if ((getGetAngleDataMethod = PhotoelectricServiceGrpc.getGetAngleDataMethod) == null) {
          PhotoelectricServiceGrpc.getGetAngleDataMethod = getGetAngleDataMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.photoelectric.AngleRequest, org.datacenter.parsedata.grpc.photoelectric.AngleData>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetAngleData"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.photoelectric.AngleRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.photoelectric.AngleData.getDefaultInstance()))
              .setSchemaDescriptor(new PhotoelectricServiceMethodDescriptorSupplier("GetAngleData"))
              .build();
        }
      }
    }
    return getGetAngleDataMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static PhotoelectricServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<PhotoelectricServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<PhotoelectricServiceStub>() {
        @java.lang.Override
        public PhotoelectricServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new PhotoelectricServiceStub(channel, callOptions);
        }
      };
    return PhotoelectricServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static PhotoelectricServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<PhotoelectricServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<PhotoelectricServiceBlockingStub>() {
        @java.lang.Override
        public PhotoelectricServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new PhotoelectricServiceBlockingStub(channel, callOptions);
        }
      };
    return PhotoelectricServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static PhotoelectricServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<PhotoelectricServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<PhotoelectricServiceFutureStub>() {
        @java.lang.Override
        public PhotoelectricServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new PhotoelectricServiceFutureStub(channel, callOptions);
        }
      };
    return PhotoelectricServiceFutureStub.newStub(factory, channel);
  }

  /**
   */
  public static abstract class PhotoelectricServiceImplBase implements io.grpc.BindableService {

    /**
     * <pre>
     * Get all photoelectric devices
     * </pre>
     */
    public void getPhotoelectricDevices(org.datacenter.parsedata.grpc.common.Empty request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.photoelectric.DeviceList> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetPhotoelectricDevicesMethod(), responseObserver);
    }

    /**
     * <pre>
     * init device
     * </pre>
     */
    public void initNorth(org.datacenter.parsedata.grpc.photoelectric.InitNorthRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getInitNorthMethod(), responseObserver);
    }

    /**
     * <pre>
     * Set target parameters
     * </pre>
     */
    public void setTargetParameters(org.datacenter.parsedata.grpc.photoelectric.TargetParameters request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSetTargetParametersMethod(), responseObserver);
    }

    /**
     * <pre>
     * Set corrections
     * </pre>
     */
    public void setCorrections(org.datacenter.parsedata.grpc.photoelectric.Corrections request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSetCorrectionsMethod(), responseObserver);
    }

    /**
     * <pre>
     * Set navigation parameters
     * </pre>
     */
    public void setNavigationParameters(org.datacenter.parsedata.grpc.photoelectric.NavigationParameters request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSetNavigationParametersMethod(), responseObserver);
    }

    /**
     * <pre>
     * Control servo
     * </pre>
     */
    public void controlServo(org.datacenter.parsedata.grpc.photoelectric.ServoControl request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getControlServoMethod(), responseObserver);
    }

    /**
     * <pre>
     * Set work mode
     * </pre>
     */
    public void setWorkMode(org.datacenter.parsedata.grpc.photoelectric.WorkMode request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSetWorkModeMethod(), responseObserver);
    }

    /**
     * <pre>
     * Set IR power
     * </pre>
     */
    public void setIRPower(org.datacenter.parsedata.grpc.photoelectric.PowerControl request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSetIRPowerMethod(), responseObserver);
    }

    /**
     * <pre>
     * Set laser power
     * </pre>
     */
    public void setLaserPower(org.datacenter.parsedata.grpc.photoelectric.PowerControl request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSetLaserPowerMethod(), responseObserver);
    }

    /**
     * <pre>
     * Set laser energy
     * </pre>
     */
    public void setLaserEnergy(org.datacenter.parsedata.grpc.photoelectric.LaserEnergy request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSetLaserEnergyMethod(), responseObserver);
    }

    /**
     * <pre>
     * Launch or stop laser
     * </pre>
     */
    public void launchOrStop(org.datacenter.parsedata.grpc.photoelectric.LaunchControl request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getLaunchOrStopMethod(), responseObserver);
    }

    /**
     * <pre>
     * Set zero position
     * </pre>
     */
    public void setZeroPosition(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSetZeroPositionMethod(), responseObserver);
    }

    /**
     * <pre>
     * Set tracking mode
     * </pre>
     */
    public void setTrackingMode(org.datacenter.parsedata.grpc.photoelectric.TrackingMode request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSetTrackingModeMethod(), responseObserver);
    }

    /**
     * <pre>
     * Set capture mode
     * </pre>
     */
    public void setCaptureMode(org.datacenter.parsedata.grpc.photoelectric.CaptureMode request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSetCaptureModeMethod(), responseObserver);
    }

    /**
     * <pre>
     * Set guidance mode
     * </pre>
     */
    public void setRadarGuidanceMode(org.datacenter.parsedata.grpc.photoelectric.RadarGuidanceParameters request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSetRadarGuidanceModeMethod(), responseObserver);
    }

    /**
     * <pre>
     * Set guidance mode
     * </pre>
     */
    public void setMixGuidanceMode(org.datacenter.parsedata.grpc.photoelectric.MixGuidanceParameters request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSetMixGuidanceModeMethod(), responseObserver);
    }

    /**
     * <pre>
     * Cancel guidance mode
     * </pre>
     */
    public void cancelGuidanceMode(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getCancelGuidanceModeMethod(), responseObserver);
    }

    /**
     * <pre>
     * Manipulate device
     * </pre>
     */
    public void manipulate(org.datacenter.parsedata.grpc.photoelectric.ManipulateCommand request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getManipulateMethod(), responseObserver);
    }

    /**
     * <pre>
     * Set channel
     * </pre>
     */
    public void setChannel(org.datacenter.parsedata.grpc.photoelectric.ChannelControl request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSetChannelMethod(), responseObserver);
    }

    /**
     * <pre>
     * Set target polarity
     * </pre>
     */
    public void setTargetPolarity(org.datacenter.parsedata.grpc.photoelectric.PolarityControl request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSetTargetPolarityMethod(), responseObserver);
    }

    /**
     * <pre>
     * Set IR polarity
     * </pre>
     */
    public void setIRPolarity(org.datacenter.parsedata.grpc.photoelectric.PolarityControl request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSetIRPolarityMethod(), responseObserver);
    }

    /**
     * <pre>
     * Get Angle Data
     * </pre>
     */
    public void getAngleData(org.datacenter.parsedata.grpc.photoelectric.AngleRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.photoelectric.AngleData> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetAngleDataMethod(), responseObserver);
    }

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
          .addMethod(
            getGetPhotoelectricDevicesMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.common.Empty,
                org.datacenter.parsedata.grpc.photoelectric.DeviceList>(
                  this, METHODID_GET_PHOTOELECTRIC_DEVICES)))
          .addMethod(
            getInitNorthMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.photoelectric.InitNorthRequest,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_INIT_NORTH)))
          .addMethod(
            getSetTargetParametersMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.photoelectric.TargetParameters,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SET_TARGET_PARAMETERS)))
          .addMethod(
            getSetCorrectionsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.photoelectric.Corrections,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SET_CORRECTIONS)))
          .addMethod(
            getSetNavigationParametersMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.photoelectric.NavigationParameters,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SET_NAVIGATION_PARAMETERS)))
          .addMethod(
            getControlServoMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.photoelectric.ServoControl,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_CONTROL_SERVO)))
          .addMethod(
            getSetWorkModeMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.photoelectric.WorkMode,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SET_WORK_MODE)))
          .addMethod(
            getSetIRPowerMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.photoelectric.PowerControl,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SET_IRPOWER)))
          .addMethod(
            getSetLaserPowerMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.photoelectric.PowerControl,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SET_LASER_POWER)))
          .addMethod(
            getSetLaserEnergyMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.photoelectric.LaserEnergy,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SET_LASER_ENERGY)))
          .addMethod(
            getLaunchOrStopMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.photoelectric.LaunchControl,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_LAUNCH_OR_STOP)))
          .addMethod(
            getSetZeroPositionMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.common.DeviceId,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SET_ZERO_POSITION)))
          .addMethod(
            getSetTrackingModeMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.photoelectric.TrackingMode,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SET_TRACKING_MODE)))
          .addMethod(
            getSetCaptureModeMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.photoelectric.CaptureMode,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SET_CAPTURE_MODE)))
          .addMethod(
            getSetRadarGuidanceModeMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.photoelectric.RadarGuidanceParameters,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SET_RADAR_GUIDANCE_MODE)))
          .addMethod(
            getSetMixGuidanceModeMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.photoelectric.MixGuidanceParameters,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SET_MIX_GUIDANCE_MODE)))
          .addMethod(
            getCancelGuidanceModeMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.common.DeviceId,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_CANCEL_GUIDANCE_MODE)))
          .addMethod(
            getManipulateMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.photoelectric.ManipulateCommand,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_MANIPULATE)))
          .addMethod(
            getSetChannelMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.photoelectric.ChannelControl,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SET_CHANNEL)))
          .addMethod(
            getSetTargetPolarityMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.photoelectric.PolarityControl,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SET_TARGET_POLARITY)))
          .addMethod(
            getSetIRPolarityMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.photoelectric.PolarityControl,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SET_IRPOLARITY)))
          .addMethod(
            getGetAngleDataMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.photoelectric.AngleRequest,
                org.datacenter.parsedata.grpc.photoelectric.AngleData>(
                  this, METHODID_GET_ANGLE_DATA)))
          .build();
    }
  }

  /**
   */
  public static final class PhotoelectricServiceStub extends io.grpc.stub.AbstractAsyncStub<PhotoelectricServiceStub> {
    private PhotoelectricServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected PhotoelectricServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new PhotoelectricServiceStub(channel, callOptions);
    }

    /**
     * <pre>
     * Get all photoelectric devices
     * </pre>
     */
    public void getPhotoelectricDevices(org.datacenter.parsedata.grpc.common.Empty request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.photoelectric.DeviceList> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetPhotoelectricDevicesMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * init device
     * </pre>
     */
    public void initNorth(org.datacenter.parsedata.grpc.photoelectric.InitNorthRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getInitNorthMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Set target parameters
     * </pre>
     */
    public void setTargetParameters(org.datacenter.parsedata.grpc.photoelectric.TargetParameters request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSetTargetParametersMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Set corrections
     * </pre>
     */
    public void setCorrections(org.datacenter.parsedata.grpc.photoelectric.Corrections request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSetCorrectionsMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Set navigation parameters
     * </pre>
     */
    public void setNavigationParameters(org.datacenter.parsedata.grpc.photoelectric.NavigationParameters request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSetNavigationParametersMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Control servo
     * </pre>
     */
    public void controlServo(org.datacenter.parsedata.grpc.photoelectric.ServoControl request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getControlServoMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Set work mode
     * </pre>
     */
    public void setWorkMode(org.datacenter.parsedata.grpc.photoelectric.WorkMode request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSetWorkModeMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Set IR power
     * </pre>
     */
    public void setIRPower(org.datacenter.parsedata.grpc.photoelectric.PowerControl request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSetIRPowerMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Set laser power
     * </pre>
     */
    public void setLaserPower(org.datacenter.parsedata.grpc.photoelectric.PowerControl request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSetLaserPowerMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Set laser energy
     * </pre>
     */
    public void setLaserEnergy(org.datacenter.parsedata.grpc.photoelectric.LaserEnergy request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSetLaserEnergyMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Launch or stop laser
     * </pre>
     */
    public void launchOrStop(org.datacenter.parsedata.grpc.photoelectric.LaunchControl request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getLaunchOrStopMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Set zero position
     * </pre>
     */
    public void setZeroPosition(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSetZeroPositionMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Set tracking mode
     * </pre>
     */
    public void setTrackingMode(org.datacenter.parsedata.grpc.photoelectric.TrackingMode request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSetTrackingModeMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Set capture mode
     * </pre>
     */
    public void setCaptureMode(org.datacenter.parsedata.grpc.photoelectric.CaptureMode request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSetCaptureModeMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Set guidance mode
     * </pre>
     */
    public void setRadarGuidanceMode(org.datacenter.parsedata.grpc.photoelectric.RadarGuidanceParameters request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSetRadarGuidanceModeMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Set guidance mode
     * </pre>
     */
    public void setMixGuidanceMode(org.datacenter.parsedata.grpc.photoelectric.MixGuidanceParameters request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSetMixGuidanceModeMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Cancel guidance mode
     * </pre>
     */
    public void cancelGuidanceMode(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCancelGuidanceModeMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Manipulate device
     * </pre>
     */
    public void manipulate(org.datacenter.parsedata.grpc.photoelectric.ManipulateCommand request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getManipulateMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Set channel
     * </pre>
     */
    public void setChannel(org.datacenter.parsedata.grpc.photoelectric.ChannelControl request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSetChannelMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Set target polarity
     * </pre>
     */
    public void setTargetPolarity(org.datacenter.parsedata.grpc.photoelectric.PolarityControl request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSetTargetPolarityMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Set IR polarity
     * </pre>
     */
    public void setIRPolarity(org.datacenter.parsedata.grpc.photoelectric.PolarityControl request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSetIRPolarityMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Get Angle Data
     * </pre>
     */
    public void getAngleData(org.datacenter.parsedata.grpc.photoelectric.AngleRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.photoelectric.AngleData> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetAngleDataMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   */
  public static final class PhotoelectricServiceBlockingStub extends io.grpc.stub.AbstractBlockingStub<PhotoelectricServiceBlockingStub> {
    private PhotoelectricServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected PhotoelectricServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new PhotoelectricServiceBlockingStub(channel, callOptions);
    }

    /**
     * <pre>
     * Get all photoelectric devices
     * </pre>
     */
    public org.datacenter.parsedata.grpc.photoelectric.DeviceList getPhotoelectricDevices(org.datacenter.parsedata.grpc.common.Empty request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetPhotoelectricDevicesMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * init device
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response initNorth(org.datacenter.parsedata.grpc.photoelectric.InitNorthRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getInitNorthMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Set target parameters
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response setTargetParameters(org.datacenter.parsedata.grpc.photoelectric.TargetParameters request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSetTargetParametersMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Set corrections
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response setCorrections(org.datacenter.parsedata.grpc.photoelectric.Corrections request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSetCorrectionsMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Set navigation parameters
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response setNavigationParameters(org.datacenter.parsedata.grpc.photoelectric.NavigationParameters request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSetNavigationParametersMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Control servo
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response controlServo(org.datacenter.parsedata.grpc.photoelectric.ServoControl request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getControlServoMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Set work mode
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response setWorkMode(org.datacenter.parsedata.grpc.photoelectric.WorkMode request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSetWorkModeMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Set IR power
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response setIRPower(org.datacenter.parsedata.grpc.photoelectric.PowerControl request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSetIRPowerMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Set laser power
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response setLaserPower(org.datacenter.parsedata.grpc.photoelectric.PowerControl request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSetLaserPowerMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Set laser energy
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response setLaserEnergy(org.datacenter.parsedata.grpc.photoelectric.LaserEnergy request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSetLaserEnergyMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Launch or stop laser
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response launchOrStop(org.datacenter.parsedata.grpc.photoelectric.LaunchControl request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getLaunchOrStopMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Set zero position
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response setZeroPosition(org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSetZeroPositionMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Set tracking mode
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response setTrackingMode(org.datacenter.parsedata.grpc.photoelectric.TrackingMode request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSetTrackingModeMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Set capture mode
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response setCaptureMode(org.datacenter.parsedata.grpc.photoelectric.CaptureMode request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSetCaptureModeMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Set guidance mode
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response setRadarGuidanceMode(org.datacenter.parsedata.grpc.photoelectric.RadarGuidanceParameters request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSetRadarGuidanceModeMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Set guidance mode
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response setMixGuidanceMode(org.datacenter.parsedata.grpc.photoelectric.MixGuidanceParameters request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSetMixGuidanceModeMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Cancel guidance mode
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response cancelGuidanceMode(org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCancelGuidanceModeMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Manipulate device
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response manipulate(org.datacenter.parsedata.grpc.photoelectric.ManipulateCommand request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getManipulateMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Set channel
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response setChannel(org.datacenter.parsedata.grpc.photoelectric.ChannelControl request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSetChannelMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Set target polarity
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response setTargetPolarity(org.datacenter.parsedata.grpc.photoelectric.PolarityControl request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSetTargetPolarityMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Set IR polarity
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response setIRPolarity(org.datacenter.parsedata.grpc.photoelectric.PolarityControl request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSetIRPolarityMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Get Angle Data
     * </pre>
     */
    public org.datacenter.parsedata.grpc.photoelectric.AngleData getAngleData(org.datacenter.parsedata.grpc.photoelectric.AngleRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetAngleDataMethod(), getCallOptions(), request);
    }
  }

  /**
   */
  public static final class PhotoelectricServiceFutureStub extends io.grpc.stub.AbstractFutureStub<PhotoelectricServiceFutureStub> {
    private PhotoelectricServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected PhotoelectricServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new PhotoelectricServiceFutureStub(channel, callOptions);
    }

    /**
     * <pre>
     * Get all photoelectric devices
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.photoelectric.DeviceList> getPhotoelectricDevices(
        org.datacenter.parsedata.grpc.common.Empty request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetPhotoelectricDevicesMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * init device
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> initNorth(
        org.datacenter.parsedata.grpc.photoelectric.InitNorthRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getInitNorthMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Set target parameters
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> setTargetParameters(
        org.datacenter.parsedata.grpc.photoelectric.TargetParameters request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSetTargetParametersMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Set corrections
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> setCorrections(
        org.datacenter.parsedata.grpc.photoelectric.Corrections request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSetCorrectionsMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Set navigation parameters
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> setNavigationParameters(
        org.datacenter.parsedata.grpc.photoelectric.NavigationParameters request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSetNavigationParametersMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Control servo
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> controlServo(
        org.datacenter.parsedata.grpc.photoelectric.ServoControl request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getControlServoMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Set work mode
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> setWorkMode(
        org.datacenter.parsedata.grpc.photoelectric.WorkMode request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSetWorkModeMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Set IR power
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> setIRPower(
        org.datacenter.parsedata.grpc.photoelectric.PowerControl request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSetIRPowerMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Set laser power
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> setLaserPower(
        org.datacenter.parsedata.grpc.photoelectric.PowerControl request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSetLaserPowerMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Set laser energy
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> setLaserEnergy(
        org.datacenter.parsedata.grpc.photoelectric.LaserEnergy request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSetLaserEnergyMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Launch or stop laser
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> launchOrStop(
        org.datacenter.parsedata.grpc.photoelectric.LaunchControl request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getLaunchOrStopMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Set zero position
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> setZeroPosition(
        org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSetZeroPositionMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Set tracking mode
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> setTrackingMode(
        org.datacenter.parsedata.grpc.photoelectric.TrackingMode request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSetTrackingModeMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Set capture mode
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> setCaptureMode(
        org.datacenter.parsedata.grpc.photoelectric.CaptureMode request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSetCaptureModeMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Set guidance mode
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> setRadarGuidanceMode(
        org.datacenter.parsedata.grpc.photoelectric.RadarGuidanceParameters request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSetRadarGuidanceModeMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Set guidance mode
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> setMixGuidanceMode(
        org.datacenter.parsedata.grpc.photoelectric.MixGuidanceParameters request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSetMixGuidanceModeMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Cancel guidance mode
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> cancelGuidanceMode(
        org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCancelGuidanceModeMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Manipulate device
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> manipulate(
        org.datacenter.parsedata.grpc.photoelectric.ManipulateCommand request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getManipulateMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Set channel
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> setChannel(
        org.datacenter.parsedata.grpc.photoelectric.ChannelControl request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSetChannelMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Set target polarity
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> setTargetPolarity(
        org.datacenter.parsedata.grpc.photoelectric.PolarityControl request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSetTargetPolarityMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Set IR polarity
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> setIRPolarity(
        org.datacenter.parsedata.grpc.photoelectric.PolarityControl request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSetIRPolarityMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Get Angle Data
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.photoelectric.AngleData> getAngleData(
        org.datacenter.parsedata.grpc.photoelectric.AngleRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetAngleDataMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_GET_PHOTOELECTRIC_DEVICES = 0;
  private static final int METHODID_INIT_NORTH = 1;
  private static final int METHODID_SET_TARGET_PARAMETERS = 2;
  private static final int METHODID_SET_CORRECTIONS = 3;
  private static final int METHODID_SET_NAVIGATION_PARAMETERS = 4;
  private static final int METHODID_CONTROL_SERVO = 5;
  private static final int METHODID_SET_WORK_MODE = 6;
  private static final int METHODID_SET_IRPOWER = 7;
  private static final int METHODID_SET_LASER_POWER = 8;
  private static final int METHODID_SET_LASER_ENERGY = 9;
  private static final int METHODID_LAUNCH_OR_STOP = 10;
  private static final int METHODID_SET_ZERO_POSITION = 11;
  private static final int METHODID_SET_TRACKING_MODE = 12;
  private static final int METHODID_SET_CAPTURE_MODE = 13;
  private static final int METHODID_SET_RADAR_GUIDANCE_MODE = 14;
  private static final int METHODID_SET_MIX_GUIDANCE_MODE = 15;
  private static final int METHODID_CANCEL_GUIDANCE_MODE = 16;
  private static final int METHODID_MANIPULATE = 17;
  private static final int METHODID_SET_CHANNEL = 18;
  private static final int METHODID_SET_TARGET_POLARITY = 19;
  private static final int METHODID_SET_IRPOLARITY = 20;
  private static final int METHODID_GET_ANGLE_DATA = 21;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final PhotoelectricServiceImplBase serviceImpl;
    private final int methodId;

    MethodHandlers(PhotoelectricServiceImplBase serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_GET_PHOTOELECTRIC_DEVICES:
          serviceImpl.getPhotoelectricDevices((org.datacenter.parsedata.grpc.common.Empty) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.photoelectric.DeviceList>) responseObserver);
          break;
        case METHODID_INIT_NORTH:
          serviceImpl.initNorth((org.datacenter.parsedata.grpc.photoelectric.InitNorthRequest) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_SET_TARGET_PARAMETERS:
          serviceImpl.setTargetParameters((org.datacenter.parsedata.grpc.photoelectric.TargetParameters) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_SET_CORRECTIONS:
          serviceImpl.setCorrections((org.datacenter.parsedata.grpc.photoelectric.Corrections) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_SET_NAVIGATION_PARAMETERS:
          serviceImpl.setNavigationParameters((org.datacenter.parsedata.grpc.photoelectric.NavigationParameters) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_CONTROL_SERVO:
          serviceImpl.controlServo((org.datacenter.parsedata.grpc.photoelectric.ServoControl) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_SET_WORK_MODE:
          serviceImpl.setWorkMode((org.datacenter.parsedata.grpc.photoelectric.WorkMode) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_SET_IRPOWER:
          serviceImpl.setIRPower((org.datacenter.parsedata.grpc.photoelectric.PowerControl) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_SET_LASER_POWER:
          serviceImpl.setLaserPower((org.datacenter.parsedata.grpc.photoelectric.PowerControl) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_SET_LASER_ENERGY:
          serviceImpl.setLaserEnergy((org.datacenter.parsedata.grpc.photoelectric.LaserEnergy) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_LAUNCH_OR_STOP:
          serviceImpl.launchOrStop((org.datacenter.parsedata.grpc.photoelectric.LaunchControl) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_SET_ZERO_POSITION:
          serviceImpl.setZeroPosition((org.datacenter.parsedata.grpc.common.DeviceId) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_SET_TRACKING_MODE:
          serviceImpl.setTrackingMode((org.datacenter.parsedata.grpc.photoelectric.TrackingMode) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_SET_CAPTURE_MODE:
          serviceImpl.setCaptureMode((org.datacenter.parsedata.grpc.photoelectric.CaptureMode) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_SET_RADAR_GUIDANCE_MODE:
          serviceImpl.setRadarGuidanceMode((org.datacenter.parsedata.grpc.photoelectric.RadarGuidanceParameters) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_SET_MIX_GUIDANCE_MODE:
          serviceImpl.setMixGuidanceMode((org.datacenter.parsedata.grpc.photoelectric.MixGuidanceParameters) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_CANCEL_GUIDANCE_MODE:
          serviceImpl.cancelGuidanceMode((org.datacenter.parsedata.grpc.common.DeviceId) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_MANIPULATE:
          serviceImpl.manipulate((org.datacenter.parsedata.grpc.photoelectric.ManipulateCommand) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_SET_CHANNEL:
          serviceImpl.setChannel((org.datacenter.parsedata.grpc.photoelectric.ChannelControl) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_SET_TARGET_POLARITY:
          serviceImpl.setTargetPolarity((org.datacenter.parsedata.grpc.photoelectric.PolarityControl) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_SET_IRPOLARITY:
          serviceImpl.setIRPolarity((org.datacenter.parsedata.grpc.photoelectric.PolarityControl) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_GET_ANGLE_DATA:
          serviceImpl.getAngleData((org.datacenter.parsedata.grpc.photoelectric.AngleRequest) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.photoelectric.AngleData>) responseObserver);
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

  private static abstract class PhotoelectricServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    PhotoelectricServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return org.datacenter.parsedata.grpc.photoelectric.PhotoelectricProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("PhotoelectricService");
    }
  }

  private static final class PhotoelectricServiceFileDescriptorSupplier
      extends PhotoelectricServiceBaseDescriptorSupplier {
    PhotoelectricServiceFileDescriptorSupplier() {}
  }

  private static final class PhotoelectricServiceMethodDescriptorSupplier
      extends PhotoelectricServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final String methodName;

    PhotoelectricServiceMethodDescriptorSupplier(String methodName) {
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
      synchronized (PhotoelectricServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new PhotoelectricServiceFileDescriptorSupplier())
              .addMethod(getGetPhotoelectricDevicesMethod())
              .addMethod(getInitNorthMethod())
              .addMethod(getSetTargetParametersMethod())
              .addMethod(getSetCorrectionsMethod())
              .addMethod(getSetNavigationParametersMethod())
              .addMethod(getControlServoMethod())
              .addMethod(getSetWorkModeMethod())
              .addMethod(getSetIRPowerMethod())
              .addMethod(getSetLaserPowerMethod())
              .addMethod(getSetLaserEnergyMethod())
              .addMethod(getLaunchOrStopMethod())
              .addMethod(getSetZeroPositionMethod())
              .addMethod(getSetTrackingModeMethod())
              .addMethod(getSetCaptureModeMethod())
              .addMethod(getSetRadarGuidanceModeMethod())
              .addMethod(getSetMixGuidanceModeMethod())
              .addMethod(getCancelGuidanceModeMethod())
              .addMethod(getManipulateMethod())
              .addMethod(getSetChannelMethod())
              .addMethod(getSetTargetPolarityMethod())
              .addMethod(getSetIRPolarityMethod())
              .addMethod(getGetAngleDataMethod())
              .build();
        }
      }
    }
    return result;
  }
}
