package com.spectrum.similarity.analysis;

import com.spectrum.similarity.model.MeasuredTrace;
import com.spectrum.similarity.model.RealSignal;
import com.spectrum.similarity.model.SimPoint;
import com.spectrum.similarity.model.SimSignal;

import java.util.ArrayList;
import java.util.List;

/**
 * 三维度相似度计算器（优化版：支持功率非恒定、多信号，Java 8）。
 *
 * <p>评分规则（方案 v0.3）：
 * <ul>
 *   <li>Freq：S = 100 x max(0, 1 - 相对偏差/0.1%)</li>
 *   <li>Power：电平 S_level（|均值差|<=3dB 满分，每超 1dB 扣 8 分）+ 形态 S_shape（100 - |std差| x 15）</li>
 *   <li>Time：形态 S_shape（序列波动一致性）</li>
 *   <li>综合：0.4 x Freq + 0.4 x Power + 0.2 x Time</li>
 * </ul>
 */
public final class SimilarityCalculator {

    public static final double FREQ_TOLERANCE = 0.001;
    public static final double POWER_LEVEL_TOL = 3.0;
    public static final double LEVEL_PENALTY = 8.0;
    public static final double SHAPE_PENALTY = 15.0;
    public static final double W_FREQ = 0.4;
    public static final double W_POWER = 0.4;
    public static final double W_TIME = 0.2;

    private SimilarityCalculator() {
    }

    /** 逐对分析（按顺序一一对应）。 */
    public static List<SimilarityResult> analyzeAll(List<SimSignal> sims, List<RealSignal> reals) {
        List<SimilarityResult> results = new ArrayList<SimilarityResult>();
        int n = Math.min(sims.size(), reals.size());
        for (int i = 0; i < n; i++) {
            results.add(analyze(sims.get(i), reals.get(i)));
        }
        return results;
    }

    public static SimilarityResult analyze(SimSignal sim, RealSignal real) {
        int n = real.getTraces().size();
        double[] realPeaks = new double[n];
        double[] realTimes = new double[n];
        for (int i = 0; i < n; i++) {
            MeasuredTrace t = real.getTraces().get(i);
            realPeaks[i] = t.getPeakPowerDbm();
            realTimes[i] = t.getTimeSec();
        }
        double realMean = real.meanPeakPower();
        double realStd = real.stdPeakPower();
        double simMean = sim.meanPower();
        double simStd = sim.stdPower();

        // 仿真重采样到实测时间网格（线性插值；支持恒定与非恒定）
        double[] simResampled = resample(sim, realTimes);

        // ---- Freq ----
        double simFreq = sim.getFreqHz();
        double realFreq = real.getCenterFreqHz();
        double relDev = Math.abs(realFreq - simFreq) / simFreq;
        double sFreq = 100 * Math.max(0, 1 - relDev / FREQ_TOLERANCE);

        // ---- Power ----
        double delta = Math.abs(realMean - simMean);
        double sLevel = delta <= POWER_LEVEL_TOL
                ? 100
                : Math.max(0, 100 - (delta - POWER_LEVEL_TOL) * LEVEL_PENALTY);
        double sShape = Math.max(0, 100 - Math.abs(simStd - realStd) * SHAPE_PENALTY);
        double sPower = 0.6 * sLevel + 0.4 * sShape;

        // ---- Time（形态）----
        double sTime = sShape;

        // ---- 综合 ----
        double sTotal = W_FREQ * sFreq + W_POWER * sPower + W_TIME * sTime;

        // ---- 信号属性对比 ----
        boolean modMatch = sim.getModulation().equalsIgnoreCase(real.getModulation());
        boolean polMatch = sim.getPolarization().equalsIgnoreCase(real.getPolarization());

        // ---- 扩充后逐点指标 ----
        double rmseNo = rmse(realPeaks, simResampled);
        double cov1 = coverage(realPeaks, simResampled, 1.0);
        double cov3 = coverage(realPeaks, simResampled, 3.0);
        double comp = realMean - simMean;
        double[] simComp = new double[n];
        for (int i = 0; i < n; i++) {
            simComp[i] = simResampled[i] + comp;
        }
        double rmseC = rmse(realPeaks, simComp);
        double cov05 = coverage(realPeaks, simComp, 0.5);
        double cov1c = coverage(realPeaks, simComp, 1.0);

        String conclusion = conclusion(sTotal);
        return new SimilarityResult(sim.getName(), real.getName(),
                simFreq, realFreq, relDev, sFreq,
                simMean, realMean, delta,
                sLevel, simStd, realStd, sShape,
                sPower, sTime, sTotal,
                modMatch, polMatch,
                n, rmseNo, cov1, cov3, comp, rmseC, cov05, cov1c, conclusion);
    }

    /** 仿真按实测时间网格线性插值重采样。 */
    public static double[] resample(SimSignal sim, double[] times) {
        List<SimPoint> pts = sim.getPoints();
        int m = pts.size();
        double[] simT = new double[m];
        double[] simP = new double[m];
        for (int i = 0; i < m; i++) {
            simT[i] = pts.get(i).getTimeSec();
            simP[i] = pts.get(i).getPowerDbm();
        }
        double[] out = new double[times.length];
        for (int i = 0; i < times.length; i++) {
            double t = times[i];
            if (t <= simT[0]) {
                out[i] = simP[0];
                continue;
            }
            if (t >= simT[m - 1]) {
                out[i] = simP[m - 1];
                continue;
            }
            int j = 1;
            while (j < m - 1 && simT[j] < t) {
                j++;
            }
            double f = (t - simT[j - 1]) / (simT[j] - simT[j - 1]);
            out[i] = simP[j - 1] + f * (simP[j] - simP[j - 1]);
        }
        return out;
    }

    private static String conclusion(double sTotal) {
        if (sTotal >= 90) {
            return "高度一致";
        }
        if (sTotal >= 70) {
            return "较相似";
        }
        if (sTotal >= 50) {
            return "部分相似";
        }
        return "相似度低";
    }

    private static double rmse(double[] a, double[] b) {
        double s = 0;
        for (int i = 0; i < a.length; i++) {
            double d = a[i] - b[i];
            s += d * d;
        }
        return Math.sqrt(s / a.length);
    }

    private static double coverage(double[] a, double[] b, double band) {
        int cnt = 0;
        for (int i = 0; i < a.length; i++) {
            if (Math.abs(a[i] - b[i]) <= band) {
                cnt++;
            }
        }
        return (double) cnt / a.length;
    }
}