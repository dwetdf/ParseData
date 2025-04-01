# ParseData

## **配置管理grpc测试**

1. 获取配置 (GetConfig):
```json
Method: POST
URL: http://localhost:9090/config/getConfig
Body: {}

{
    "devices": [
        {
            "device_id": "PE01",
            "device_name": "Photo Electric Station 1",
            "device_type": "PHOTOELECTRIC",
            "ip_address": "127.0.0.1",
            "port": 8192,
            "protocol_type": "RTSP",
            "visible_light_url": "rtsp://200.99.99.31:554/cm2_1"
        },
        {
            "device_id": "RADAR01",
            "device_name": "Radar 1",
            "device_type": "RADAR",
            "ip_address": "127.0.0.1",
            "port": 8100,
            "protocol_type": "Protocol1"
        }
    ]
}
```

2. 添加单个设备 (AddDevice):
```json
Method: POST
URL: http://localhost:9090/config/addDevice
Body: {
    "device_id": "PE01",
    "device_name": "光电1号",
    "device_type": "PHOTOELECTRIC",
    "ip_address": "127.0.0.1",
    "port": 8192,
    "protocol_type": "RTSP",
    "main_stream_url": "rtsp://200.99.99.31:554/cm2_1"
}

Configuration changed event received
Initializing new device: PE01
Creating device: 光电1号 of type PHOTOELECTRIC
Added device: 光电1号 with ID: PE01
Successfully initialized device: 光电1号
Configuration changed, updating simulators...
Started simulator for device: PE01
Handling configuration change for UDP receivers...
Sent photoelectric data to 127.0.0.1:8192, frame: 0
Starting new UDP receiver for port: 8192
UDP receiver started on port 8192
Starting UDP receiver on port 8192
UDP receivers updated, active ports: 8192, 8100

```

3. 添加多个设备 (AddDevices):
```json
Method: POST
URL: http://localhost:9090/config/addDevices
Body: {
    "devices": [
        {
            "device_id": "PE02",          
            "device_name": "光电2号",      
            "device_type": "PHOTOELECTRIC",
            "ip_address": "192.168.1.101",
            "port": 8192,                 // 正确
            "protocol_type": "RTSP",      
            "main_stream_url": "rtsp://200.99.99.31:554/cm2_1"
        },
        {
            "device_id": "Radar01",        
            "device_name": "雷达2号",      
            "device_type": "RADAR",        
            "ip_address": "127.0.0.1",    
            "port": 8100                  // 正确
        }
    ]
}



```

5. 删除设备 (RemoveDevice):
```json
Method: POST
URL: http://localhost:9090/config/removeDevice
Body: {
    "device_id": "Radar01"
}

Configuration changed event received
Removing device that is no longer in configuration: Radar01
UDP connection doesn't need explicit disconnection for radar device Radar01
Removed device: 雷达2号
Configuration changed, updating simulators...
Stopping radar simulator for device: Radar01
Stopped simulator for device: Radar01
Handling configuration change for UDP receivers...
UDP receivers updated, active ports: 8192, 8100
Device Radar01 removed successfully
```



## 光电设备grpc测试：**

1. 获取光电设备列表：
```json
Method: POST
URL: /photoelectric/getPhotoelectricDevices
Body: {}
响应：
{
    "devices": [
        {
            "device_id": "PE01",
            "device_name": "Photo Electric Station 1"
        }
    ]
}
```

