package com.spectrum.similarity.io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * 测试数据生成器：生成 5 路仿真信号（仿真数据5路.csv），用于多信号与功率波动测试。
 *
 * <p>5 路频率对应实测 5 路信号（70/80/1268/2800/2900 MHz）；
 * 其中信号 3、5 的功率随时间正弦波动（测试"功率非恒定"路径），其余恒定；
 * 功率电平与实测相差约 11 dB（复现链路增益差异场景）。
 * 用法：java com.spectrum.similarity.io.TestDataGenerator
 */
public final class TestDataGenerator {

    private TestDataGenerator() {
    }

    public static void main(String[] args) throws IOException {
        Path out = Paths.get("..", "仿真数据5路.csv");
        double[] freqsMHz = {70, 80, 1268, 2800, 2900};
        double[] basePower = {-67.3, -67.7, -70.2, -63.7, -72.4};
        double[] amp = {0, 0, 1.5, 0, 1.5};          // 波动幅度（dB），0=恒定
        String[] mods = {"FM", "FM", "AM", "FM", "FM"};
        String[] pols = {"HORIZATION", "HORIZATION", "VERTICAL", "HORIZATION", "VERTICAL"};
        int nPoints = 47;                            // 每路 47 点，time 1~47 s

        StringBuilder sb = new StringBuilder();
        sb.append("signal,time,freq,power,module,polarization\n");
        for (int s = 0; s < freqsMHz.length; s++) {
            for (int t = 1; t <= nPoints; t++) {
                double power = basePower[s];
                if (amp[s] > 0) {
                    power += amp[s] * Math.sin(2 * Math.PI * t / 10.0); // 正弦波动
                }
                sb.append((s + 1)).append(',')
                  .append(t).append(',')
                  .append((long) freqsMHz[s]).append(',')
                  .append(String.format(java.util.Locale.ROOT, "%.4f", power)).append(',')
                  .append(mods[s]).append(',')
                  .append(pols[s]).append('\n');
            }
        }
        Files.createDirectories(out.getParent());
        Files.write(out, sb.toString().getBytes(StandardCharsets.UTF_8));
        System.out.println("已生成测试数据: " + out.toAbsolutePath());
        System.out.println("  5 路信号 x 47 点 = " + (5 * nPoints) + " 行；信号 3/5 功率波动（非恒定）");
    }
}