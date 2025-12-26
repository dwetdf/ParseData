package org.datacenter.parsedata.config;
/**
 * @author : [dou427]
 * @description : grpc服务配置 - 优化版，支持自定义线程池和性能调优
 * @version 2.0 - 修复配置问题，优化资源管理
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
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.PreDestroy;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

@Configuration
@Slf4j
public class GrpcServerConfig {
    // 修正端口号，与application.properties保持一致
    @Value("${grpc.server.port:9000}")
    private int grpcServerPort;

    @Value("${grpc.server.maxInboundMessageSize:4194304}")  // 4MB
    private int maxInboundMessageSize;

    @Value("${grpc.server.maxConnectionIdle:300}")  // 5分钟
    private int maxConnectionIdle;

    @Value("${grpc.server.maxConnectionAge:1800}")  // 30分钟
    private int maxConnectionAge;

    @Value("${grpc.server.keepAliveTime:30}")  // 30秒
    private int keepAliveTime;

    @Value("${grpc.server.keepAliveTimeout:5}")  // 5秒
    private int keepAliveTimeout;

    private Server grpcServer;
    private volatile boolean isShuttingDown = false; // 防止重复关闭

    @Bean
    public Server grpcServer(ConfigServiceImpl configService, 
                           PhotoelectricServiceImpl photoelectricService,
                           UavServiceImpl uavService,
                           RadarServiceImpl radarService,
                           CameraServiceImpl cameraService,
                           TalentServiceImpl talentService,
                           @Qualifier("deviceOperationExecutor") ThreadPoolTaskExecutor deviceExecutor) {
        
        log.info("🚀 开始配置gRPC服务器...");
        
        // 使用设备操作线程池作为主要执行器
        Executor mainExecutor = deviceExecutor.getThreadPoolExecutor();
        
        grpcServer = ServerBuilder.forPort(grpcServerPort)
                // 配置执行器
                .executor(mainExecutor)
                
                // 注册服务
                .addService(((BindableService) configService))
                .addService(((BindableService) photoelectricService))
                .addService(((BindableService) uavService))
                .addService(((BindableService) radarService))
                .addService(((BindableService) talentService))
                .addService(((BindableService) cameraService))
                
                // 性能优化配置
                .maxInboundMessageSize(maxInboundMessageSize)
                .maxConnectionIdle(maxConnectionIdle, TimeUnit.SECONDS)
                .maxConnectionAge(maxConnectionAge, TimeUnit.SECONDS)
                .maxConnectionAgeGrace(60, TimeUnit.SECONDS)
                .keepAliveTime(keepAliveTime, TimeUnit.SECONDS)
                .keepAliveTimeout(keepAliveTimeout, TimeUnit.SECONDS)
                .permitKeepAliveWithoutCalls(true)
                .permitKeepAliveTime(10, TimeUnit.SECONDS)
                
                .build();

        try {
            grpcServer.start();
            log.info("🎉 gRPC服务器启动成功！");
            log.info("📡 监听端口: {}", grpcServerPort);
            log.info("💾 最大消息大小: {} MB", maxInboundMessageSize / (1024 * 1024));
            log.info("🔄 最大连接空闲时间: {} 秒", maxConnectionIdle);
            log.info("⏱️ 最大连接存活时间: {} 秒", maxConnectionAge);
            log.info("💓 Keep-Alive时间: {} 秒", keepAliveTime);
            log.info("🧵 使用设备操作线程池作为主执行器");
            log.info("📊 已注册服务: PhotoelectricService, UavService, RadarService, CameraService, TalentService, ConfigService");
            
        } catch (Exception e) {
            log.error("❌ gRPC服务器启动失败", e);
            throw new RuntimeException("gRPC服务器启动失败", e);
        }

        return grpcServer;
    }

    /**
     * 应用关闭时清理资源 - 统一的关闭逻辑
     */
    @PreDestroy
    public void cleanup() {
        if (isShuttingDown) {
            log.debug("gRPC服务器已在关闭过程中，跳过重复关闭");
            return;
        }
        
        isShuttingDown = true;
        log.info("🧹 开始清理gRPC服务器资源...");
        
        if (grpcServer != null && !grpcServer.isShutdown()) {
            log.info("⏳ 正在优雅关闭gRPC服务器...");
            grpcServer.shutdown();
            
            try {
                // 等待30秒让正在处理的请求完成
                if (!grpcServer.awaitTermination(30, TimeUnit.SECONDS)) {
                    log.warn("⚠️ gRPC服务器30秒内未完全关闭，强制关闭");
                    grpcServer.shutdownNow();
                    
                    // 再等待5秒
                    if (!grpcServer.awaitTermination(5, TimeUnit.SECONDS)) {
                        log.error("❌ gRPC服务器强制关闭失败");
                    } else {
                        log.info("✅ gRPC服务器强制关闭成功");
                    }
                } else {
                    log.info("✅ gRPC服务器优雅关闭成功");
                }
            } catch (InterruptedException e) {
                log.error("❌ 清理gRPC服务器时被中断", e);
                grpcServer.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        
        log.info("🎉 gRPC服务器资源清理完成");
    }

    /**
     * 获取gRPC服务器状态信息
     */
    public void logGrpcServerStatus() {
        log.info("=== 📊 gRPC服务器状态 ===");
        if (grpcServer != null) {
            String status = grpcServer.isShutdown() ? "已关闭" : "运行中";
            if (!grpcServer.isShutdown() && grpcServer.isTerminated()) {
                status = "已终止";
            }
            
            log.info("  ├─ 服务器状态: {}", status);
            log.info("  ├─ 监听端口: {}", grpcServerPort);
            log.info("  ├─ 已注册服务数: 6");
            log.info("  ├─ 最大消息大小: {} MB", maxInboundMessageSize / (1024 * 1024));
            log.info("  ├─ 连接空闲时间: {} 秒", maxConnectionIdle);
            log.info("  └─ Keep-Alive时间: {} 秒", keepAliveTime);
        } else {
            log.info("  └─ 服务器状态: 未初始化");
        }
    }

    /**
     * 检查gRPC服务器健康状态
     */
    public boolean isServerHealthy() {
        if (grpcServer == null) {
            return false;
        }
        
        // 服务器应该是启动状态且未关闭
        boolean isHealthy = !grpcServer.isShutdown() && !grpcServer.isTerminated();
        
        if (!isHealthy) {
            log.debug("gRPC服务器健康检查失败 - isShutdown: {}, isTerminated: {}", 
                grpcServer.isShutdown(), grpcServer.isTerminated());
        }
        
        return isHealthy;
    }

    /**
     * 获取服务器配置信息
     */
    public String getServerConfigInfo() {
        return String.format(
            "gRPC配置 - 端口:%d, 最大消息:%dMB, 连接空闲:%ds, 连接存活:%ds, Keep-Alive:%ds",
            grpcServerPort,
            maxInboundMessageSize / (1024 * 1024),
            maxConnectionIdle,
            maxConnectionAge,
            keepAliveTime
        );
    }

    /**
     * 获取服务器运行时统计信息
     */
    public void logServerRuntimeStats() {
        if (isServerHealthy()) {
            log.info("=== 📈 gRPC服务器运行时统计 ===");
            log.info("  ├─ 运行状态: 正常");
            log.info("  ├─ 配置信息: {}", getServerConfigInfo());
            log.info("  └─ 服务列表: PhotoelectricService, UavService, RadarService, CameraService, TalentService, ConfigService");
        } else {
            log.warn("⚠️ gRPC服务器当前不健康，无法获取运行时统计");
        }
    }

    /**
     * 强制关闭服务器（紧急情况使用）
     */
    public void forceShutdown() {
        log.warn("⚠️ 强制关闭gRPC服务器");
        if (grpcServer != null) {
            grpcServer.shutdownNow();
            isShuttingDown = true;
        }
    }
} 