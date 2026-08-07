package com.spectrum.similarity.model;

/** 仿真数据一个采样点（Java 8 POJO）。频率上移至 SimSignal。 */
public final class SimPoint {
    private final double timeSec;
    private final double powerDbm;

    public SimPoint(double timeSec, double powerDbm) {
        this.timeSec = timeSec;
        this.powerDbm = powerDbm;
    }

    public double getTimeSec() {
        return timeSec;
    }

    public double getPowerDbm() {
        return powerDbm;
    }
}