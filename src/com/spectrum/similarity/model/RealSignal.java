package com.spectrum.similarity.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 实测一路信号（Java 8 POJO）：中心频率 + 调制/极化方式（手动输入）+ Trace 序列。 */
public final class RealSignal {
    private final String name;
    private final double centerFreqHz;
    private final String modulation;
    private final String polarization;
    private final List<MeasuredTrace> traces;

    public RealSignal(String name, double centerFreqHz, String modulation, String polarization,
                      List<MeasuredTrace> traces) {
        this.name = name;
        this.centerFreqHz = centerFreqHz;
        this.modulation = modulation;
        this.polarization = polarization;
        this.traces = Collections.unmodifiableList(new ArrayList<MeasuredTrace>(traces));
    }

    public String getName() {
        return name;
    }

    public double getCenterFreqHz() {
        return centerFreqHz;
    }

    public String getModulation() {
        return modulation;
    }

    public String getPolarization() {
        return polarization;
    }

    public List<MeasuredTrace> getTraces() {
        return traces;
    }

    /** 峰值功率均值（dBm）。 */
    public double meanPeakPower() {
        if (traces.isEmpty()) {
            return 0;
        }
        double s = 0;
        for (MeasuredTrace t : traces) {
            s += t.getPeakPowerDbm();
        }
        return s / traces.size();
    }

    /** 峰值功率标准差（dB）。 */
    public double stdPeakPower() {
        if (traces.isEmpty()) {
            return 0;
        }
        double m = meanPeakPower();
        double s = 0;
        for (MeasuredTrace t : traces) {
            double d = t.getPeakPowerDbm() - m;
            s += d * d;
        }
        return Math.sqrt(s / traces.size());
    }
}