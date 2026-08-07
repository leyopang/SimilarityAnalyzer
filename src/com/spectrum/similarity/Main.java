package com.spectrum.similarity;

import com.spectrum.similarity.analysis.SimilarityCalculator;
import com.spectrum.similarity.analysis.SimilarityResult;
import com.spectrum.similarity.io.RealDataLoader;
import com.spectrum.similarity.io.SimDataLoader;
import com.spectrum.similarity.model.RealSignal;
import com.spectrum.similarity.model.SimSignal;
import com.spectrum.similarity.report.HtmlReportWriter;
import com.spectrum.similarity.report.TextReportWriter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 仿真与实测数据相似度分析工具 SimilarityAnalyzer（多信号优化版，Java 8）
 *
 * <p>用法：
 * java com.spectrum.similarity.Main [仿真csv] [实测csv] [--modulation 值] [--polarization 值]
 * 实测 modulation/polarization 由参数手动输入（作用于全部实测信号）。
 * 报告输出到工作区根目录 output 文件夹（analysis_report.txt / .html）。
 */
public class Main {

    public static void main(String[] args) {
        String simPath = ".." + java.io.File.separator + "仿真数据.csv";
        String realPath = ".." + java.io.File.separator + "1路信号.csv";
        String mod = "";
        String pol = "";
        int pos = 0;
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--modulation") && i + 1 < args.length) {
                mod = args[++i];
            } else if (args[i].equals("--polarization") && i + 1 < args.length) {
                pol = args[++i];
            } else if (!args[i].startsWith("--")) {
                if (pos == 0) {
                    simPath = args[i];
                } else if (pos == 1) {
                    realPath = args[i];
                }
                pos++;
            }
        }
        try {
            List<SimSignal> sims = SimDataLoader.load(Paths.get(simPath));
            List<RealSignal> reals = RealDataLoader.load(Paths.get(realPath), mod, pol);
            List<SimilarityResult> results = SimilarityCalculator.analyzeAll(sims, reals);
            String generatedAt = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            String txtReport = TextReportWriter.build(sims, reals, results, simPath, realPath, generatedAt);
            Path txtOut = Paths.get("..", "output", "analysis_report.txt");
            Files.createDirectories(txtOut.getParent());
            Files.write(txtOut, txtReport.getBytes(StandardCharsets.UTF_8));

            String htmlReport = HtmlReportWriter.build(sims, reals, results, generatedAt);
            Path htmlOut = Paths.get("..", "output", "analysis_report.html");
            Files.write(htmlOut, htmlReport.getBytes(StandardCharsets.UTF_8));

            System.out.println("文本报告  : " + txtOut.toAbsolutePath());
            System.out.println("HTML 报告 : " + htmlOut.toAbsolutePath() + "（浏览器打开即看）");
            System.out.println();
            System.out.println(txtReport);
        } catch (IOException e) {
            System.err.println("读取文件失败: " + e.getMessage());
            System.err.println("用法: java com.spectrum.similarity.Main [仿真csv] [实测csv] [--modulation 值] [--polarization 值]");
        }
    }
}