package com.spectrum.similarity.model;

/** 实测数据一条 Trace 的提取结果（Java 8 POJO）。 */
public final class MeasuredTrace {
    private final int traceId;
    private final double timeSec;
    private final double peakPowerDbm;

    public MeasuredTrace(int traceId, double timeSec, double peakPowerDbm) {
        this.traceId = traceId;
        this.timeSec = timeSec;
        this.peakPowerDbm = peakPowerDbm;
    }

    public int getTraceId() {
        return traceId;
    }

    public double getTimeSec() {
        return timeSec;
    }

    public double getPeakPowerDbm() {
        return peakPowerDbm;
    }
}