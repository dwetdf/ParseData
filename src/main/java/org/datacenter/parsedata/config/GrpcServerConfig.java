package org.datacenter.parsedata.config;
/**
 * @author : [dou427]
 * @description : grpc服务配置
 */

import io.grpc.Server;
import io.grpc.ServerBuilder;
import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.grpcImpl.ConfigServiceImpl;
import org.datacenter.parsedata.grpcImpl.PhotoelectricServiceImpl;
import org.datacenter.parsedata.grpcImpl.UavServiceImpl;
import org.datacenter.parsedata.grpcImpl.RadarServiceImpl;
import org.datacenter.parsedata.grpcImpl.CameraServiceImpl;
import org.datacenter.parsedata.grpcImpl.TalentServiceImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.grpc.BindableService;

@Configuration
@Slf4j
public class GrpcServerConfig {
    @Value("${grpc.server.port:9090}")
    private int grpcServerPort;

    @Bean
    public Server grpcServer(ConfigServiceImpl configService, 
                           PhotoelectricServiceImpl photoelectricService,
                           UavServiceImpl uavService,
                           RadarServiceImpl radarService,
                             CameraServiceImpl cameraService,
                             TalentServiceImpl talentService) {
        Server server = ServerBuilder.forPort(grpcServerPort)
                .addService(((BindableService) configService))
                .addService(((BindableService) photoelectricService))
                .addService(((BindableService) uavService))
                .addService(((BindableService) radarService))
                .addService(((BindableService) talentService))
                .addService(((BindableService) cameraService))
                .build();

        try {
            server.start();
            log.info("gRPC Server started on port {}", grpcServerPort);
            
            // Add shutdown hook
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                log.info("Shutting down gRPC server");
                server.shutdown();
            }));
        } catch (Exception e) {
            log.error("Failed to start gRPC server", e);
        }

        return server;
    }
} 