2. 设置目标参数：
```json
Method: POST
URL: /photoelectric/setTargetParameters
Body: {
    "device_id": "PE01",
    "distance": 1000,    // 目标距离(米)
    "azimuth": 45.0,      // 方位角(-180到180度)
    "pitch": 30.0         // 俯仰角(-180到180度)
}
响应：
Target parameters set: deviceId=PE01, distance=1000, azimuth=45, pitch=30
Method [setTargetParameters] Complete Message:
Message Length: 86 bytes
Raw Hex: 20055600040010083800000000000000000000000000000000000000E80300205515000000000000000000000000000000000000000000000000000000000000000000000000000000000000080000000000000000D4
Control Words Details:
CW1 (控制字1): 1008
CW2 (控制字2): 3800
CW3 (控制字3): 0000
CW4 (控制字4): 0000
CW5 (控制字5): 0000
CW6 (控制字6): 0000
CW7 (控制字7): 0000
Checksum: D4
```

3. 设置修正值：
```json
Method: POST
URL: /photoelectric/setCorrections
Body: {

    "device_id": "PE01",

    "azimuth_correction": 1.5,

    "pitch_correction": -0.5

}
响应：
Corrections set: deviceId=PE01, azimuthCorrection=1.5, pitchCorrection=-0.5
Message Length: 86 bytes
Raw Hex: 20055600050010083800000000000000000000000000000000000000E8030020551500001101A5FF0000000000000000000000000000000000000000000000000000000000000000000000000800000000000000009F
Control Words Details:
CW1 (控制字1): 1008
CW2 (控制字2): 3800
CW3 (控制字3): 0000
CW4 (控制字4): 0000
CW5 (控制字5): 0000
CW6 (控制字6): 0000
CW7 (控制字7): 0000
Checksum: D5
```

4. 设置导航参数：
```json
Method: POST
URL: /photoelectric/setNavigationParameters
Body: {
    "device_id": "PE01",
    "angle": 90.0,    // 角度
    "number": 1       // 编号
}

Navigation parameters set: deviceId=PE01, angle=90.0, number=1
Method [setNavigationParameters] Complete Message:
Message Length: 86 bytes
Raw Hex: 20055600060010083800000000000000000000000000000000000000E8030020551500001101A5FF004000000000000000000000000000000000000000000000000000000000000000000000010000000000000000D5
Control Words Details:
CW1 (控制字1): 1008
CW2 (控制字2): 3800
CW3 (控制字3): 0000
CW4 (控制字4): 0000
CW5 (控制字5): 0000
CW6 (控制字6): 0000
CW7 (控制字7): 0000
Checksum: D5
```
5. 控制伺服：
```json
Method: POST
URL: /photoelectric/controlServo
Body: {
    "device_id": "PE01",
    "is_on": true      // true开启，false关闭
}
Servo control command sent: deviceId=PE01, isOn=true
Method [controlServo] Complete Message:
Message Length: 86 bytes 
Raw Hex: 20055600080010883800000000000000000000000000000000000000E8030020551500001101A5FF0040000000000000000000000000000000000000000000000000000000000000000000000100000000000000005B
Control Words Details:
CW1 (控制字1): 1088
CW2 (控制字2): 3800
CW3 (控制字3): 0000
CW4 (控制字4): 0000
CW5 (控制字5): 0000
CW6 (控制字6): 0000
CW7 (控制字7): 0000
Checksum: 5B
```

6. 设置工作模式：
```json
Method: POST
URL: /photoelectric/setWorkMode
Body: {
    "device_id": "PE01",
    "is_auto": false    // true自动，false手动
}
Work mode set: deviceId=PE01, isAuto=false
Method [setWorkMode] Complete Message:
Message Length: 86 bytes
Raw Hex: 200556000E0010893800000000000000000000000000000000000000E8030020551500001101A5FF0040000000000000000000000000000000000000000000000000000000000000000000000100000000000000005C
Control Words Details:
CW1 (控制字1): 1089
CW2 (控制字2): 3800
CW3 (控制字3): 0000
CW4 (控制字4): 0000
CW5 (控制字5): 0000
CW6 (控制字6): 0000
CW7 (控制字7): 0000
Checksum: 5C

```

