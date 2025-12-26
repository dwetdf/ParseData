package org.datacenter.parsedata.grpc.uav;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 * <pre>
 * UAV Service definition
 * </pre>
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.51.0)",
    comments = "Source: uav.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class UavServiceGrpc {

  private UavServiceGrpc() {}

  public static final String SERVICE_NAME = "uav.UavService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.Empty,
      org.datacenter.parsedata.grpc.uav.DeviceListResponse> getGetElectricInvestigationDevicesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetElectricInvestigationDevices",
      requestType = org.datacenter.parsedata.grpc.common.Empty.class,
      responseType = org.datacenter.parsedata.grpc.uav.DeviceListResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.Empty,
      org.datacenter.parsedata.grpc.uav.DeviceListResponse> getGetElectricInvestigationDevicesMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.Empty, org.datacenter.parsedata.grpc.uav.DeviceListResponse> getGetElectricInvestigationDevicesMethod;
    if ((getGetElectricInvestigationDevicesMethod = UavServiceGrpc.getGetElectricInvestigationDevicesMethod) == null) {
      synchronized (UavServiceGrpc.class) {
        if ((getGetElectricInvestigationDevicesMethod = UavServiceGrpc.getGetElectricInvestigationDevicesMethod) == null) {
          UavServiceGrpc.getGetElectricInvestigationDevicesMethod = getGetElectricInvestigationDevicesMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.common.Empty, org.datacenter.parsedata.grpc.uav.DeviceListResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetElectricInvestigationDevices"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Empty.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.uav.DeviceListResponse.getDefaultInstance()))
              .setSchemaDescriptor(new UavServiceMethodDescriptorSupplier("GetElectricInvestigationDevices"))
              .build();
        }
      }
    }
    return getGetElectricInvestigationDevicesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.common.Response> getGetUavMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetUav",
      requestType = org.datacenter.parsedata.grpc.common.DeviceId.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.common.Response> getGetUavMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.common.Response> getGetUavMethod;
    if ((getGetUavMethod = UavServiceGrpc.getGetUavMethod) == null) {
      synchronized (UavServiceGrpc.class) {
        if ((getGetUavMethod = UavServiceGrpc.getGetUavMethod) == null) {
          UavServiceGrpc.getGetUavMethod = getGetUavMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetUav"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.DeviceId.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new UavServiceMethodDescriptorSupplier("GetUav"))
              .build();
        }
      }
    }
    return getGetUavMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.uav.SystemConfigResponse> getGetSystemConfigMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetSystemConfig",
      requestType = org.datacenter.parsedata.grpc.common.DeviceId.class,
      responseType = org.datacenter.parsedata.grpc.uav.SystemConfigResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.uav.SystemConfigResponse> getGetSystemConfigMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.uav.SystemConfigResponse> getGetSystemConfigMethod;
    if ((getGetSystemConfigMethod = UavServiceGrpc.getGetSystemConfigMethod) == null) {
      synchronized (UavServiceGrpc.class) {
        if ((getGetSystemConfigMethod = UavServiceGrpc.getGetSystemConfigMethod) == null) {
          UavServiceGrpc.getGetSystemConfigMethod = getGetSystemConfigMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.uav.SystemConfigResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetSystemConfig"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.DeviceId.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.uav.SystemConfigResponse.getDefaultInstance()))
              .setSchemaDescriptor(new UavServiceMethodDescriptorSupplier("GetSystemConfig"))
              .build();
        }
      }
    }
    return getGetSystemConfigMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.uav.DefenseConfigRequest,
      org.datacenter.parsedata.grpc.common.Response> getSetDefenseConfigMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SetDefenseConfig",
      requestType = org.datacenter.parsedata.grpc.uav.DefenseConfigRequest.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.uav.DefenseConfigRequest,
      org.datacenter.parsedata.grpc.common.Response> getSetDefenseConfigMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.uav.DefenseConfigRequest, org.datacenter.parsedata.grpc.common.Response> getSetDefenseConfigMethod;
    if ((getSetDefenseConfigMethod = UavServiceGrpc.getSetDefenseConfigMethod) == null) {
      synchronized (UavServiceGrpc.class) {
        if ((getSetDefenseConfigMethod = UavServiceGrpc.getSetDefenseConfigMethod) == null) {
          UavServiceGrpc.getSetDefenseConfigMethod = getSetDefenseConfigMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.uav.DefenseConfigRequest, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SetDefenseConfig"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.uav.DefenseConfigRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new UavServiceMethodDescriptorSupplier("SetDefenseConfig"))
              .build();
        }
      }
    }
    return getSetDefenseConfigMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.uav.AttackAutoRequest,
      org.datacenter.parsedata.grpc.common.Response> getSetAttackAutoMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SetAttackAuto",
      requestType = org.datacenter.parsedata.grpc.uav.AttackAutoRequest.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.uav.AttackAutoRequest,
      org.datacenter.parsedata.grpc.common.Response> getSetAttackAutoMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.uav.AttackAutoRequest, org.datacenter.parsedata.grpc.common.Response> getSetAttackAutoMethod;
    if ((getSetAttackAutoMethod = UavServiceGrpc.getSetAttackAutoMethod) == null) {
      synchronized (UavServiceGrpc.class) {
        if ((getSetAttackAutoMethod = UavServiceGrpc.getSetAttackAutoMethod) == null) {
          UavServiceGrpc.getSetAttackAutoMethod = getSetAttackAutoMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.uav.AttackAutoRequest, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SetAttackAuto"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.uav.AttackAutoRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new UavServiceMethodDescriptorSupplier("SetAttackAuto"))
              .build();
        }
      }
    }
    return getSetAttackAutoMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static UavServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<UavServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<UavServiceStub>() {
        @java.lang.Override
        public UavServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new UavServiceStub(channel, callOptions);
        }
      };
    return UavServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static UavServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<UavServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<UavServiceBlockingStub>() {
        @java.lang.Override
        public UavServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new UavServiceBlockingStub(channel, callOptions);
        }
      };
    return UavServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static UavServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<UavServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<UavServiceFutureStub>() {
        @java.lang.Override
        public UavServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new UavServiceFutureStub(channel, callOptions);
        }
      };
    return UavServiceFutureStub.newStub(factory, channel);
  }

  /**
   * <pre>
   * UAV Service definition
   * </pre>
   */
  public static abstract class UavServiceImplBase implements io.grpc.BindableService {

    /**
     * <pre>
     * 获取设备列表
     * </pre>
     */
    public void getElectricInvestigationDevices(org.datacenter.parsedata.grpc.common.Empty request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.uav.DeviceListResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetElectricInvestigationDevicesMethod(), responseObserver);
    }

    /**
     */
    public void getUav(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetUavMethod(), responseObserver);
    }

    /**
     * <pre>
     * 获取系统配置
     * </pre>
     */
    public void getSystemConfig(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.uav.SystemConfigResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetSystemConfigMethod(), responseObserver);
    }

    /**
     * <pre>
     * 设置防御配置
     * </pre>
     */
    public void setDefenseConfig(org.datacenter.parsedata.grpc.uav.DefenseConfigRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSetDefenseConfigMethod(), responseObserver);
    }

    /**
     * <pre>
     * 设置自动攻击
     * </pre>
     */
    public void setAttackAuto(org.datacenter.parsedata.grpc.uav.AttackAutoRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSetAttackAutoMethod(), responseObserver);
    }

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
          .addMethod(
            getGetElectricInvestigationDevicesMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.common.Empty,
                org.datacenter.parsedata.grpc.uav.DeviceListResponse>(
                  this, METHODID_GET_ELECTRIC_INVESTIGATION_DEVICES)))
          .addMethod(
            getGetUavMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.common.DeviceId,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_GET_UAV)))
          .addMethod(
            getGetSystemConfigMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.common.DeviceId,
                org.datacenter.parsedata.grpc.uav.SystemConfigResponse>(
                  this, METHODID_GET_SYSTEM_CONFIG)))
          .addMethod(
            getSetDefenseConfigMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.uav.DefenseConfigRequest,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SET_DEFENSE_CONFIG)))
          .addMethod(
            getSetAttackAutoMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.uav.AttackAutoRequest,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SET_ATTACK_AUTO)))
          .build();
    }
  }

  /**
   * <pre>
   * UAV Service definition
   * </pre>
   */
  public static final class UavServiceStub extends io.grpc.stub.AbstractAsyncStub<UavServiceStub> {
    private UavServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected UavServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new UavServiceStub(channel, callOptions);
    }

    /**
     * <pre>
     * 获取设备列表
     * </pre>
     */
    public void getElectricInvestigationDevices(org.datacenter.parsedata.grpc.common.Empty request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.uav.DeviceListResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetElectricInvestigationDevicesMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void getUav(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetUavMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 获取系统配置
     * </pre>
     */
    public void getSystemConfig(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.uav.SystemConfigResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetSystemConfigMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 设置防御配置
     * </pre>
     */
    public void setDefenseConfig(org.datacenter.parsedata.grpc.uav.DefenseConfigRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSetDefenseConfigMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 设置自动攻击
     * </pre>
     */
    public void setAttackAuto(org.datacenter.parsedata.grpc.uav.AttackAutoRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSetAttackAutoMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * <pre>
   * UAV Service definition
   * </pre>
   */
  public static final class UavServiceBlockingStub extends io.grpc.stub.AbstractBlockingStub<UavServiceBlockingStub> {
    private UavServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected UavServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new UavServiceBlockingStub(channel, callOptions);
    }

    /**
     * <pre>
     * 获取设备列表
     * </pre>
     */
    public org.datacenter.parsedata.grpc.uav.DeviceListResponse getElectricInvestigationDevices(org.datacenter.parsedata.grpc.common.Empty request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetElectricInvestigationDevicesMethod(), getCallOptions(), request);
    }

    /**
     */
    public org.datacenter.parsedata.grpc.common.Response getUav(org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetUavMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 获取系统配置
     * </pre>
     */
    public org.datacenter.parsedata.grpc.uav.SystemConfigResponse getSystemConfig(org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetSystemConfigMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 设置防御配置
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response setDefenseConfig(org.datacenter.parsedata.grpc.uav.DefenseConfigRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSetDefenseConfigMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 设置自动攻击
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response setAttackAuto(org.datacenter.parsedata.grpc.uav.AttackAutoRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSetAttackAutoMethod(), getCallOptions(), request);
    }
  }

  /**
   * <pre>
   * UAV Service definition
   * </pre>
   */
  public static final class UavServiceFutureStub extends io.grpc.stub.AbstractFutureStub<UavServiceFutureStub> {
    private UavServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected UavServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new UavServiceFutureStub(channel, callOptions);
    }

    /**
     * <pre>
     * 获取设备列表
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.uav.DeviceListResponse> getElectricInvestigationDevices(
        org.datacenter.parsedata.grpc.common.Empty request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetElectricInvestigationDevicesMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> getUav(
        org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetUavMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 获取系统配置
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.uav.SystemConfigResponse> getSystemConfig(
        org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetSystemConfigMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 设置防御配置
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> setDefenseConfig(
        org.datacenter.parsedata.grpc.uav.DefenseConfigRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSetDefenseConfigMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 设置自动攻击
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> setAttackAuto(
        org.datacenter.parsedata.grpc.uav.AttackAutoRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSetAttackAutoMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_GET_ELECTRIC_INVESTIGATION_DEVICES = 0;
  private static final int METHODID_GET_UAV = 1;
  private static final int METHODID_GET_SYSTEM_CONFIG = 2;
  private static final int METHODID_SET_DEFENSE_CONFIG = 3;
  private static final int METHODID_SET_ATTACK_AUTO = 4;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final UavServiceImplBase serviceImpl;
    private final int methodId;

    MethodHandlers(UavServiceImplBase serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_GET_ELECTRIC_INVESTIGATION_DEVICES:
          serviceImpl.getElectricInvestigationDevices((org.datacenter.parsedata.grpc.common.Empty) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.uav.DeviceListResponse>) responseObserver);
          break;
        case METHODID_GET_UAV:
          serviceImpl.getUav((org.datacenter.parsedata.grpc.common.DeviceId) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_GET_SYSTEM_CONFIG:
          serviceImpl.getSystemConfig((org.datacenter.parsedata.grpc.common.DeviceId) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.uav.SystemConfigResponse>) responseObserver);
          break;
        case METHODID_SET_DEFENSE_CONFIG:
          serviceImpl.setDefenseConfig((org.datacenter.parsedata.grpc.uav.DefenseConfigRequest) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_SET_ATTACK_AUTO:
          serviceImpl.setAttackAuto((org.datacenter.parsedata.grpc.uav.AttackAutoRequest) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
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

  private static abstract class UavServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    UavServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return org.datacenter.parsedata.grpc.uav.UavProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("UavService");
    }
  }

  private static final class UavServiceFileDescriptorSupplier
      extends UavServiceBaseDescriptorSupplier {
    UavServiceFileDescriptorSupplier() {}
  }

  private static final class UavServiceMethodDescriptorSupplier
      extends UavServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final String methodName;

    UavServiceMethodDescriptorSupplier(String methodName) {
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
      synchronized (UavServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new UavServiceFileDescriptorSupplier())
              .addMethod(getGetElectricInvestigationDevicesMethod())
              .addMethod(getGetUavMethod())
              .addMethod(getGetSystemConfigMethod())
              .addMethod(getSetDefenseConfigMethod())
              .addMethod(getSetAttackAutoMethod())
              .build();
        }
      }
    }
    return result;
  }
}
