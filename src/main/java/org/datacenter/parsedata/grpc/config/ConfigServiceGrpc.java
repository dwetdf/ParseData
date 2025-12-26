package org.datacenter.parsedata.grpc.config;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 * <pre>
 * Device configuration service
 * </pre>
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.51.0)",
    comments = "Source: config.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class ConfigServiceGrpc {

  private ConfigServiceGrpc() {}

  public static final String SERVICE_NAME = "config.ConfigService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.Empty,
      org.datacenter.parsedata.grpc.config.DeviceConfig> getGetConfigMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetConfig",
      requestType = org.datacenter.parsedata.grpc.common.Empty.class,
      responseType = org.datacenter.parsedata.grpc.config.DeviceConfig.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.Empty,
      org.datacenter.parsedata.grpc.config.DeviceConfig> getGetConfigMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.Empty, org.datacenter.parsedata.grpc.config.DeviceConfig> getGetConfigMethod;
    if ((getGetConfigMethod = ConfigServiceGrpc.getGetConfigMethod) == null) {
      synchronized (ConfigServiceGrpc.class) {
        if ((getGetConfigMethod = ConfigServiceGrpc.getGetConfigMethod) == null) {
          ConfigServiceGrpc.getGetConfigMethod = getGetConfigMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.common.Empty, org.datacenter.parsedata.grpc.config.DeviceConfig>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetConfig"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Empty.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.config.DeviceConfig.getDefaultInstance()))
              .setSchemaDescriptor(new ConfigServiceMethodDescriptorSupplier("GetConfig"))
              .build();
        }
      }
    }
    return getGetConfigMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.config.DeviceConfig,
      org.datacenter.parsedata.grpc.common.Response> getAddDevicesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AddDevices",
      requestType = org.datacenter.parsedata.grpc.config.DeviceConfig.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.config.DeviceConfig,
      org.datacenter.parsedata.grpc.common.Response> getAddDevicesMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.config.DeviceConfig, org.datacenter.parsedata.grpc.common.Response> getAddDevicesMethod;
    if ((getAddDevicesMethod = ConfigServiceGrpc.getAddDevicesMethod) == null) {
      synchronized (ConfigServiceGrpc.class) {
        if ((getAddDevicesMethod = ConfigServiceGrpc.getAddDevicesMethod) == null) {
          ConfigServiceGrpc.getAddDevicesMethod = getAddDevicesMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.config.DeviceConfig, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "AddDevices"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.config.DeviceConfig.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new ConfigServiceMethodDescriptorSupplier("AddDevices"))
              .build();
        }
      }
    }
    return getAddDevicesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.config.Device,
      org.datacenter.parsedata.grpc.common.Response> getAddDeviceMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AddDevice",
      requestType = org.datacenter.parsedata.grpc.config.Device.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.config.Device,
      org.datacenter.parsedata.grpc.common.Response> getAddDeviceMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.config.Device, org.datacenter.parsedata.grpc.common.Response> getAddDeviceMethod;
    if ((getAddDeviceMethod = ConfigServiceGrpc.getAddDeviceMethod) == null) {
      synchronized (ConfigServiceGrpc.class) {
        if ((getAddDeviceMethod = ConfigServiceGrpc.getAddDeviceMethod) == null) {
          ConfigServiceGrpc.getAddDeviceMethod = getAddDeviceMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.config.Device, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "AddDevice"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.config.Device.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new ConfigServiceMethodDescriptorSupplier("AddDevice"))
              .build();
        }
      }
    }
    return getAddDeviceMethod;
  }

  private static volatile io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.common.Response> getRemoveDeviceMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "RemoveDevice",
      requestType = org.datacenter.parsedata.grpc.common.DeviceId.class,
      responseType = org.datacenter.parsedata.grpc.common.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId,
      org.datacenter.parsedata.grpc.common.Response> getRemoveDeviceMethod() {
    io.grpc.MethodDescriptor<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.common.Response> getRemoveDeviceMethod;
    if ((getRemoveDeviceMethod = ConfigServiceGrpc.getRemoveDeviceMethod) == null) {
      synchronized (ConfigServiceGrpc.class) {
        if ((getRemoveDeviceMethod = ConfigServiceGrpc.getRemoveDeviceMethod) == null) {
          ConfigServiceGrpc.getRemoveDeviceMethod = getRemoveDeviceMethod =
              io.grpc.MethodDescriptor.<org.datacenter.parsedata.grpc.common.DeviceId, org.datacenter.parsedata.grpc.common.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "RemoveDevice"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.DeviceId.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  org.datacenter.parsedata.grpc.common.Response.getDefaultInstance()))
              .setSchemaDescriptor(new ConfigServiceMethodDescriptorSupplier("RemoveDevice"))
              .build();
        }
      }
    }
    return getRemoveDeviceMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static ConfigServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ConfigServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ConfigServiceStub>() {
        @java.lang.Override
        public ConfigServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ConfigServiceStub(channel, callOptions);
        }
      };
    return ConfigServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static ConfigServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ConfigServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ConfigServiceBlockingStub>() {
        @java.lang.Override
        public ConfigServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ConfigServiceBlockingStub(channel, callOptions);
        }
      };
    return ConfigServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static ConfigServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ConfigServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ConfigServiceFutureStub>() {
        @java.lang.Override
        public ConfigServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ConfigServiceFutureStub(channel, callOptions);
        }
      };
    return ConfigServiceFutureStub.newStub(factory, channel);
  }

  /**
   * <pre>
   * Device configuration service
   * </pre>
   */
  public static abstract class ConfigServiceImplBase implements io.grpc.BindableService {

    /**
     * <pre>
     * Get current configuration
     * </pre>
     */
    public void getConfig(org.datacenter.parsedata.grpc.common.Empty request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.config.DeviceConfig> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetConfigMethod(), responseObserver);
    }

    /**
     * <pre>
     * Add multiple devices
     * </pre>
     */
    public void addDevices(org.datacenter.parsedata.grpc.config.DeviceConfig request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getAddDevicesMethod(), responseObserver);
    }

    /**
     * <pre>
     * Add single device
     * </pre>
     */
    public void addDevice(org.datacenter.parsedata.grpc.config.Device request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getAddDeviceMethod(), responseObserver);
    }

    /**
     * <pre>
     * Remove device
     * </pre>
     */
    public void removeDevice(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getRemoveDeviceMethod(), responseObserver);
    }

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
          .addMethod(
            getGetConfigMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.common.Empty,
                org.datacenter.parsedata.grpc.config.DeviceConfig>(
                  this, METHODID_GET_CONFIG)))
          .addMethod(
            getAddDevicesMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.config.DeviceConfig,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_ADD_DEVICES)))
          .addMethod(
            getAddDeviceMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.config.Device,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_ADD_DEVICE)))
          .addMethod(
            getRemoveDeviceMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
              new MethodHandlers<
                org.datacenter.parsedata.grpc.common.DeviceId,
                org.datacenter.parsedata.grpc.common.Response>(
                  this, METHODID_REMOVE_DEVICE)))
          .build();
    }
  }

  /**
   * <pre>
   * Device configuration service
   * </pre>
   */
  public static final class ConfigServiceStub extends io.grpc.stub.AbstractAsyncStub<ConfigServiceStub> {
    private ConfigServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ConfigServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ConfigServiceStub(channel, callOptions);
    }

    /**
     * <pre>
     * Get current configuration
     * </pre>
     */
    public void getConfig(org.datacenter.parsedata.grpc.common.Empty request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.config.DeviceConfig> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetConfigMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Add multiple devices
     * </pre>
     */
    public void addDevices(org.datacenter.parsedata.grpc.config.DeviceConfig request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getAddDevicesMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Add single device
     * </pre>
     */
    public void addDevice(org.datacenter.parsedata.grpc.config.Device request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getAddDeviceMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Remove device
     * </pre>
     */
    public void removeDevice(org.datacenter.parsedata.grpc.common.DeviceId request,
        io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getRemoveDeviceMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * <pre>
   * Device configuration service
   * </pre>
   */
  public static final class ConfigServiceBlockingStub extends io.grpc.stub.AbstractBlockingStub<ConfigServiceBlockingStub> {
    private ConfigServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ConfigServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ConfigServiceBlockingStub(channel, callOptions);
    }

    /**
     * <pre>
     * Get current configuration
     * </pre>
     */
    public org.datacenter.parsedata.grpc.config.DeviceConfig getConfig(org.datacenter.parsedata.grpc.common.Empty request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetConfigMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Add multiple devices
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response addDevices(org.datacenter.parsedata.grpc.config.DeviceConfig request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getAddDevicesMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Add single device
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response addDevice(org.datacenter.parsedata.grpc.config.Device request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getAddDeviceMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Remove device
     * </pre>
     */
    public org.datacenter.parsedata.grpc.common.Response removeDevice(org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getRemoveDeviceMethod(), getCallOptions(), request);
    }
  }

  /**
   * <pre>
   * Device configuration service
   * </pre>
   */
  public static final class ConfigServiceFutureStub extends io.grpc.stub.AbstractFutureStub<ConfigServiceFutureStub> {
    private ConfigServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ConfigServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ConfigServiceFutureStub(channel, callOptions);
    }

    /**
     * <pre>
     * Get current configuration
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.config.DeviceConfig> getConfig(
        org.datacenter.parsedata.grpc.common.Empty request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetConfigMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Add multiple devices
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> addDevices(
        org.datacenter.parsedata.grpc.config.DeviceConfig request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getAddDevicesMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Add single device
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> addDevice(
        org.datacenter.parsedata.grpc.config.Device request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getAddDeviceMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Remove device
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<org.datacenter.parsedata.grpc.common.Response> removeDevice(
        org.datacenter.parsedata.grpc.common.DeviceId request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getRemoveDeviceMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_GET_CONFIG = 0;
  private static final int METHODID_ADD_DEVICES = 1;
  private static final int METHODID_ADD_DEVICE = 2;
  private static final int METHODID_REMOVE_DEVICE = 3;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final ConfigServiceImplBase serviceImpl;
    private final int methodId;

    MethodHandlers(ConfigServiceImplBase serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_GET_CONFIG:
          serviceImpl.getConfig((org.datacenter.parsedata.grpc.common.Empty) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.config.DeviceConfig>) responseObserver);
          break;
        case METHODID_ADD_DEVICES:
          serviceImpl.addDevices((org.datacenter.parsedata.grpc.config.DeviceConfig) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_ADD_DEVICE:
          serviceImpl.addDevice((org.datacenter.parsedata.grpc.config.Device) request,
              (io.grpc.stub.StreamObserver<org.datacenter.parsedata.grpc.common.Response>) responseObserver);
          break;
        case METHODID_REMOVE_DEVICE:
          serviceImpl.removeDevice((org.datacenter.parsedata.grpc.common.DeviceId) request,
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

  private static abstract class ConfigServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    ConfigServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return org.datacenter.parsedata.grpc.config.ConfigProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("ConfigService");
    }
  }

  private static final class ConfigServiceFileDescriptorSupplier
      extends ConfigServiceBaseDescriptorSupplier {
    ConfigServiceFileDescriptorSupplier() {}
  }

  private static final class ConfigServiceMethodDescriptorSupplier
      extends ConfigServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final String methodName;

    ConfigServiceMethodDescriptorSupplier(String methodName) {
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
      synchronized (ConfigServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new ConfigServiceFileDescriptorSupplier())
              .addMethod(getGetConfigMethod())
              .addMethod(getAddDevicesMethod())
              .addMethod(getAddDeviceMethod())
              .addMethod(getRemoveDeviceMethod())
              .build();
        }
      }
    }
    return result;
  }
}