7. 设置红外电源：
```json
Method: POST
URL: /photoelectric/setIRPower
Body: {
    "device_id": "PE01",
    "is_on": true      // true开启，false关闭
}
IR power control set: deviceId=PE01, isOn=true
Method [setIRPower] Complete Message:
Message Length: 86 bytes
Raw Hex: 200556001000108838000000FF000100000000000000000000000000E8030020551500001101A5FF004000000000000000000000000000000000000000000000000000000000000000000000010000000000000000BD
Control Words Details:
CW1 (控制字1): 1088
CW2 (控制字2): 3800
CW3 (控制字3): 0000
CW4 (控制字4): FF00
CW5 (控制字5): 0100
CW6 (控制字6): 0000
CW7 (控制字7): 0000
Checksum: BD
```

8. 设置激光电源：
```json
Method: POST
URL: /photoelectric/setLaserPower
Body: {
    "device_id": "PE01",
    "is_on": true      // true开启，false关闭
}

Laser power control set: deviceId=PE01, isOn=true
Method [setLaserPower] Complete Message:
Message Length: 86 bytes
Raw Hex: 200556001300108838000000FF000000000001000000000000000000E8030020551500001101A5FF004000000000000000000000000000000000000000000000000000000000000000000000010000000000000000BE
Control Words Details:
CW1 (控制字1): 1088
CW2 (控制字2): 3800
CW3 (控制字3): 0000
CW4 (控制字4): FF00
CW5 (控制字5): 0000
CW6 (控制字6): 0000
CW7 (控制字7): 0100
Checksum: BE
```

9. 设置激光能量：
```json
Method: POST
URL: /photoelectric/setLaserEnergy
Body: {
    "device_id": "PE01",
    "type": 1         // 激光能量类型
}
Laser energy set: deviceId=PE01, type=3
Method [setLaserEnergy] Complete Message:
Message Length: 86 bytes
Raw Hex: 200556001600108838000000FF000000000009000000000000000000E8030020551500001101A5FF004000000000000000000000000000000000000000000000000000000000000000000000010000000000000000B3
Control Words Details:
CW1 (控制字1): 1088
CW2 (控制字2): 3800
CW3 (控制字3): 0000
CW4 (控制字4): FF00
CW5 (控制字5): 0000
CW6 (控制字6): 0000
CW7 (控制字7): 0900
Checksum: B3
```

10. 激光发射启动或停止：
```json
Method: POST
URL: /photoelectric/launchOrStop
Body: {
    "device_id": "PE01",
    "is_launch": true  // true启动，false停止
}

Laser launch control set: deviceId=PE01, isLaunch=true
Method [launchOrStop] Complete Message:
Message Length: 86 bytes
Raw Hex: 200556001700108838000000FF000000000019000000000000000000E8030020551500001101A5FF004000000000000000000000000000000000000000000000000000000000000000000000010000000000000000A2
Control Words Details:
CW1 (控制字1): 1088
CW2 (控制字2): 3800
CW3 (控制字3): 0000
CW4 (控制字4): FF00
CW5 (控制字5): 0000
CW6 (控制字6): 0000
CW7 (控制字7): 1900
Checksum: A2
```

11. 设置零位：
```json
Method: POST
URL: /photoelectric/setZeroPosition
Body: {
    "device_id": "PE01"
}
Zero position command sent: deviceId=PE01
Method [setZeroPosition] Complete Message:
Message Length: 86 bytes
Raw Hex: 200556001800308838000000FF000000000019000000000000000000E8030020551500001101A5FF0040000000000000000000000000000000000000000000000000000000000000000000000100000000000000008D
Control Words Details:
CW1 (控制字1): 3088
CW2 (控制字2): 3800
CW3 (控制字3): 0000
CW4 (控制字4): FF00
CW5 (控制字5): 0000
CW6 (控制字6): 0000
CW7 (控制字7): 1900
Checksum: 8D
```


