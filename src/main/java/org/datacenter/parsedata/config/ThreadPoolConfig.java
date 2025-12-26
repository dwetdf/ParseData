package org.datacenter.parsedata.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.PreDestroy;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 线程池配置类
 * 专门用于优化光电设备控制服务的线程池配置
 * 
 * @author dou427
 * @version 2.0 - 增加优雅关闭和监控功能
 */
@Slf4j
@Configuration
public class ThreadPoolConfig {

    private ScheduledExecutorService deviceScheduler;

    /**
     * 设备控制专用定时任务线程池
     * 增加线程数量，避免线程池饱和，并支持优雅关闭
     */
    @Bean(name = "deviceControlScheduler")
    public ScheduledExecutorService deviceControlScheduler() {
        int corePoolSize = Math.max(4, Runtime.getRuntime().availableProcessors());
        log.info("Creating device control scheduler with {} threads", corePoolSize);
        
        // 创建自定义线程工厂
        ThreadFactory threadFactory = new ThreadFactory() {
            private final AtomicInteger threadNumber = new AtomicInteger(1);
            
            @Override
            public Thread newThread(Runnable r) {
                Thread thread = new Thread(r);
                thread.setName("DeviceControl-Scheduler-" + threadNumber.getAndIncrement());
                thread.setDaemon(true);
                
                // 设置未捕获异常处理器
                thread.setUncaughtExceptionHandler((t, e) -> {
                    log.error("线程 {} 发生未捕获异常", t.getName(), e);
                });
                
                return thread;
            }
        };
        
        deviceScheduler = Executors.newScheduledThreadPool(corePoolSize, threadFactory);
        
        log.info("✅ 设备控制定时任务线程池创建完成 - 线程数: {}", corePoolSize);
        return deviceScheduler;
    }

    /**
     * 设备操作专用线程池
     * 用于处理设备控制操作，避免阻塞主线程
     */
    @Bean(name = "deviceOperationExecutor")
    public ThreadPoolTaskExecutor deviceOperationExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        // 根据系统CPU核心数动态配置
        int corePoolSize = Runtime.getRuntime().availableProcessors() * 2;
        int maxPoolSize = corePoolSize * 2;
        
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(200);
        executor.setKeepAliveSeconds(300);
        executor.setThreadNamePrefix("DeviceOperation-");
        executor.setAllowCoreThreadTimeOut(true);  // 允许核心线程超时
        
