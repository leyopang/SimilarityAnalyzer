package com.spectrum.similarity.report;

import com.spectrum.similarity.analysis.SimilarityResult;
import com.spectrum.similarity.model.RealSignal;
import com.spectrum.similarity.model.SimSignal;

import java.util.List;

/**
 * 生成中文相似度分析报告（多信号版，Java 8，署名 leyopang）。
 */
public final class TextReportWriter {

    private TextReportWriter() {
    }

    private static String line(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append('=');
        }
        return sb.toString();
    }

    private static String dash(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append('-');
        }
        return sb.toString();
    }

    public static String build(List<SimSignal> sims, List<RealSignal> reals, List<SimilarityResult> results,
                               String simPath, String realPath, String generatedAt) {
        StringBuilder sb = new StringBuilder();
        sb.append(line(72)).append('\n');
        sb.append("            仿真与实测数据相似度分析报告（多信号）\n");
        sb.append(line(72)).append('\n');
        sb.append(" 分析工具 : SimilarityAnalyzer\n");
        sb.append(" 作者      : leyopang\n");
        sb.append(" 仿真数据 : ").append(simPath).append("（").append(sims.size()).append(" 路信号）\n");
        sb.append(" 实测数据 : ").append(realPath).append("（").append(reals.size()).append(" 路信号）\n");
        if (!reals.isEmpty() && !reals.get(0).getModulation().isEmpty()) {
            sb.append(" 实测属性 : modulation=").append(reals.get(0).getModulation())
                    .append("，polarization=").append(reals.get(0).getPolarization())
                    .append("（手动输入，作用于全部实测信号）\n");
        }
        sb.append(" 生成时间 : ").append(generatedAt).append('\n');
        sb.append(dash(72)).append('\n');

        // 一、汇总
        sb.append(" 一、各信号对相似度汇总（0~100 分）\n");
        sb.append(dash(72)).append('\n');
        sb.append(" 序号 | 信号对                 | Freq | Power | Time | 综合 | 结论    | 属性\n");
        sb.append(" -----|------------------------|------|-------|------|------|---------|------\n");
        double sum = 0;
        for (int i = 0; i < results.size(); i++) {
            SimilarityResult r = results.get(i);
            sum += r.getSTotal();
            String attr = (r.isModMatch() ? "M" : "m") + "/" + (r.isPolMatch() ? "P" : "p");
            sb.append(String.format("  %-4d | %-22s | %4.1f | %5.1f | %4.1f | %4.1f | %-7s | %s%n",
                    i + 1, (i < sims.size() ? sims.get(i).getName() : "") + " vs "
                            + (i < reals.size() ? reals.get(i).getName() : ""),
                    r.getSFreq(), r.getSPower(), r.getSTime(), r.getSTotal(),
                    r.getConclusion(), attr));
        }
        sb.append('\n');
        sb.append(String.format(" 平均综合相似度: %.1f 分%n", results.isEmpty() ? 0 : sum / results.size()));
        sb.append(" 属性列: M/P = modulation/polarization 一致；m/p = 不一致\n\n");

        // 二、各信号对详情
        sb.append(dash(72)).append('\n');
        sb.append(" 二、各信号对详细分析\n");
        sb.append(dash(72)).append('\n');
        for (int i = 0; i < results.size(); i++) {
            appendPair(sb, sims.get(i), reals.get(i), results.get(i));
            sb.append('\n');
        }

        // 三、方法学
        sb.append(dash(72)).append('\n');
        sb.append(" 三、方法学说明\n");
        sb.append(dash(72)).append('\n');
        sb.append(" 1. 频率相似度: S_freq = 100 x max(0, 1 - 相对偏差 / 0.1%)。\n");
        sb.append(" 2. 功率相似度: 电平 S_level（|均值差| <= 3 dB 满分，每超 1 dB 扣 8 分）x 0.6\n");
        sb.append("    + 形态 S_shape（100 - |std差| x 15）x 0.4；支持功率非恒定（随时间波动）场景。\n");
        sb.append(" 3. 时间相似度: 形态 S_shape（序列波动一致性）；时长/采样率属测量设置差异，不参与评分。\n");
        sb.append(" 4. 综合权重: 0.4 / 0.4 / 0.2，可配置。\n");
        sb.append(" 5. 逐点指标: 仿真按实测时间网格线性插值重采样后计算 RMSE 与带内覆盖率。\n");
        sb.append(" 6. 补偿（偏差校正）: 给仿真序列加常数偏移对齐参考面，是标准做法；评分采用不补偿口径，\n");
        sb.append("    补偿结果仅作补充说明，不掩盖真实差异。\n");
        sb.append(" 7. 信号属性: modulation/polarization 实测侧由命令行参数手动输入，与仿真对比一致性。\n");
        sb.append(" 8. 分数解读: >=90 高度一致 / 70~90 较相似 / 50~70 部分相似 / <50 相似度低。\n");
        sb.append(line(72)).append('\n');
        return sb.toString();
    }

    private static void appendPair(StringBuilder sb, SimSignal sim, RealSignal real, SimilarityResult r) {
        sb.append("【").append(sim.getName()).append(" vs ").append(real.getName()).append("】\n");
        sb.append(String.format("  频率: 仿真 %.3f MHz vs 实测 %.6f MHz（相对偏差 %.4f%%）-> Freq %.1f 分%n",
                sim.getFreqHz() / 1e6, real.getCenterFreqHz() / 1e6, r.getFreqRelDev() * 100, r.getSFreq()));
        sb.append(String.format("  功率: 仿真均值 %.2f dBm vs 实测均值 %.2f dBm（差 %.2f dB）-> 电平 %.1f 分%n",
                r.getSimMeanPowerDbm(), r.getRealMeanPowerDbm(), r.getPowerDeltaDb(), r.getSLevel()));
        sb.append(String.format("  形态: 仿真 std %.3f dB vs 实测 std %.3f dB -> %.1f 分 -> Power %.1f 分%n",
                r.getSimStdDb(), r.getRealStdDb(), r.getSShape(), r.getSPower()));
        sb.append(String.format("  时间: 形态一致（波动一致性）-> %.1f 分%n", r.getSTime()));
        sb.append(String.format("  综合: 0.4 x %.1f + 0.4 x %.1f + 0.2 x %.1f = %.1f 分（%s）%n",
                r.getSFreq(), r.getSPower(), r.getSTime(), r.getSTotal(), r.getConclusion()));
        sb.append(String.format("  属性: modulation 仿真[%s] vs 实测[%s]（%s）| polarization 仿真[%s] vs 实测[%s]（%s）%n",
                sim.getModulation(), real.getModulation(), r.isModMatch() ? "一致" : "不一致",
                sim.getPolarization(), real.getPolarization(), r.isPolMatch() ? "一致" : "不一致"));
        sb.append(String.format("  逐点: 不补偿 RMSE %.3f dB | 补偿 %.3f dB 后 RMSE %.4f dB（补偿量 %.3f dB）%n",
                r.getRmseNoComp(), r.getCompensationDb(), r.getRmseComp(), r.getCompensationDb()));
        sb.append(String.format("  说明: 补偿 = 给仿真序列加常数偏移（%.3f dB），对齐参考面后比较波形形态；%n",
                r.getCompensationDb()));
        sb.append("        评分采用不补偿口径，如实反映差异；补偿后结果证明波形形态吻合程度。\n");
    }
}