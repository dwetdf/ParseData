package org.datacenter.parsedata.device.photoelectric.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * WebRTC 视频流服务
 * 负责启动和管理 webrtc-streamer 进程
 */
@Service
public class VideoStreamService {
    
    private static final Logger logger = LoggerFactory.getLogger(VideoStreamService.class);
    
    @Value("${webrtc.streamer.executable.path}")
    private String webrtcExecutablePath;
    
    @Value("${webrtc.streamer.auto.start:true}")
    private boolean autoStart;
    
    private Process webrtcProcess;
    private boolean isRunning = false;
    
    /**
     * 服务初始化后自动启动 webrtc-streamer
     */
    @PostConstruct
    public void init() {
        if (autoStart) {
            startWebRTCStreamer();
        }
    }
    
    /**
     * 服务销毁前停止 webrtc-streamer
     */
    @PreDestroy
    public void destroy() {
        stopWebRTCStreamer();
    }
    
    /**
     * 启动 webrtc-streamer 进程
     */
    public synchronized void startWebRTCStreamer() {
        if (isRunning) {
            logger.info("webrtc-streamer 已经在运行中");
            return;
        }
        
        try {
            // 验证可执行文件是否存在（保持相对路径）
            Path executablePath = Paths.get(webrtcExecutablePath);
            Path absoluteExecutablePath = executablePath.toAbsolutePath().normalize();
            if (!Files.exists(absoluteExecutablePath)) {
                logger.error("webrtc-streamer 可执行文件不存在: {}", absoluteExecutablePath);
                return;
            }
            
            // 检查同级目录下的 config.json 文件
            Path configPath = absoluteExecutablePath.getParent().resolve("config.json");
            if (!Files.exists(configPath)) {
                logger.warn("config.json 文件不存在: {}", configPath);
            } else {
                logger.info("找到配置文件: {}", configPath);
            }
            
            // 构建启动命令（保持使用相对路径）
            ProcessBuilder processBuilder = new ProcessBuilder();
            
            if (Files.exists(configPath)) {
                // 如果配置文件存在，使用配置文件启动
                // 配置文件路径也使用相对路径
                String relativeConfigPath = Paths.get(webrtcExecutablePath).getParent().resolve("config.json").toString();
                processBuilder.command(webrtcExecutablePath, "-C", relativeConfigPath, "-v");
                logger.info("使用配置文件启动 webrtc-streamer: {} -C {} -v", webrtcExecutablePath, relativeConfigPath);
            } else {
                // 如果配置文件不存在，直接启动
                processBuilder.command(webrtcExecutablePath, "-v");
                logger.info("启动 webrtc-streamer: {} -v", webrtcExecutablePath);
            }
            
            // 设置工作目录为当前应用程序的工作目录
            // 这样所有相对路径都基于应用程序的工作目录解析
            processBuilder.directory(new File(System.getProperty("user.dir")));
            
            // 重定向错误输出到标准输出
            processBuilder.redirectErrorStream(true);
            
            // 启动进程
            webrtcProcess = processBuilder.start();
            isRunning = true;
            
            logger.info("webrtc-streamer 启动成功，PID: {}", webrtcProcess.pid());
            
            // 启动一个线程来读取进程输出
            startOutputReader();
            
        } catch (IOException e) {
            logger.error("启动 webrtc-streamer 失败", e);
            isRunning = false;
        }
    }
    
    /**
     * 停止 webrtc-streamer 进程
     */
    public synchronized void stopWebRTCStreamer() {
        if (!isRunning || webrtcProcess == null) {
            logger.info("webrtc-streamer 未运行");
            return;
        }
        
        try {
            logger.info("正在停止 webrtc-streamer...");
            
            // 优雅关闭进程
            webrtcProcess.destroy();
            
            // 等待进程结束，最多等待10秒
            boolean terminated = webrtcProcess.waitFor(10, java.util.concurrent.TimeUnit.SECONDS);
            
            if (!terminated) {
                logger.warn("webrtc-streamer 未能在10秒内正常关闭，强制终止");
                webrtcProcess.destroyForcibly();
            }
            
            logger.info("webrtc-streamer 已停止");
            
        } catch (InterruptedException e) {
            logger.error("停止 webrtc-streamer 时被中断", e);
            Thread.currentThread().interrupt();
        } finally {
            isRunning = false;
            webrtcProcess = null;
        }
    }
    
    /**
     * 重启 webrtc-streamer 进程
     */
    public void restartWebRTCStreamer() {
        logger.info("重启 webrtc-streamer...");
        stopWebRTCStreamer();
        try {
            Thread.sleep(2000); // 等待2秒确保进程完全关闭
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        startWebRTCStreamer();
    }
    
    /**
     * 检查 webrtc-streamer 是否正在运行
     */
    public boolean isRunning() {
        if (!isRunning || webrtcProcess == null) {
            return false;
        }
        
        // 检查进程是否还活着
        boolean alive = webrtcProcess.isAlive();
        if (!alive) {
            isRunning = false;
            webrtcProcess = null;
        }
        
        return alive;
    }
    
    /**
     * 启动输出读取线程
     */
    private void startOutputReader() {
        Thread outputThread = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(webrtcProcess.getInputStream()))) {
                
                String line;
                while ((line = reader.readLine()) != null && isRunning) {
                    logger.info("webrtc-streamer: {}", line);
                }
                
            } catch (IOException e) {
                if (isRunning) {
                    logger.error("读取 webrtc-streamer 输出时发生错误", e);
                }
            }
        });
        
        outputThread.setName("webrtc-streamer-output-reader");
        outputThread.setDaemon(true);
        outputThread.start();
    }
    
    /**
     * 获取 webrtc-streamer 可执行文件路径
     */
    public String getExecutablePath() {
        return webrtcExecutablePath;
    }
    
    /**
     * 获取进程状态信息
     */
    public String getProcessInfo() {
        if (!isRunning()) {
            return "webrtc-streamer 未运行";
        }
        
        return String.format("webrtc-streamer 正在运行 (PID: %d)", webrtcProcess.pid());
    }
    
    /**
     * 强制重新加载配置文件
     */
    public void reloadConfig() {
        logger.info("重新加载 webrtc-streamer 配置...");
        restartWebRTCStreamer();
    }
}