        // 设置拒绝策略：记录日志并由调用者执行
        executor.setRejectedExecutionHandler(new RejectedExecutionHandler() {
            @Override
            public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
                log.warn("🚨 设备操作任务被拒绝 - 队列大小: {}, 活跃线程: {}, 最大线程: {}", 
                    executor.getQueue().size(), 
                    executor.getActiveCount(),
                    executor.getMaximumPoolSize());
                    
                // 在调用者线程中执行（如果线程池未关闭）
                if (!executor.isShutdown()) {
                    log.info("📍 任务将在调用者线程中执行");
                    r.run();
                }
            }
        });
        
        // 设置任务装饰器，添加异常处理
        executor.setTaskDecorator(runnable -> () -> {
            try {
                runnable.run();
            } catch (Exception e) {
                log.error("❌ 设备操作任务执行异常", e);
                throw e;
            }
        });
        
        executor.initialize();
        log.info("✅ 设备操作线程池创建完成 - 核心: {}, 最大: {}, 队列: {}", 
            corePoolSize, maxPoolSize, 200);
        
        return executor;
    }

    /**
     * 应用关闭时优雅关闭所有线程池
     */
    @PreDestroy
    public void shutdown() {
        log.info("🔄 开始优雅关闭线程池...");
        
        if (deviceScheduler != null && !deviceScheduler.isShutdown()) {
            log.info("⏳ 关闭设备控制定时任务线程池...");
            deviceScheduler.shutdown();
            
            try {
                if (!deviceScheduler.awaitTermination(10, java.util.concurrent.TimeUnit.SECONDS)) {
                    log.warn("⚠️ 定时任务线程池10秒内未关闭，强制关闭");
                    deviceScheduler.shutdownNow();
                    
                    if (!deviceScheduler.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS)) {
                        log.error("❌ 定时任务线程池强制关闭失败");
                    }
                }
                log.info("✅ 设备控制定时任务线程池已关闭");
            } catch (InterruptedException e) {
                log.error("❌ 等待定时任务线程池关闭时被中断", e);
                deviceScheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        
        log.info("🎉 线程池优雅关闭完成");
    }

    /**
     * 监控ThreadPoolTaskExecutor线程池状态
     */
    public void logThreadPoolStatus(ThreadPoolTaskExecutor executor, String poolName) {
        if (executor != null && executor.getThreadPoolExecutor() != null) {
            ThreadPoolExecutor threadPool = executor.getThreadPoolExecutor();
            log.info("📊 线程池 [{}] 状态:", poolName);
            log.info("  ├─ 核心线程数: {}", threadPool.getCorePoolSize());
            log.info("  ├─ 最大线程数: {}", threadPool.getMaximumPoolSize());
            log.info("  ├─ 当前线程数: {}", threadPool.getPoolSize());
            log.info("  ├─ 活跃线程数: {}", threadPool.getActiveCount());
            log.info("  ├─ 等待队列大小: {}", threadPool.getQueue().size());
            log.info("  ├─ 已完成任务数: {}", threadPool.getCompletedTaskCount());
            log.info("  ├─ 总任务数: {}", threadPool.getTaskCount());
            log.info("  └─ 线程池状态: {}", threadPool.isShutdown() ? "已关闭" : "运行中");
        } else {
            log.warn("⚠️ 线程池 [{}] 为空或未初始化", poolName);
        }
    }

    /**
     * 监控ScheduledExecutorService线程池状态
     */
    public void logScheduledThreadPoolStatus(ScheduledExecutorService executor, String poolName) {
        if (executor != null) {
            log.info("📊 定时任务线程池 [{}] 状态:", poolName);
            log.info("  ├─ 线程池状态: {}", executor.isShutdown() ? "已关闭" : "运行中");
            log.info("  └─ 是否已终止: {}", executor.isTerminated() ? "是" : "否");
        } else {
            log.warn("⚠️ 定时任务线程池 [{}] 为空", poolName);
        }
    }

    /**
     * 获取所有线程池的状态报告
     */
    public void logAllThreadPoolStatus() {
        log.info("=== 📊 线程池状态总览 ===");
        logScheduledThreadPoolStatus(deviceScheduler, "DeviceControlScheduler");
        log.info(""); // 空行分隔
    }

    /**
     * 检查线程池健康状态
     */
    public boolean isThreadPoolHealthy(ThreadPoolTaskExecutor executor) {
        if (executor == null || executor.getThreadPoolExecutor() == null) {
            return false;
        }
        
        ThreadPoolExecutor threadPool = executor.getThreadPoolExecutor();
        
        // 检查线程池是否正常运行
        if (threadPool.isShutdown() || threadPool.isTerminated()) {
            return false;
        }
        
        // 检查队列是否过载（超过80%容量）
        int queueSize = threadPool.getQueue().size();
        int queueCapacity = threadPool.getQueue().remainingCapacity() + queueSize;
        double queueUsage = (double) queueSize / queueCapacity;
        
        if (queueUsage > 0.8) {
            log.warn("⚠️ 线程池队列使用率过高: {:.1f}%", queueUsage * 100);
            return false;
        }
        
        return true;
    }

    /**
     * 获取线程池配置信息
     */
    public String getThreadPoolConfigInfo() {
        int cpuCores = Runtime.getRuntime().availableProcessors();
        return String.format(
            "线程池配置 - CPU核心数:%d, 定时任务线程:%d, 设备操作核心线程:%d, 设备操作最大线程:%d",
            cpuCores,
            Math.max(4, cpuCores),
            cpuCores * 2,
            cpuCores * 4
        );
    }
} 