12. 设置跟踪模式：
```json
Method: POST
URL: /photoelectric/setTrackingMode
Body: {
    "device_id": "PE01",
    "is_tracking": true  // true跟踪，false不跟踪
}
Tracking mode set: deviceId=PE01, isTracking=true
Method [setTrackingMode] Complete Message:
Message Length: 86 bytes
Raw Hex: 200556001900608838000000FF000000000019000000000000000000E8030020551500001101A5FF004000000000000000000000000000000000000000000000000000000000000000000000010000000000000000DC
Control Words Details:
CW1 (控制字1): 6088
CW2 (控制字2): 3800
CW3 (控制字3): 0000
CW4 (控制字4): FF00
CW5 (控制字5): 0000
CW6 (控制字6): 0000
CW7 (控制字7): 1900
Checksum: DC
```


13. 设置捕获模式：
```json
Method: POST
URL: /photoelectric/setCaptureMode
Body: {
    "device_id": "PE01",
    "is_capture": true   // true捕获，false不捕获
}
Capture mode set: deviceId=PE01, isCapture=true
Method [setCaptureMode] Complete Message:
Message Length: 86 bytes
Raw Hex: 200556001A00608838000200FF000000000019000000000000000000E8030020551500001101A5FF004000000000000000000000000000000000000000000000000000000000000000000000010000000000000000DD
Control Words Details:
CW1 (控制字1): 6088
CW2 (控制字2): 3800
CW3 (控制字3): 0200
CW4 (控制字4): FF00
CW5 (控制字5): 0000
CW6 (控制字6): 0000
CW7 (控制字7): 1900
Checksum: DD

```


14. 设置制导模式：
```json
Method: POST
URL: /photoelectric/setGuidanceMode
Body: {
    "device_id": "PE01",
    "target_distance": 1000,    // 目标距离
    "target_azimuth": 45.0,      // 目标方位角
    "target_elevation": 30.0,    // 目标俯仰角
    "guidance_type": 1           // 制导类型
}

Guidance mode set: deviceId=PE01, distance=1000, azimuth=45.0, elevation=30.0, type=1
Method [setGuidanceMode] Complete Message:
Message Length: 86 bytes
Raw Hex: 200556001E00508838000200320000002C0019000000000000000000E8030020401400001101A5FF0040000000000000000000000000000000000000000000000000000000000000000000000100000000000000001C
Control Words Details:
CW1 (控制字1): 5088
CW2 (控制字2): 3800
CW3 (控制字3): 0200
CW4 (控制字4): 3200
CW5 (控制字5): 0000
CW6 (控制字6): 2C00
CW7 (控制字7): 1900
Checksum: 1C
```

15. 取消制导模式：
```json
Method: POST
URL: /photoelectric/cancelGuidanceMode
Body: {
    "device_id": "PE01"
}
Guidance mode cancelled: deviceId=PE01
Method [cancelGuidanceMode] Complete Message:
Message Length: 86 bytes
Raw Hex: 200556001F001088380002000000000000001900000000000000000000000000000000001101A5FF004000000000000000000000000000000000000000000000000000000000000000000000010000000000000000DC
Control Words Details:
CW1 (控制字1): 1088
CW2 (控制字2): 3800
CW3 (控制字3): 0200
CW4 (控制字4): 0000
CW5 (控制字5): 0000
CW6 (控制字6): 0000
CW7 (控制字7): 1900
Checksum: DC
```

16. 操纵命令：
```json
Method: POST
URL: /photoelectric/manipulate
Body: {
    "device_id": "PE01",
    "type": 1,           // 操作类型
    "is_long_press": true // 是否长按
}

 Manipulation set: deviceId=PE01, type=1, isLongPress=true
Method [manipulate] Complete Message:
Message Length: 86 bytes
Raw Hex: 2005560020001088380002000000000000001900000000000000000000000000000000001101A5FF00400000000000000000000000000000ECFF000000000000000000000000000000000000010000000000000000F0
Control Words Details:
CW1 (控制字1): 1088
CW2 (控制字2): 3800
CW3 (控制字3): 0200
CW4 (控制字4): 0000
CW5 (控制字5): 0000
CW6 (控制字6): 0000
CW7 (控制字7): 1900
Checksum: F0
```

