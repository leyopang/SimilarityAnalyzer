package com.spectrum.similarity.analysis;

/**
 * 一对信号（仿真 vs 实测）的三维度相似度分析结果（Java 8 POJO）。
 */
public final class SimilarityResult {
    private final String simName;
    private final String realName;
    private final double simFreqHz;
    private final double realFreqHz;
    private final double freqRelDev;
    private final double sFreq;
    private final double simMeanPowerDbm;
    private final double realMeanPowerDbm;
    private final double powerDeltaDb;
    private final double sLevel;
    private final double simStdDb;
    private final double realStdDb;
    private final double sShape;
    private final double sPower;
    private final double sTime;
    private final double sTotal;
    private final boolean modMatch;
    private final boolean polMatch;
    private final int nPoints;
    private final double rmseNoComp;
    private final double cov1NoComp;
    private final double cov3NoComp;
    private final double compensationDb;
    private final double rmseComp;
    private final double cov05Comp;
    private final double cov1Comp;
    private final String conclusion;

    public SimilarityResult(String simName, String realName,
                            double simFreqHz, double realFreqHz, double freqRelDev, double sFreq,
                            double simMeanPowerDbm, double realMeanPowerDbm, double powerDeltaDb,
                            double sLevel, double simStdDb, double realStdDb, double sShape,
                            double sPower, double sTime, double sTotal,
                            boolean modMatch, boolean polMatch,
                            int nPoints, double rmseNoComp, double cov1NoComp, double cov3NoComp,
                            double compensationDb, double rmseComp, double cov05Comp, double cov1Comp,
                            String conclusion) {
        this.simName = simName;
        this.realName = realName;
        this.simFreqHz = simFreqHz;
        this.realFreqHz = realFreqHz;
        this.freqRelDev = freqRelDev;
        this.sFreq = sFreq;
        this.simMeanPowerDbm = simMeanPowerDbm;
        this.realMeanPowerDbm = realMeanPowerDbm;
        this.powerDeltaDb = powerDeltaDb;
        this.sLevel = sLevel;
        this.simStdDb = simStdDb;
        this.realStdDb = realStdDb;
        this.sShape = sShape;
        this.sPower = sPower;
        this.sTime = sTime;
        this.sTotal = sTotal;
        this.modMatch = modMatch;
        this.polMatch = polMatch;
        this.nPoints = nPoints;
        this.rmseNoComp = rmseNoComp;
        this.cov1NoComp = cov1NoComp;
        this.cov3NoComp = cov3NoComp;
        this.compensationDb = compensationDb;
        this.rmseComp = rmseComp;
        this.cov05Comp = cov05Comp;
        this.cov1Comp = cov1Comp;
        this.conclusion = conclusion;
    }

    public String getSimName() { return simName; }
    public String getRealName() { return realName; }
    public double getSimFreqHz() { return simFreqHz; }
    public double getRealFreqHz() { return realFreqHz; }
    public double getFreqRelDev() { return freqRelDev; }
    public double getSFreq() { return sFreq; }
    public double getSimMeanPowerDbm() { return simMeanPowerDbm; }
    public double getRealMeanPowerDbm() { return realMeanPowerDbm; }
    public double getPowerDeltaDb() { return powerDeltaDb; }
    public double getSLevel() { return sLevel; }
    public double getSimStdDb() { return simStdDb; }
    public double getRealStdDb() { return realStdDb; }
    public double getSShape() { return sShape; }
    public double getSPower() { return sPower; }
    public double getSTime() { return sTime; }
    public double getSTotal() { return sTotal; }
    public boolean isModMatch() { return modMatch; }
    public boolean isPolMatch() { return polMatch; }
    public int getNPoints() { return nPoints; }
    public double getRmseNoComp() { return rmseNoComp; }
    public double getCov1NoComp() { return cov1NoComp; }
    public double getCov3NoComp() { return cov3NoComp; }
    public double getCompensationDb() { return compensationDb; }
    public double getRmseComp() { return rmseComp; }
    public double getCov05Comp() { return cov05Comp; }
    public double getCov1Comp() { return cov1Comp; }
    public String getConclusion() { return conclusion; }
}