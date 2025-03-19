package org.datacenter.parsedata.simulator;

import lombok.extern.slf4j.Slf4j;
import java.net.DatagramSocket;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

@Slf4j
public class PhotoelectricSimulator implements DeviceSimulator {
    private final String deviceId;
    private final String ipAddress;
    private final int port;
    private int frameCount = 0;
    private volatile boolean running = true;  // 添加运行状态标志

    private static final short FRAME_HEADER = (short) 0x0520;
    private static final int PACKET_LENGTH = 66;  // 固定长度66字节

    public PhotoelectricSimulator(String deviceId, String ipAddress, int port) {
        this.deviceId = deviceId;
        this.ipAddress = ipAddress;
        this.port = port;
    }

    @Override
    public void startSending() {
        running = true;
        new Thread(() -> {
            try (DatagramSocket socket = new DatagramSocket()) {
                while (running) {
                    byte[] data = generateResponseData();
                    InetAddress address = InetAddress.getByName(ipAddress);
                    DatagramPacket packet = new DatagramPacket(data, data.length, address, port);
                    socket.send(packet);

                    log.info("Sent photoelectric data to {}:{}, frame: {}", ipAddress, port, frameCount);
                    frameCount++;
                    Thread.sleep(5000); // 25fps
                }
            } catch (InterruptedException e) {
                log.info("Photoelectric simulator for device {} stopped", deviceId);
            } catch (Exception e) {
                log.error("Error in photoelectric simulator: {}", e.getMessage(), e);
            }
        }).start();
    }

    @Override
    public void stopSending() {
        running = false;
        log.info("Stopping photoelectric simulator for device: {}", deviceId);
    }

    private byte[] generateResponseData() {
        ByteBuffer buffer = ByteBuffer.allocate(PACKET_LENGTH);
        buffer.order(ByteOrder.LITTLE_ENDIAN);

        // 帧头和基本信息
        buffer.putShort(FRAME_HEADER);        // 报文标识
        buffer.putShort((short) PACKET_LENGTH); // 报文长度
        buffer.putShort((short) frameCount);    // 报文编号

        // 状态字1-6
        generateStatusWords(buffer);

        // 效能字1-4
        generateEffectWords(buffer);

        // 编号
        buffer.putShort((short) frameCount);

        // 测量数据
        generateMeasurementData(buffer);

        // 校验和
        byte checksum = calculateChecksum(buffer.array());
        buffer.put(PACKET_LENGTH - 1, checksum);

        return buffer.array();
    }

    private void generateStatusWords(ByteBuffer buffer) {
        // 状态字1：正常工作、自动模式、开机好
        buffer.putShort((short) 0x0000);  // 正常工作状态

        // 状态字2：跟踪状态、电视通道、质心算法
        buffer.putShort((short) 0x0001);  // 捕获好状态

        // 状态字3-4：预留
        buffer.putShort((short) 0x0000);
        buffer.putShort((short) 0x0000);

        // 状态字5：所有设备电源开启且就绪
        buffer.putShort((short) 0x00FF);  // 全部位置1

        // 状态字6：预留
        buffer.putShort((short) 0x0000);
    }

    private void generateEffectWords(ByteBuffer buffer) {
        // 效能字1-4：模拟数据
        for (int i = 0; i < 4; i++) {
            buffer.putShort((short) (Math.random() * 0xFFFF));
        }
    }

    private void generateMeasurementData(ByteBuffer buffer) {
        // 激光距离 (0-1000米)
        buffer.putShort((short) (Math.random() * 1000));

        // GD方位角 (0-360度)
        buffer.putShort((short) (Math.random() * 360 * (32768.0 / 180.0)));

        // GD俯仰角 (-90到90度)
        buffer.putShort((short) (Math.random() * 180 * (32768.0 / 180.0) - 90 * (32768.0 / 180.0)));

        // 舵塔方位角速度
        buffer.putShort((short) (Math.random() * 100 * (32768.0 / 180.0)));

        // 舵塔俯仰角速度
        buffer.putShort((short) (Math.random() * 100 * (32768.0 / 180.0)));

        // 方位跟踪误差量
        buffer.putShort((short) (Math.random() * 100));

        // 俯仰跟踪误差量
        buffer.putShort((short) (Math.random() * 100));

        // 视场方位角
        buffer.putShort((short) (Math.random() * 360 * (32768.0 / 180.0)));

        // 视场俯仰角
        buffer.putShort((short) (Math.random() * 180 * (32768.0 / 180.0) - 90 * (32768.0 / 180.0)));

        // 其他测量数据
        for (int i = 0; i < 8; i++) {
            buffer.putShort((short) (Math.random() * 1000));
        }
    }

    private byte calculateChecksum(byte[] data) {
        byte sum = 0;
        for (int i = 0; i < data.length - 1; i++) {
            sum ^= data[i];
        }
        return sum;
    }
} 