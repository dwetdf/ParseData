package org.datacenter.parsedata.device.radar;

public interface RadarDataParserStrategy {
    RadarData parseData(byte[] data);
}