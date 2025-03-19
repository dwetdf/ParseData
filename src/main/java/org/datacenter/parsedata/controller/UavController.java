package org.datacenter.parsedata.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import jakarta.annotation.Resource;
import org.datacenter.parsedata.device.electricInvestigation.ElectricInvestigationDevice;
import org.datacenter.parsedata.util.*;
import org.datacenter.parsedata.factory.DeviceFactory;
import org.datacenter.parsedata.manager.DeviceManager;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List; // Add this line
@RestController
@RequestMapping("/api/v0")
@Api(value = "无人机接口", tags = "无人机接口")
public class UavController {

    private final DeviceManager deviceManager;

    @Autowired
    public UavController(DeviceManager deviceManager) {
        this.deviceManager = deviceManager;
    }

    private ElectricInvestigationDevice getDevice() {
        List<ElectricInvestigationDevice> devices = deviceManager.getElectricInvestigationDevices();
        if (devices.isEmpty()) {
            throw new IllegalStateException("No Electric Investigation device available");
        }
        return devices.get(0);
    }

    @Operation(summary = "无线-查询设备信息")
    @GetMapping("/getDeviceList")
    public ResponseDTO<ArrayNode> getDeviceList() {
        return getDevice().getDeviceList();
    }

    @Operation(summary = "无线-查询系统配置")
    @GetMapping("/getSystemConfig")
    public ResponseDTO<JsonNode> getSystemConfig() {
        return getDevice().querySystemConfig();
    }

    @Operation(summary = "无线-设置防御配置")
    @PostMapping("/setDefenseConfig")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "defenseDuration", value = "防御持续时间", dataType = "int"),
            @ApiImplicitParam(name = "defenseDelay", value = "防御延迟", dataType = "int"),
    })
    public ResponseDTO setDefenseConfig(int defenseDuration, int defenseDelay) {
        return getDevice().setDefenseConfig(defenseDuration, defenseDelay);
    }

    @Operation(summary = "无线-设置自动攻击")
    @PostMapping("/setAttackAuto")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "did", value = "设备id，默认读取SF1311013073", dataType = "String"),
            @ApiImplicitParam(name = "isCancel", value = "boolean类型", dataType = "String"),
    })
    public ResponseDTO setAttackAuto(String did, String isCancel) {
        return getDevice().setAttackAuto(did, isCancel);
    }
}
