package org.datacenter.parsedata.device.radar;
import org.datacenter.parsedata.device.radar.data.*;
/**
 * 自动跟踪处理器接口
 */
@FunctionalInterface
public interface AutoTrackHandler {
    /**
     * 判断是否应该跟踪该目标
     * @param target 雷达探测到的目标
     * @return true表示需要跟踪，false表示不跟踪
     */
    boolean shouldTrack(RadarTarget target);

    /**
     * 创建默认的自动跟踪处理器
     * 默认跟踪条件：
     * 1. 距离小于8000米
     * 2. 速度大于100米/秒
     * 3. 高度在100-10000米之间
     */
    static AutoTrackHandler createDefault() {
        return target -> 
            target.getRange() < 8000 &&
            target.getSpeed() > 100 &&
            target.getAltitude() > 100 &&
            target.getAltitude() < 10000;
    }

    /**
     * 创建自定义距离范围的跟踪处理器
     */
    static AutoTrackHandler byRange(float minRange, float maxRange) {
        return target -> 
            target.getRange() >= minRange &&
            target.getRange() <= maxRange;
    }

    /**
     * 创建自定义速度范围的跟踪处理器
     */
    static AutoTrackHandler bySpeed(float minSpeed, float maxSpeed) {
        return target -> 
            target.getSpeed() >= minSpeed &&
            target.getSpeed() <= maxSpeed;
    }

    /**
     * 创建自定义高度范围的跟踪处理器
     */
    static AutoTrackHandler byAltitude(float minAltitude, float maxAltitude) {
        return target -> 
            target.getAltitude() >= minAltitude &&
            target.getAltitude() <= maxAltitude;
    }

    /**
     * 组合多个跟踪条件（AND关系）
     */
    default AutoTrackHandler and(AutoTrackHandler other) {
        return target -> this.shouldTrack(target) && other.shouldTrack(target);
    }

    /**
     * 组合多个跟踪条件（OR关系）
     */
    default AutoTrackHandler or(AutoTrackHandler other) {
        return target -> this.shouldTrack(target) || other.shouldTrack(target);
    }
} 