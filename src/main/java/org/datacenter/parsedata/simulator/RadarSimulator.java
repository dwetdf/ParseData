package org.datacenter.parsedata.simulator;

import lombok.extern.slf4j.Slf4j;
import java.net.DatagramSocket;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.time.LocalDateTime;
import java.util.Arrays;

@Slf4j
public class RadarSimulator implements DeviceSimulator {
    private final String deviceId;
    private final String ipAddress;
    private final int port;
    private final String protocolType;
    private int frameCount = 0;
    private volatile boolean running = true;  // 添加运行状态标志

    private static final short FRAME_HEADER = (short) 0x55AA;
    private static final short TARGET_INFO = (short) 0xFF02;

    public RadarSimulator(String deviceId, String ipAddress, int port, String protocolType) {
        this.deviceId = deviceId;
        this.ipAddress = ipAddress;
        this.port = port;
        this.protocolType = protocolType;
    }

    @Override
    public void startSending() {
        running = true;
        new Thread(() -> {
            try (DatagramSocket socket = new DatagramSocket()) {
                while (running) {  // 使用running标志控制循环
                    byte[] data;
                    if ("Protocol1".equals(protocolType)) {
                        data = generateProtocol1Data();
                        log.info("Generated Protocol1 data, first 16 bytes: {}", 
                            bytesToHex(Arrays.copyOfRange(data, 0, Math.min(16, data.length))));
                    } else if ("Protocol2".equals(protocolType)) {
                        data = generateProtocol2Data();
                        log.info("Generated Protocol2 data, first 16 bytes: {}",
                            bytesToHex(Arrays.copyOfRange(data, 0, Math.min(16, data.length))));
                    } else {
                        log.error("Unsupported protocol type: {}", protocolType);
                        return;
                    }

                    InetAddress address = InetAddress.getByName(ipAddress);
                    DatagramPacket packet = new DatagramPacket(data, data.length, address, port);
                    socket.send(packet);
                    
                    // 修改日志输出，两种协议都使用binary格式
                    log.info("Sent {} data to {}:{}, length: {}, data format: binary", 
                        protocolType,
                        ipAddress,
                        port,
                        data.length
                    );
                    
                    if (log.isDebugEnabled()) {
                        log.debug("Data hex dump: {}", bytesToHex(data));
                    }
                    
                    Thread.sleep(10000);
                }
            } catch (InterruptedException e) {
                log.info("Radar simulator for device {} stopped", deviceId);
            } catch (Exception e) {
                log.error("Error in radar simulator: {}", e.getMessage(), e);
            }
        }).start();
    }

    @Override
    public void stopSending() {
        running = false;
        log.info("Stopping radar simulator for device: {}", deviceId);
    }