17. 设置通道：
```json
Method: POST
URL: /photoelectric/setChannel
Body: {
    "device_id": "PE01",
    "is_tv": true     // true为TV通道，false为红外通道
}
Channel set: deviceId=PE01, isTV=true
Method [setChannel] Complete Message:
Message Length: 86 bytes
Raw Hex: 2005560021001088380002000000000000001900000000000000000000000000000000001101A5FF00400000000000000000000000000000ECFF000000000000000000000000000000000000010000000000000000F0
Control Words Details:
CW1 (控制字1): 1088
CW2 (控制字2): 3800
CW3 (控制字3): 0200
CW4 (控制字4): 0000
CW5 (控制字5): 0000
CW6 (控制字6): 0000
CW7 (控制字7): 1900
Checksum: F0
```

18. 设置目标极性：
```json
Method: POST
URL: /photoelectric/setTargetPolarity
Body: {
    "device_id": "PE01",
    "is_white": true  // true为白热，false为黑热
}

Target polarity set: deviceId=PE01, isBlack=true
Method [setTargetPolarity] Complete Message:
Message Length: 86 bytes
Raw Hex: 2005560022001088380006000000000000001900000000000000000000000000000000001101A5FF00400000000000000000000000000000ECFF000000000000000000000000000000000000010000000000000000F7
Control Words Details:
CW1 (控制字1): 1088
CW2 (控制字2): 3800
CW3 (控制字3): 0600
CW4 (控制字4): 0000
CW5 (控制字5): 0000
CW6 (控制字6): 0000
CW7 (控制字7): 1900
Checksum: F7
```

19. 设置红外极性：
```json
Method: POST
URL: /photoelectric/setIRPolarity
Body: {
    "device_id": "PE01",
    "is_white": true  // true为白热，false为黑热
}
IR polarity set: deviceId=PE01, isWhite=true
Method [setIRPolarity] Complete Message:
Message Length: 86 bytes
Raw Hex: 2005560026001088380006000200000000001900000000000000000000000000000000001101A5FF00400000000000000000000000000000ECFF000000000000000000000000000000000000010000000000000000F1
Control Words Details:
CW1 (控制字1): 1088
CW2 (控制字2): 3800
CW3 (控制字3): 0600
CW4 (控制字4): 0200
CW5 (控制字5): 0000
CW6 (控制字6): 0000
CW7 (控制字7): 1900
Checksum: F1

```

## **雷达设备grpc测试**

1. 获取雷达设备列表 (GetRadarDevices):
```json
Method: POST
URL: http://localhost:9090/radar/getRadarDevices
Body: {}
响应:
{
    "devices": [
        {
            "device_id": "RADAR01",
            "device_name": "Radar 1"
        }
    ]
}
```

2. 设置待机模式 (SetStandbyMode):
```json
Method: POST
URL: http://localhost:9090/radar/setStandbyMode
Body: {
    "device_id": "Radar01"
}
Sending UDP command to radar device RADAR01:
AA 55 00 FF 00 00 00 00 97 01 00 00 06 15 00 01 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 B2 00 
```

