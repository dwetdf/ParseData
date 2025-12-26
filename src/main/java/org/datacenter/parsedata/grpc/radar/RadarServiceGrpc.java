package org.datacenter.parsedata.grpc.radar;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 * <pre>
 * Radar Service definition
 * </pre>
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.51.0)",
    comments = "Source: radar.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class RadarServiceGrpc {

  private RadarServiceGrpc() {}

  public static final String SERVICE_NAME = "radar.RadarService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.Empty,
      org.datacenter.parsedata.grpc.radar.DeviceListResponse> getGetRadarDevicesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetRadarDevices",
      requestType = org.datacenter.parsedata.grpc.common.Empty.class,
      responseType = org.datacenter.parsedata.grpc.radar.DeviceListResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.Empty,
      org.datacenter.parsedata.grpc.radar.DeviceListResponse> getGetRadarDevicesMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.Empty, org.datacenter.parsedata.grpc.radar.DeviceListResponse> getGetRadarDevicesMethod;
    if ((getGetRadarDevicesMethod = RadarServiceGrpc.getGetRadarDevicesMethod) == null) {
      synchronized (RadarServiceGrpc.class) {
        if ((getGetRadarDevicesMethod = RadarServiceGrpc.getGetRadarDevicesMethod) == null) {
          RadarServiceGrpc.getGetRadarDevicesMethod = getGetRadarDevicesMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.common.Empty, org.datacenter.parsedata.grpc.radar.DeviceListResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetRadarDevices"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Empty.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.radar.DeviceListResponse.getDefaultInstance()))
              .setSchemaDescriptor(new RadarServiceMethodDescriptorSupplier("GetRadarDevices"))
              .build();
        }
      }
    }
    return getGetRadarDevicesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.common.Response> getGetTargetsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetTargets",
      requestType = org.datacenter.parsedata.grpc.common.DeviceId.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.common.Response> getGetTargetsMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.common.Response> getGetTargetsMethod;
    if ((getGetTargetsMethod = RadarServiceGrpc.getGetTargetsMethod) == null) {
      synchronized (RadarServiceGrpc.class) {
        if ((getGetTargetsMethod = RadarServiceGrpc.getGetTargetsMethod) == null) {
          RadarServiceGrpc.getGetTargetsMethod = getGetTargetsMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetTargets"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.DeviceId.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new RadarServiceMethodDescriptorSupplier("GetTargets"))
              .build();
        }
      }
    }
    return getGetTargetsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.common.Response> getSetStandbyModeMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SetStandbyMode",
      requestType = org.datacenter.parsedata.grpc.common.DeviceId.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.common.Response> getSetStandbyModeMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.common.Response> getSetStandbyModeMethod;
    if ((getSetStandbyModeMethod = RadarServiceGrpc.getSetStandbyModeMethod) == null) {
      synchronized (RadarServiceGrpc.class) {
        if ((getSetStandbyModeMethod = RadarServiceGrpc.getSetStandbyModeMethod) == null) {
          RadarServiceGrpc.getSetStandbyModeMethod = getSetStandbyModeMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SetStandbyMode"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.DeviceId.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new RadarServiceMethodDescriptorSupplier("SetStandbyMode"))
              .build();
        }
      }
    }
    return getSetStandbyModeMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.radar.SearchModeRequest,
      org.datacenter.parsedata.grpc.common.Response> getSetSearchModeMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SetSearchMode",
      requestType = org.datacenter.parsedata.grpc.radar.SearchModeRequest.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.radar.SearchModeRequest,
      org.datacenter.parsedata.grpc.common.Response> getSetSearchModeMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.radar.SearchModeRequest, org.datacenter.parsedata.grpc.common.Response> getSetSearchModeMethod;
    if ((getSetSearchModeMethod = RadarServiceGrpc.getSetSearchModeMethod) == null) {
      synchronized (RadarServiceGrpc.class) {
        if ((getSetSearchModeMethod = RadarServiceGrpc.getSetSearchModeMethod) == null) {
          RadarServiceGrpc.getSetSearchModeMethod = getSetSearchModeMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.radar.SearchModeRequest, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SetSearchMode"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.radar.SearchModeRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new RadarServiceMethodDescriptorSupplier("SetSearchMode"))
              .build();
        }
      }
    }
    return getSetSearchModeMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.radar.TrackModeRequest,
      org.datacenter.parsedata.grpc.common.Response> getEnterTrackModeMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "EnterTrackMode",
      requestType = org.datacenter.parsedata.grpc.radar.TrackModeRequest.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.radar.TrackModeRequest,
      org.datacenter.parsedata.grpc.common.Response> getEnterTrackModeMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.radar.TrackModeRequest, org.datacenter.parsedata.grpc.common.Response> getEnterTrackModeMethod;
    if ((getEnterTrackModeMethod = RadarServiceGrpc.getEnterTrackModeMethod) == null) {
      synchronized (RadarServiceGrpc.class) {
        if ((getEnterTrackModeMethod = RadarServiceGrpc.getEnterTrackModeMethod) == null) {
          RadarServiceGrpc.getEnterTrackModeMethod = getEnterTrackModeMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.radar.TrackModeRequest, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "EnterTrackMode"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.radar.TrackModeRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new RadarServiceMethodDescriptorSupplier("EnterTrackMode"))
              .build();
        }
      }
    }
    return getEnterTrackModeMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.radar.ExitTrackRequest,
      org.datacenter.parsedata.grpc.common.Response> getExitTrackModeMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ExitTrackMode",
      requestType = org.datacenter.parsedata.grpc.radar.ExitTrackRequest.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.radar.ExitTrackRequest,
      org.datacenter.parsedata.grpc.common.Response> getExitTrackModeMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.radar.ExitTrackRequest, org.datacenter.parsedata.grpc.common.Response> getExitTrackModeMethod;
    if ((getExitTrackModeMethod = RadarServiceGrpc.getExitTrackModeMethod) == null) {
      synchronized (RadarServiceGrpc.class) {
        if ((getExitTrackModeMethod = RadarServiceGrpc.getExitTrackModeMethod) == null) {
          RadarServiceGrpc.getExitTrackModeMethod = getExitTrackModeMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.radar.ExitTrackRequest, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ExitTrackMode"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.radar.ExitTrackRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new RadarServiceMethodDescriptorSupplier("ExitTrackMode"))
              .build();
        }
      }
    }
    return getExitTrackModeMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static RadarServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<RadarServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<RadarServiceStub>() {
        @java.lang.Override
        public RadarServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new RadarServiceStub(channel, callOptions);
        }
      };
    return RadarServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static RadarServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<RadarServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<RadarServiceBlockingStub>() {
        @java.lang.Override
        public RadarServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new RadarServiceBlockingStub(channel, callOptions);
        }
      };
    return RadarServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static RadarServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<RadarServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<RadarServiceFutureStub>() {
        @java.lang.Override
        public RadarServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new RadarServiceFutureStub(channel, callOptions);
        }
      };
    return RadarServiceFutureStub.newStub(factory, channel);
  }

  /**
   * <pre>
   * Radar Service definition
   * </pre>
   */
  public static abstract class RadarServiceImplBase implements io.grpc.BindableService {

    /**
     * <pre>
     * 获取雷达设备列表
     * </pre>
     */
    public void getRadarDevices(org.datacenter.parsedata.grpc.common.Empty request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.radar.DeviceListResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetRadarDevicesMethod(), responseObserver);
    }

    /**
     */
    public void getTargets(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetTargetsMethod(), responseObserver);
    }

    /**
     * <pre>
     * 设置待机模式
     * </pre>
     */
    public void setStandbyMode(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSetStandbyModeMethod(), responseObserver);
    }

    /**
     * <pre>
     * 设置搜索模式
     * </pre>
     */
    public void setSearchMode(org.datacenter.parsedata.grpc.radar.SearchModeRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSetSearchModeMethod(), responseObserver);
    }

    /**
     * <pre>
     * 进入跟踪模式
     * </pre>
     */
    public void enterTrackMode(org.datacenter.parsedata.grpc.radar.TrackModeRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getEnterTrackModeMethod(), responseObserver);
    }

    /**
     * <pre>
     * 退出跟踪模式
     * </pre>
     */
    public void exitTrackMode(org.datacenter.parsedata.grpc.radar.ExitTrackRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getExitTrackModeMethod(), responseObserver);
    }

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
          .addMethod(
            getGetRadarDevicesMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.common.Empty,
                org.datacenter.parsedata.grpc.radar.DeviceListResponse>(
                  this, METHODID_GET_RADAR_DEVICES)))
          .addMethod(
            getGetTargetsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.common.DeviceId,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_GET_TARGETS)))
          .addMethod(
            getSetStandbyModeMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.common.DeviceId,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SET_STANDBY_MODE)))
          .addMethod(
            getSetSearchModeMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.radar.SearchModeRequest,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_SET_SEARCH_MODE)))
          .addMethod(
            getEnterTrackModeMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.radar.TrackModeRequest,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_ENTER_TRACK_MODE)))
          .addMethod(
            getExitTrackModeMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.radar.ExitTrackRequest,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_EXIT_TRACK_MODE)))
          .build();
    }
  }

  /**
   * <pre>
   * Radar Service definition
   * </pre>
   */
  public static final class RadarServiceStub extends io.grpc.stub.AbstractAsyncStub<RadarServiceStub> {
    private RadarServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected RadarServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new RadarServiceStub(channel, callOptions);
    }

    /**
     * <pre>
     * 获取雷达设备列表
     * </pre>
     */
    public void getRadarDevices(org.datacenter.parsedata.grpc.common.Empty request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.radar.DeviceListResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetRadarDevicesMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void getTargets(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetTargetsMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 设置待机模式
     * </pre>
     */
    public void setStandbyMode(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSetStandbyModeMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 设置搜索模式
     * </pre>
     */
    public void setSearchMode(org.datacenter.parsedata.grpc.radar.SearchModeRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSetSearchModeMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 进入跟踪模式
     * </pre>
     */
    public void enterTrackMode(org.datacenter.parsedata.grpc.radar.TrackModeRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getEnterTrackModeMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 退出跟踪模式
     * </pre>
     */
    public void exitTrackMode(org.datacenter.parsedata.grpc.radar.ExitTrackRequest request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getExitTrackModeMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * <pre>
   * Radar Service definition
   * </pre>
   */
  public static final class RadarServiceBlockingStub extends io.grpc.stub.AbstractBlockingStub<RadarServiceBlockingStub> {
    private RadarServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected RadarServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new RadarServiceBlockingStub(channel, callOptions);
    }

    /**
     * <pre>
     * 获取雷达设备列表
     * </pre>
     */
    public org.datacenter.parsedata.grpc.radar.DeviceListResponse getRadarDevices(org.datacenter.parsedata.grpc.common.Empty request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetRadarDevicesMethod(), getCallOptions(), request);
    }

    /**
     */
    public org.datacenter.parsedata.grpc.common.Response getTargets(org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetTargetsMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 设置待机模式
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response setStandbyMode(org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSetStandbyModeMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 设置搜索模式
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response setSearchMode(org.datacenter.parsedata.grpc.radar.SearchModeRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSetSearchModeMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 进入跟踪模式
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response enterTrackMode(org.datacenter.parsedata.grpc.radar.TrackModeRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getEnterTrackModeMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 退出跟踪模式
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response exitTrackMode(org.datacenter.parsedata.grpc.radar.ExitTrackRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getExitTrackModeMethod(), getCallOptions(), request);
    }
  }

  /**
   * <pre>
   * Radar Service definition
   * </pre>
   */
  public static final class RadarServiceFutureStub extends io.grpc.stub.AbstractFutureStub<RadarServiceFutureStub> {
    private RadarServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected RadarServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new RadarServiceFutureStub(channel, callOptions);
    }

    /**
     * <pre>
     * 获取雷达设备列表
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.radar.DeviceListResponse> getRadarDevices(
        org.datacenter.parsedata.grpc.common.Empty request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetRadarDevicesMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> getTargets(
        org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetTargetsMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 设置待机模式
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> setStandbyMode(
        org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSetStandbyModeMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 设置搜索模式
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> setSearchMode(
        org.datacenter.parsedata.grpc.radar.SearchModeRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSetSearchModeMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 进入跟踪模式
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> enterTrackMode(
        org.datacenter.parsedata.grpc.radar.TrackModeRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getEnterTrackModeMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 退出跟踪模式
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> exitTrackMode(
        org.datacenter.parsedata.grpc.radar.ExitTrackRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getExitTrackModeMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_GET_RADAR_DEVICES = 0;
  private static final int METHODID_GET_TARGETS = 1;
  private static final int METHODID_SET_STANDBY_MODE = 2;
  private static final int METHODID_SET_SEARCH_MODE = 3;
  private static final int METHODID_ENTER_TRACK_MODE = 4;
  private static final int METHODID_EXIT_TRACK_MODE = 5;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final RadarServiceImplBase serviceImpl;
    private final int methodId;

    MethodHandlers(RadarServiceImplBase serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_GET_RADAR_DEVICES:
          serviceImpl.getRadarDevices((org.datacenter.parsedata.grpc.common.Empty) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.radar.DeviceListResponse>) responseObserver);
          break;
        case METHODID_GET_TARGETS:
          serviceImpl.getTargets((org.datacenter.parsedata.grpc.common.DeviceId) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_SET_STANDBY_MODE:
          serviceImpl.setStandbyMode((org.datacenter.parsedata.grpc.common.DeviceId) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_SET_SEARCH_MODE:
          serviceImpl.setSearchMode((org.datacenter.parsedata.grpc.radar.SearchModeRequest) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_ENTER_TRACK_MODE:
          serviceImpl.enterTrackMode((org.datacenter.parsedata.grpc.radar.TrackModeRequest) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_EXIT_TRACK_MODE:
          serviceImpl.exitTrackMode((org.datacenter.parsedata.grpc.radar.ExitTrackRequest) request,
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

  private static abstract class RadarServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    RadarServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return org.datacenter.parsedata.grpc.radar.RadarProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("RadarService");
    }
  }

  private static final class RadarServiceFileDescriptorSupplier
      extends RadarServiceBaseDescriptorSupplier {
    RadarServiceFileDescriptorSupplier() {}
  }

  private static final class RadarServiceMethodDescriptorSupplier
      extends RadarServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final String methodName;

    RadarServiceMethodDescriptorSupplier(String methodName) {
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
      synchronized (RadarServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new RadarServiceFileDescriptorSupplier())
              .addMethod(getGetRadarDevicesMethod())
              .addMethod(getGetTargetsMethod())
              .addMethod(getSetStandbyModeMethod())
              .addMethod(getSetSearchModeMethod())
              .addMethod(getEnterTrackModeMethod())
              .addMethod(getExitTrackModeMethod())
              .build();
        }
      }
    }
    return result;
  }
}