    private byte[] generateProtocol1Data() {
        // 创建一个足够大的ByteBuffer来存储所有数据
        // 增加buffer大小到4096以支持多目标
        ByteBuffer buffer = ByteBuffer.allocate(4096);
        buffer.order(ByteOrder.LITTLE_ENDIAN);

        // 帧头部分
        buffer.putShort(FRAME_HEADER);        // 帧头 0x55AA
        buffer.putShort(TARGET_INFO);         // 帧类型
        buffer.putInt(frameCount++);          // 帧计数
        
        // 先跳过内容长度的位置，后面再填充
        int contentLengthPosition = buffer.position();
        buffer.putInt(0);  // 临时占位
        
        // 目标信息内容
        int contentStart = buffer.position();
        
        // 基本信息
        buffer.putFloat((float)(Math.random() * 360));  // 搜索方位角
        buffer.put((byte)0);                            // 备用字节1
        buffer.put((byte)(Math.random() * 5));         // 目标类型
        buffer.putShort((short)0);                      // 备用字节2
        buffer.putInt((int)(Math.random() * 1000));    // 搜索周期
        buffer.putInt((int)(Math.random() * 1000));    // 当前脉冲组号

        // 随机生成1-3个目标
        int targetCount = 1 + (int)(Math.random() * 3);
        buffer.putShort((short)targetCount);           // 目标数量
        buffer.putShort((short)0);                      // 备用

        // 添加调试日志
        log.debug("Generating {} targets for frame {}", targetCount, frameCount);

        // 生成多个目标数据
        for (int i = 0; i < targetCount; i++) {
            // 目标数据
            buffer.putShort((short)0);                      // 航迹删除标志
            buffer.putShort((short)(1000 + i));            // 航迹编号（从1000开始递增）
            buffer.putShort((short)0);                      // 丢失计数
            buffer.putShort((short)0);                      // 丢失原因
            buffer.putInt((int)(System.currentTimeMillis() / 1000)); // 更新时间
            buffer.putFloat(50 + (float)(Math.random() * 50));  // 能量
            buffer.putFloat(15 + (float)(Math.random() * 15));  // 信噪比（确保大于0）
            buffer.putFloat((float)(Math.random() * 1000)); // 速度
            buffer.putFloat(100 + (float)(Math.random() * 50 * i));  // 距离（不同目标距离不同）
            buffer.putFloat((float)(Math.random() * 360));  // 方位角
            buffer.putFloat((float)(Math.random() * 90));   // 俯仰角
            buffer.putFloat(1000 + (float)(Math.random() * 10000));// 高度
            buffer.put((byte)(1 + i % 3));                 // 航迹类型（1-3循环）
            buffer.put((byte)1);                           // 航迹属性
            buffer.put((byte)1);                           // 前端编号
            buffer.put((byte)0);                           // 融合属性
            buffer.put((byte)0);                           // 删除标志
            buffer.put(new byte[3]);                       // 备用1

            // 位置和速度信息（每个目标位置略有不同）
            buffer.putDouble(116.3 + Math.random() * 0.1 + i * 0.01); // 经度
            buffer.putDouble(39.9 + Math.random() * 0.1 + i * 0.01);  // 纬度
            buffer.putDouble(1000 + Math.random() * 500 + i * 100);   // 高度
            buffer.putFloat((float)(Math.random() * 100)); // Vx
            buffer.putFloat((float)(Math.random() * 100)); // Vy
            buffer.putFloat((float)(Math.random() * 100)); // Vz

            // 填充42字节备用数据
            buffer.put(new byte[42]);

            // 时间信息
            LocalDateTime now = LocalDateTime.now();
            buffer.putShort((short)now.getYear());
            buffer.put((byte)now.getMonthValue());
            buffer.put((byte)now.getDayOfMonth());
            buffer.put((byte)now.getHour());
            buffer.put((byte)now.getMinute());
            buffer.put((byte)now.getSecond());
            buffer.put((byte)(now.getNano() / 10_000_000));

            // 填充142字节备用数据
            buffer.put(new byte[142]);

            log.debug("Generated target {}/{}: id={}, snr={}, range={}", 
                i + 1, 
                targetCount,
                1000 + i,
                buffer.getFloat(buffer.position() - 250),  // 近似位置，需要根据实际结构调整
                buffer.getFloat(buffer.position() - 242)   // 近似位置，需要根据实际结构调整
            );
        }

        // 计算内容长度并回填
        int contentLength = buffer.position() - contentStart;
        buffer.putInt(contentLengthPosition, contentLength);

        // 获取最终的字节数组
        byte[] data = new byte[buffer.position()];
        buffer.flip();
        buffer.get(data);

        // 添加调试日志
        log.debug("Generated Protocol1 data: length={}, content_length={}, target_count={}", 
            data.length,
            contentLength,
            targetCount
        );

        return data;
    }

    private byte[] generateProtocol2Data() {
        ByteBuffer buffer = ByteBuffer.allocate(256);
        buffer.order(ByteOrder.LITTLE_ENDIAN);

        // 写入帧头信息
        buffer.putShort((short)0xAA55);  // Protocol2的帧头标识
        buffer.putShort((short)0x01FF);  // 修改数据类型标识
        buffer.putInt(frameCount++);      // 帧计数

        // 写入设备基本信息
        byte[] deviceIdBytes = deviceId.getBytes();
        buffer.putShort((short)deviceIdBytes.length);
        buffer.put(deviceIdBytes);

        // 写入基本数据
        buffer.putFloat((float)(100 + Math.random() * 50));   // 距离
        buffer.putFloat((float)(Math.random() * 360));        // 方位角
        buffer.putFloat((float)(Math.random() * 90));         // 俯仰角
        buffer.putFloat((float)(50 + Math.random() * 30));    // 速度
        buffer.putInt((int)(Math.random() * 100));           // 信号强度

        // 写入校验和（简单的累加和）
        int currentPosition = buffer.position();
        buffer.position(0);
        int checksum = 0;
        for (int i = 0; i < currentPosition; i++) {
            checksum += buffer.get(i) & 0xFF;
        }
        buffer.position(currentPosition);
        buffer.putInt(checksum);

        // 获取最终的字节数组
        byte[] data = new byte[buffer.position()];
        buffer.flip();
        buffer.get(data);

        if (log.isDebugEnabled()) {
            log.debug("Generated Protocol2 data: length={}, first 16 bytes: {}", 
                data.length,
                bytesToHex(Arrays.copyOfRange(data, 0, Math.min(16, data.length)))
            );
        }

        return data;
    }

    // 辅助方法：将字节数组转换为十六进制字符串
    private String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            hexString.append(String.format("%02X ", b));
        }
        return hexString.toString().trim();
    }
} 