3. 设置搜索模式 (SetSearchMode):
```json
Method: POST
URL: http://localhost:9090/radar/setSearchMode
Body: {
    "device_id": "RADAR01",
    "radar_count": 2,
    "radar_ids": [1, 2],
    "frequencies": [1000, 2000],
    "controls": [1, 1],
    "longitudes": [116.123456, 116.234567],
    "latitudes": [39.123456, 39.234567],
    "altitudes": [100.0, 200.0],
    "modes": [1, 2]
}
Sending UDP command to radar device RADAR01:
AA 55 00 FF 00 00 00 00 97 01 00 00 06 15 11 02 
01 E8 01 00 FF 7F FF 7F FF 7F FF 7F 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 AE 9F FE B3 E6 07 5D 40 5B 3F FD 67 CD 8F 
43 40 00 00 00 00 00 00 59 40 01 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 02 D0 01 00 FF 
7F FF 7F FF 7F FF 7F 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 22 6E 4E 
25 03 0F 5D 40 44 DC 9C 4A 06 9E 43 40 00 00 00 
00 00 00 69 40 02 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 FA 00  

```

4. 进入跟踪模式 (EnterTrackMode):
```json
Method: POST
URL: http://localhost:9090/radar/enterTrackMode
Body: {
    "device_id": "RADAR01",
    "radar_id": 1,
    "target_id": 1001,
    "distance": 1000.5,
    "azimuth": 45.5,
    "pitch": 30.0,
    "height": 500.0,
    "velocity": 200.5
}
Sending UDP command to radar device RADAR01:
AA 55 02 FF 00 00 00 00 AA 00 00 00 06 15 22 11 
01 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 01 E9 03 00 20 7A 44 00 00 36 42 00 00 F0 41 
00 00 FA 43 00 80 48 43 B5 00 
```


5. 退出跟踪模式 (ExitTrackMode):
```json
Method: POST
URL: http://localhost:9090/radar/exitTrackMode
Body: {
    "device_id": "RADAR01",
    "radar_id": 1,
    "target_id": 1001
}
Sending UDP command to radar device RADAR01:
AA 55 02 FF 00 00 00 00 AA 00 00 00 06 15 22 22 
01 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 
00 01 E9 03 00 00 00 00 00 00 00 00 00 00 00 00 
00 00 00 00 00 00 00 00 F7 00 
```

   6.获取雷达无人机数据(GetTargets):

```json
Method: POST
URL: http://localhost:9090/radar/getTargets
Body: {
    "device_id": "RADAR01"
}
{
    "success": true,
    "message": "[{\"targetId\":1000,\"snr\":16.107412338256836,\"range\":100.0,\"speed\":662.9223022460938,\"altitude\":2846.87060546875,\"targetLat\":39.97253375170594,\"targetLon\":116.35492779366328,\"createTime\":\"2025-03-29T17:21:30.010\"},{\"targetId\":1001,\"snr\":23.602222442626953,\"range\":127.42228698730469,\"speed\":261.7322082519531,\"altitude\":3073.70703125,\"targetLat\":39.93183135771095,\"targetLon\":116.37691655706487,\"createTime\":\"2025-03-29T17:21:30.010\"},{\"targetId\":1002,\"snr\":21.336238861083984,\"range\":138.69219970703125,\"speed\":508.6220397949219,\"altitude\":9906.578125,\"targetLat\":39.94087502984684,\"targetLon\":116.33012649377221,\"createTime\":\"2025-03-29T17:21:30.010\"}]"
}
```



## 电侦设备grpc测试**

1. 获取设备列表 (GetDeviceList):
```json
Method: POST
URL: http://localhost:9090/uav/getDeviceList
Body: {}

{
    "devices": [
        {
            "device_id": "SF7000013043",
            "device_name": ""
        }
    ],
    "success": true,
    "message": "操作成功"
}
Received device query request
```

2. 获取系统配置 (GetSystemConfig):
```json
Method: POST
URL: http://localhost:9090/uav/getSystemConfig
Body: {
    "device_id": "electric001"
}

{
    "config": {
        "defenseDuration": "30",
        "defenseDelay": "5",
        "systemStatus": "normal"
    },
    "success": true,
    "message": "操作成功"
}
Received query system config request
```

