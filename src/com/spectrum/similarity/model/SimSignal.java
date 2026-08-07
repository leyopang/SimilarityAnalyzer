package com.spectrum.similarity.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 仿真一路信号（Java 8 POJO）：频率 + 调制/极化方式 + 时间序列（功率可恒定或波动）。 */
public final class SimSignal {
    private final String name;
    private final double freqHz;
    private final String modulation;
    private final String polarization;
    private final List<SimPoint> points;

    public SimSignal(String name, double freqHz, String modulation, String polarization,
                     List<SimPoint> points) {
        this.name = name;
        this.freqHz = freqHz;
        this.modulation = modulation;
        this.polarization = polarization;
        this.points = Collections.unmodifiableList(new ArrayList<SimPoint>(points));
    }

    public String getName() {
        return name;
    }

    public double getFreqHz() {
        return freqHz;
    }

    public String getModulation() {
        return modulation;
    }

    public String getPolarization() {
        return polarization;
    }

    public List<SimPoint> getPoints() {
        return points;
    }

    /** 功率均值（dBm）。 */
    public double meanPower() {
        if (points.isEmpty()) {
            return 0;
        }
        double s = 0;
        for (SimPoint p : points) {
            s += p.getPowerDbm();
        }
        return s / points.size();
    }

    /** 功率标准差（dB），衡量随时间波动程度。 */
    public double stdPower() {
        if (points.isEmpty()) {
            return 0;
        }
        double m = meanPower();
        double s = 0;
        for (SimPoint p : points) {
            double d = p.getPowerDbm() - m;
            s += d * d;
        }
        return Math.sqrt(s / points.size());
    }
}