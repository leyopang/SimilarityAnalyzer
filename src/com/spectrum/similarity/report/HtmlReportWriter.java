package com.spectrum.similarity.report;

import com.spectrum.similarity.analysis.SimilarityCalculator;
import com.spectrum.similarity.analysis.SimilarityResult;
import com.spectrum.similarity.model.MeasuredTrace;
import com.spectrum.similarity.model.RealSignal;
import com.spectrum.similarity.model.SimSignal;

import java.util.List;
import java.util.Locale;

/**
 * 生成自包含 HTML 图表报告（多信号版，Java 8，浏览器直接打开）。
 * 含 SVG：每对信号的功率-时间曲线对比、各信号对综合相似度条形图。
 */
public final class HtmlReportWriter {

    private HtmlReportWriter() {
    }

    public static String build(List<SimSignal> sims, List<RealSignal> reals, List<SimilarityResult> results,
                               String generatedAt) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html>\n<html lang=\"zh-CN\">\n<head>\n<meta charset=\"UTF-8\">\n");
        sb.append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n");
        sb.append("<title>仿真与实测数据相似度分析报告（多信号）</title>\n");
        sb.append(style());
        sb.append("</head>\n<body>\n<div class=\"container\">\n");

        // 头部
        sb.append("<div class=\"header\">\n");
        sb.append("  <h1>仿真与实测数据相似度分析报告（多信号）</h1>\n");
        sb.append("  <div class=\"meta\">作者：leyopang</div>\n");
        sb.append("  <div class=\"meta\">分析工具：SimilarityAnalyzer &nbsp;|&nbsp; 生成时间：")
                .append(generatedAt).append("</div>\n");
        sb.append("  <div class=\"meta\">仿真 ").append(sims.size()).append(" 路 vs 实测 ").append(reals.size())
                .append(" 路");
        if (!reals.isEmpty() && !reals.get(0).getModulation().isEmpty()) {
            sb.append(" &nbsp;|&nbsp; 实测属性（手动输入）：modulation=").append(reals.get(0).getModulation())
                    .append("，polarization=").append(reals.get(0).getPolarization());
        }
        sb.append("</div>\n</div>\n");

        // 一、总体结论
        double avg = 0;
        for (SimilarityResult r : results) {
            avg += r.getSTotal();
        }
        avg = results.isEmpty() ? 0 : avg / results.size();
        sb.append("<h2>一、总体结论</h2>\n<div class=\"card\">\n");
        sb.append("<p class=\"score-line\">共 ").append(results.size())
                .append(" 对信号，平均综合相似度 <span class=\"big-score\">")
                .append(String.format(Locale.ROOT, "%.1f", avg)).append("</span> 分 / 100</p>\n");
        sb.append(overviewTable(results));
        sb.append(scoreBarSvg(results));
        sb.append("</div>\n");

        // 二、数据概况
        sb.append("<h2>二、数据概况</h2>\n<div class=\"card\">\n");
        sb.append("<table>\n<tr><th>信号对</th><th>仿真频率 (MHz)</th><th>实测中心频率 (MHz)</th>")
                .append("<th>仿真功率均值/波动 (dBm)</th><th>实测功率均值/波动 (dBm)</th></tr>\n");
        for (int i = 0; i < results.size(); i++) {
            SimilarityResult r = results.get(i);
            sb.append("<tr><td>信号对 ").append(i + 1).append("</td><td>")
                    .append(String.format(Locale.ROOT, "%.3f", r.getSimFreqHz() / 1e6))
                    .append("</td><td>").append(String.format(Locale.ROOT, "%.6f", r.getRealFreqHz() / 1e6))
                    .append("</td><td>").append(String.format(Locale.ROOT, "%.2f ± %.3f", r.getSimMeanPowerDbm(), r.getSimStdDb()))
                    .append("</td><td>").append(String.format(Locale.ROOT, "%.2f ± %.3f", r.getRealMeanPowerDbm(), r.getRealStdDb()))
                    .append("</td></tr>\n");
        }
        sb.append("</table>\n");
        sb.append("<p>说明：功率支持非恒定（随时间波动）；实测 modulation/polarization 由参数手动输入。</p>\n");
        sb.append("</div>\n");

        // 三、各信号对
        sb.append("<h2>三、各信号对详细分析</h2>\n");
        for (int i = 0; i < results.size(); i++) {
            sb.append(pairCard(sims.get(i), reals.get(i), results.get(i), i + 1));
        }

        // 四、方法学
        sb.append("<h2>四、方法学说明</h2>\n<div class=\"card method\">\n<ol>\n");
        sb.append("<li><b>频率相似度</b>：S = 100 × max(0, 1 − 相对偏差/0.1%)。</li>\n");
        sb.append("<li><b>功率相似度</b>：电平（|均值差|≤3 dB 满分，每超 1 dB 扣 8 分）× 0.6 + 形态（100 − |std差|×15）× 0.4；支持功率非恒定。</li>\n");
        sb.append("<li><b>时间相似度</b>：形态（波动一致性）。</li>\n");
        sb.append("<li><b>综合权重</b>：0.4 / 0.4 / 0.2，可配置。</li>\n");
        sb.append("<li><b>逐点指标</b>：仿真按实测时间网格重采样后计算 RMSE 与带内覆盖率。</li>\n");
        sb.append("<li><b>补偿</b>：偏差校正/均值对齐的标准做法，评分采用不补偿口径，补偿结果仅作补充说明。</li>\n");
        sb.append("<li><b>信号属性</b>：modulation/polarization 实测侧手动输入，与仿真对比一致性。</li>\n");
        sb.append("</ol>\n</div>\n");

        sb.append("<div class=\"footer\">SimilarityAnalyzer 自动生成 · 数据来源：Keysight 频谱分析仪</div>\n");
        sb.append("</div>\n</body>\n</html>\n");
        return sb.toString();
    }

    private static String overviewTable(List<SimilarityResult> results) {
        StringBuilder sb = new StringBuilder();
        sb.append("<table>\n<tr><th>信号对</th><th>Freq</th><th>Power</th><th>Time</th><th>综合</th>")
                .append("<th>结论</th><th>属性</th></tr>\n");
        for (int i = 0; i < results.size(); i++) {
            SimilarityResult r = results.get(i);
            sb.append("<tr><td>信号对 ").append(i + 1).append("</td><td><b>")
                    .append(String.format(Locale.ROOT, "%.1f", r.getSFreq())).append(" 分</b></td><td><b>")
                    .append(String.format(Locale.ROOT, "%.1f", r.getSPower())).append(" 分</b></td><td><b>")
                    .append(String.format(Locale.ROOT, "%.1f", r.getSTime())).append(" 分</b></td><td><b>")
                    .append(String.format(Locale.ROOT, "%.1f", r.getSTotal())).append(" 分</b></td><td>")
                    .append(r.getConclusion()).append("</td><td>")
                    .append(r.isModMatch() ? "M✓" : "M✗").append(" / ").append(r.isPolMatch() ? "P✓" : "P✗")
                    .append("</td></tr>\n");
        }
        sb.append("</table>\n");
        return sb.toString();
    }

    private static String pairCard(SimSignal sim, RealSignal real, SimilarityResult r, int idx) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"card state\">\n");
        sb.append("<h3>信号对 ").append(idx).append("：").append(sim.getName()).append(" vs ")
                .append(real.getName()).append(" —— 综合 ")
                .append(String.format(Locale.ROOT, "%.1f", r.getSTotal())).append(" 分（")
                .append(r.getConclusion()).append("）</h3>\n");
        sb.append("<table class=\"mini\">\n");
        sb.append("<tr><td>频率偏差</td><td>").append(String.format(Locale.ROOT, "%.4f%%", r.getFreqRelDev() * 100))
                .append("</td><td>Freq 相似度</td><td><b>").append(String.format(Locale.ROOT, "%.1f", r.getSFreq()))
                .append(" 分</b></td></tr>\n");
        sb.append("<tr><td>功率均值差</td><td>").append(String.format(Locale.ROOT, "%.2f", r.getPowerDeltaDb()))
                .append(" dB</td><td>Power 相似度</td><td><b>").append(String.format(Locale.ROOT, "%.1f", r.getSPower()))
                .append(" 分</b>（电平 ").append(String.format(Locale.ROOT, "%.1f", r.getSLevel()))
                .append(" ×0.6 + 形态 ").append(String.format(Locale.ROOT, "%.1f", r.getSShape())).append(" ×0.4）</td></tr>\n");
        sb.append("<tr><td>波动 std（仿真/实测）</td><td>")
                .append(String.format(Locale.ROOT, "%.3f / %.3f", r.getSimStdDb(), r.getRealStdDb()))
                .append(" dB</td><td>Time 相似度</td><td><b>").append(String.format(Locale.ROOT, "%.1f", r.getSTime()))
                .append(" 分</b></td></tr>\n");
        sb.append("<tr><td>modulation</td><td>").append(sim.getModulation()).append(" vs ").append(real.getModulation())
                .append("（").append(r.isModMatch() ? "一致" : "不一致").append("）</td>")
                .append("<td>polarization</td><td>").append(sim.getPolarization()).append(" vs ").append(real.getPolarization())
                .append("（").append(r.isPolMatch() ? "一致" : "不一致").append("）</td></tr>\n");
        sb.append("<tr><td>逐点指标</td><td colspan=\"3\">不补偿 RMSE ")
                .append(String.format(Locale.ROOT, "%.3f", r.getRmseNoComp())).append(" dB | 补偿 ")
                .append(String.format(Locale.ROOT, "%.3f", r.getCompensationDb())).append(" dB 后 RMSE ")
                .append(String.format(Locale.ROOT, "%.4f", r.getRmseComp())).append(" dB</td></tr>\n");
        sb.append("</table>\n");
        sb.append("<div class=\"chart-title\">功率-时间曲线：实测（蓝）vs 仿真（红虚线）vs 补偿后仿真（绿虚线）</div>\n");
        sb.append(powerTimeSvg(real, sim, r));
        sb.append("</div>\n");
        return sb.toString();
    }

    /** 功率-时间曲线：实测（蓝实线）、仿真（红虚线）、补偿后仿真（绿虚线，画在最上层）。 */
    private static String powerTimeSvg(RealSignal real, SimSignal sim, SimilarityResult r) {
        List<MeasuredTrace> traces = real.getTraces();
        double[] times = new double[traces.size()];
        double[] peaks = new double[traces.size()];
        double tMax = 0;
        for (int i = 0; i < traces.size(); i++) {
            MeasuredTrace t = traces.get(i);
            times[i] = t.getTimeSec();
            peaks[i] = t.getPeakPowerDbm();
            tMax = Math.max(tMax, t.getTimeSec());
        }
        double[] simRes = SimilarityCalculator.resample(sim, times);

        double w = 880;
        double h = 380;
        double ml = 70;
        double mr = 28;
        double mt = 34;
        double mb = 50;
        double plotW = w - ml - mr;
        double plotH = h - mt - mb;
        double yLo = Math.floor(Math.min(min(peaks), min(simRes)) / 5) * 5;
        double yHi = Math.ceil(Math.max(max(peaks), max(simRes)) / 5) * 5;
        if (yHi - yLo < 10) {
            yHi = yLo + 10;
        }
        double xs = plotW / Math.max(tMax, 1e-9);
        double ys = plotH / (yHi - yLo);
        double compP = r.getCompensationDb();

        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.ROOT,
                "<svg viewBox=\"0 0 %.0f %.0f\" xmlns=\"http://www.w3.org/2000/svg\" role=\"img\">", w, h));
        int nYTicks = 6;
        for (int i = 0; i <= nYTicks; i++) {
            double yv = yLo + (yHi - yLo) * i / nYTicks;
            double y = mt + (yHi - yv) * ys;
            sb.append(String.format(Locale.ROOT,
                    "<line x1=\"%.1f\" y1=\"%.1f\" x2=\"%.1f\" y2=\"%.1f\" stroke=\"#e8ecef\"/>", ml, y, w - mr, y));
            sb.append(String.format(Locale.ROOT,
                    "<text x=\"%.1f\" y=\"%.1f\" font-size=\"11\" fill=\"#666\" text-anchor=\"end\">%.1f</text>",
                    ml - 8, y + 4, yv));
        }
        int nXTicks = 6;
        for (int i = 0; i <= nXTicks; i++) {
            double tv = tMax * i / nXTicks;
            double x = ml + tv * xs;
            sb.append(String.format(Locale.ROOT,
                    "<line x1=\"%.1f\" y1=\"%.1f\" x2=\"%.1f\" y2=\"%.1f\" stroke=\"#e8ecef\"/>", x, mt, x, mt + plotH));
            sb.append(String.format(Locale.ROOT,
                    "<text x=\"%.1f\" y=\"%.1f\" font-size=\"11\" fill=\"#666\" text-anchor=\"middle\">%.1f</text>",
                    x, h - mb + 16, tv));
        }
        sb.append(String.format(Locale.ROOT,
                "<text x=\"%.1f\" y=\"%.1f\" font-size=\"12\" fill=\"#333\" text-anchor=\"middle\">时间 (s)</text>",
                ml + plotW / 2, h - 8));
        sb.append(String.format(Locale.ROOT,
                "<text x=\"16\" y=\"%.1f\" font-size=\"12\" fill=\"#333\" text-anchor=\"middle\" "
                        + "transform=\"rotate(-90 16 %.1f)\">功率 (dBm)</text>",
                mt + plotH / 2, mt + plotH / 2));
        // 仿真线（红虚线，重采样后）
        StringBuilder ptsSim = new StringBuilder();
        for (int i = 0; i < simRes.length; i++) {
            double x = ml + times[i] * xs;
            double y = mt + (yHi - simRes[i]) * ys;
            ptsSim.append(String.format(Locale.ROOT, "%.1f,%.1f ", x, y));
        }
        sb.append("<polyline points=\"").append(ptsSim.toString().trim())
                .append("\" fill=\"none\" stroke=\"#c00000\" stroke-width=\"1.5\" stroke-dasharray=\"7,4\"/>");
        // 实测线（蓝实线）
        StringBuilder pts = new StringBuilder();
        for (int i = 0; i < peaks.length; i++) {
            double x = ml + times[i] * xs;
            double y = mt + (yHi - peaks[i]) * ys;
            pts.append(String.format(Locale.ROOT, "%.1f,%.1f ", x, y));
        }
        sb.append("<polyline points=\"").append(pts.toString().trim())
                .append("\" fill=\"none\" stroke=\"#1f4e79\" stroke-width=\"2\"/>");
        // 补偿后仿真线（绿虚线，最上层，与实测接近时可见叠加）
        StringBuilder ptsComp = new StringBuilder();
        for (int i = 0; i < simRes.length; i++) {
            double x = ml + times[i] * xs;
            double y = mt + (yHi - (simRes[i] + compP)) * ys;
            ptsComp.append(String.format(Locale.ROOT, "%.1f,%.1f ", x, y));
        }
        sb.append("<polyline points=\"").append(ptsComp.toString().trim())
                .append("\" fill=\"none\" stroke=\"#2f9e44\" stroke-width=\"1.5\" stroke-dasharray=\"7,4\"/>");
        // 图例
        sb.append("<rect x=\"").append(w - mr - 250).append("\" y=\"8\" width=\"244\" height=\"72\" rx=\"6\" fill=\"#ffffff\" opacity=\"0.92\"/>");
        sb.append("<line x1=\"").append(w - mr - 238).append("\" y1=\"22\" x2=\"").append(w - mr - 198).append("\" y2=\"22\" stroke=\"#1f4e79\" stroke-width=\"2\"/>");
        sb.append("<text x=\"").append(w - mr - 190).append("\" y=\"26\" font-size=\"11\" fill=\"#333\">实测峰值功率</text>");
        sb.append("<line x1=\"").append(w - mr - 238).append("\" y1=\"44\" x2=\"").append(w - mr - 198).append("\" y2=\"44\" stroke=\"#c00000\" stroke-width=\"1.5\" stroke-dasharray=\"7,4\"/>");
        sb.append("<text x=\"").append(w - mr - 190).append("\" y=\"48\" font-size=\"11\" fill=\"#333\">仿真</text>");
        sb.append("<line x1=\"").append(w - mr - 238).append("\" y1=\"66\" x2=\"").append(w - mr - 198).append("\" y2=\"66\" stroke=\"#2f9e44\" stroke-width=\"1.5\" stroke-dasharray=\"7,4\"/>");
        sb.append("<text x=\"").append(w - mr - 190).append("\" y=\"70\" font-size=\"11\" fill=\"#333\">补偿后仿真</text>");
        sb.append("</svg>\n");
        return sb.toString();
    }

    /** 各信号对综合相似度条形图。 */
    private static String scoreBarSvg(List<SimilarityResult> results) {
        double w = 880;
        double h = 300;
        double ml = 60;
        double mr = 30;
        double mt = 30;
        double mb = 50;
        double plotW = w - ml - mr;
        double plotH = h - mt - mb;
        int n = results.size();
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.ROOT,
                "<svg viewBox=\"0 0 %.0f %.0f\" xmlns=\"http://www.w3.org/2000/svg\" role=\"img\">", w, h));
        for (int v = 0; v <= 100; v += 20) {
            double y = mt + (100 - v) * plotH / 100;
            sb.append(String.format(Locale.ROOT,
                    "<line x1=\"%.1f\" y1=\"%.1f\" x2=\"%.1f\" y2=\"%.1f\" stroke=\"%s\"/>",
                    ml, y, w - mr, y, v == 0 ? "#333" : "#e8ecef"));
            sb.append(String.format(Locale.ROOT,
                    "<text x=\"%.1f\" y=\"%.1f\" font-size=\"11\" fill=\"#666\" text-anchor=\"end\">%d</text>",
                    ml - 8, y + 4, v));
        }
        double slot = plotW / n;
        double bw = Math.min(slot * 0.5, 90);
        for (int i = 0; i < n; i++) {
            double score = results.get(i).getSTotal();
            double cx = ml + slot * (i + 0.5);
            double hh = Math.max(score / 100 * plotH, 2);
            double yTop = mt + (100 - score) * plotH / 100;
            sb.append(String.format(Locale.ROOT,
                    "<rect x=\"%.1f\" y=\"%.1f\" width=\"%.1f\" height=\"%.1f\" fill=\"#1f4e79\" rx=\"3\"/>",
                    cx - bw / 2, yTop, bw, hh));
            sb.append(String.format(Locale.ROOT,
                    "<text x=\"%.1f\" y=\"%.1f\" font-size=\"13\" fill=\"#1f4e79\" text-anchor=\"middle\" font-weight=\"bold\">%.1f</text>",
                    cx, yTop - 8, score));
            sb.append(String.format(Locale.ROOT,
                    "<text x=\"%.1f\" y=\"%.1f\" font-size=\"12\" fill=\"#333\" text-anchor=\"middle\">信号对 %d</text>",
                    cx, h - mb + 16, i + 1));
        }
        sb.append(String.format(Locale.ROOT,
                "<text x=\"%.1f\" y=\"%.1f\" font-size=\"12\" fill=\"#333\" text-anchor=\"middle\">综合相似度（0~100 分）</text>",
                ml + plotW / 2, h - 8));
        sb.append("</svg>\n");
        return sb.toString();
    }

    private static double min(double[] a) {
        double m = Double.MAX_VALUE;
        for (double v : a) {
            m = Math.min(m, v);
        }
        return m;
    }

    private static double max(double[] a) {
        double m = -Double.MAX_VALUE;
        for (double v : a) {
            m = Math.max(m, v);
        }
        return m;
    }

    private static String style() {
        return "<style>\n"
                + "body{font-family:\"Microsoft YaHei\",\"Segoe UI\",sans-serif;background:#eef1f5;color:#222;margin:0;padding:24px;}\n"
                + ".container{max-width:980px;margin:0 auto;}\n"
                + ".header{background:linear-gradient(135deg,#1f4e79,#2e75b6);color:#fff;padding:26px 32px;border-radius:10px;margin-bottom:22px;box-shadow:0 2px 8px rgba(31,78,121,.3);}\n"
                + ".header h1{margin:0 0 10px;font-size:26px;letter-spacing:1px;}\n"
                + ".header .meta{font-size:13px;opacity:.92;margin-top:3px;}\n"
                + "h2{color:#1f4e79;border-left:5px solid #1f4e79;padding-left:12px;margin:34px 0 14px;font-size:20px;}\n"
                + ".card{background:#fff;border-radius:10px;padding:22px 26px;margin-bottom:20px;box-shadow:0 1px 4px rgba(0,0,0,.08);}\n"
                + "table{width:100%;border-collapse:collapse;font-size:14px;margin:10px 0 14px;}\n"
                + "th{background:#1f4e79;color:#fff;padding:9px 12px;text-align:left;font-weight:600;}\n"
                + "td{padding:8px 12px;border-bottom:1px solid #e8ecef;}\n"
                + "tr:nth-child(even) td{background:#f7fafc;}\n"
                + ".score-line{font-size:15px;margin:6px 0;}\n"
                + ".big-score{font-size:42px;font-weight:800;color:#1f4e79;}\n"
                + ".state h3{color:#1f4e79;margin:0 0 10px;font-size:17px;}\n"
                + ".chart-title{font-size:13px;color:#555;margin:14px 0 6px;}\n"
                + "svg{width:100%;height:auto;display:block;}\n"
                + ".method li{margin:6px 0;line-height:1.7;}\n"
                + ".footer{text-align:center;color:#8a94a0;font-size:12px;margin:26px 0 10px;}\n"
                + "</style>\n";
    }
}