3. 设置防御配置 (SetDefenseConfig):
```json
Method: POST
URL: http://localhost:9090/uav/setDefenseConfig
Body: {
    "device_id": "electric001",
    "defense_duration": 300,  // 防御持续时间（秒）
    "defense_delay": 5        // 防御延迟（秒）
}
Received set defense config request
```

4. 设置自动攻击 (SetAttackAuto):
```json
Method: POST
URL: http://localhost:9090/uav/setAttackAuto
Body: {
    "device_id": "electric001",
    "is_cancel": false       // true表示取消自动攻击，false表示开启自动攻击
}
Received stop attack request
Received start attack request
```

  5.获取无人机数据 (getUav):

```json
Method: POST
URL: http://localhost:9090/uav/getUAV
Body: {
    "device_id": "electric001"
}

{
    "success": true,
    "message": "[{\"id\":\"4f880a7a-1941-4863-b349-4815773da322\",\"rawID\":\"000194\",\"realID\":\"000194\",\"type\":\"drone\",\"finder\":\"\",\"isRemoteID\":false,\"detectCounter\":66,\"model\":\"Mavic 3 / DJI FPV (Wideband)\",\"freq\":\"5.8GHz\",\"threat\":100,\"iconUrl\":\"zk/mavic3_djifpv.png\",\"seenTimes\":13,\"lon\":116.40145508788993,\"lat\":39.89020053620603,\"alt\":128.15236595172698,\"rcLon\":116.39662250371389,\"rcLat\":39.883145910968686,\"canSmartAttack\":false,\"isSmartAttack\":false,\"whiteListable\":true,\"whiteListName\":\"\",\"detectTime\":\"1970-05-03T10:52:48.6978134+08:00\",\"updateTime\":\"1970-05-03T10:52:52.7086498+08:00\",\"protocol\":\"DJI Ocusync 3.0 FPV\",\"sharedNames\":[{\"iconUrl\":\"zk/dji_fpv.png\",\"name\":\"DJI FPV\"},{\"iconUrl\":\"zk/mavic_air_2s.png\",\"name\":\"Mavic Air 2s\"},{\"iconUrl\":\"zk/mavic3.png\",\"name\":\"Mavic 3\"},{\"iconUrl\":\"zk/avata.png\",\"name\":\"AVATA\"},{\"iconUrl\":\"zk/mini3pro.png\",\"name\":\"Mini 3 Pro\"},{\"iconUrl\":\"zk/m30T.png\",\"name\":\"M30T-Drone\"},{\"iconUrl\":\"zk/mavic_3_pro.png\",\"name\":\"Mavic 3 Pro\"}],\"details\":[{\"targetID\":\"4f880a7a-1941-4863-b349-4815773da322\",\"deviceID\":\"SF7000013043\",\"deviceName\":\"\",\"deviceLon\":98.48536,\"deviceLat\":25.022904,\"finder\":\"\",\"detectCounter\":66,\"azimuth\":273,\"distance\":10874116,\"updateTime\":\"1970-05-03T10:52:52.7088838+08:00\"}],\"canIgnore\":false,\"isIgnored\":false,\"canPTZTo\":false},{\"id\":\"d9d93f8a-275c-481e-8dec-8dc0883bb018\",\"rawID\":\"000002\",\"realID\":\"000002\",\"type\":\"rc\",\"finder\":\"\",\"isRemoteID\":false,\"detectCounter\":37,\"model\":\"DJI FPV / DJI RC PRO\",\"freq\":\"2.4GHz\",\"threat\":100,\"iconUrl\":\"zk/dji_fpv_pro_rc.png\",\"seenTimes\":14,\"lon\":116.3638540602327,\"lat\":39.89402593380396,\"alt\":409.2425031391084,\"rcLon\":116.36885278748908,\"rcLat\":39.899764196586226,\"canSmartAttack\":false,\"isSmartAttack\":false,\"whiteListable\":true,\"whiteListName\":\"\",\"detectTime\":\"1970-05-03T10:52:50.6457
```

