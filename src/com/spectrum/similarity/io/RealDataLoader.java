package com.spectrum.similarity.io;

import com.spectrum.similarity.model.MeasuredTrace;
import com.spectrum.similarity.model.RealSignal;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * 实测数据（Keysight 频谱仪 CSV）解析器（Java 8）。
 *
 * <p>支持多 State：每个 State 为一路独立信号（不同中心频率、不同时间段），
 * 每条 Trace 取最大功率（= CenterFreq 处功率），时间戳相对各自 State 起点。
 */
public final class RealDataLoader {

    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("MMM'.'d'.'yyyy hh:mm:ss.SSS a", Locale.ENGLISH);

    private RealDataLoader() {
    }

    public static List<RealSignal> load(Path path, String modulation, String polarization) throws IOException {
        List<RealSignal> signals = new ArrayList<RealSignal>();
        List<MeasuredTrace> curTraces = null;
        long centerFreq = 0;
        LocalDateTime t0 = null;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(Files.newInputStream(path), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isEmpty() || line.startsWith("!")) {
                    continue;
                }
                String[] cells = line.split(",", -1);
                String c0 = cells[0].trim();
                if (c0.equals("BEGIN") || c0.equals("END")) {
                    continue;
                }
                if (c0.startsWith("State")) {
                    if (curTraces != null) {
                        signals.add(new RealSignal("实测信号" + (signals.size() + 1), centerFreq, modulation, polarization, curTraces));
                    }
                    curTraces = new ArrayList<MeasuredTrace>();
                    centerFreq = 0;
                    t0 = null;
                    for (String c : cells) {
                        String cc = c.trim();
                        if (cc.startsWith("CenterFreq")) {
                            centerFreq = Long.parseLong(cc.substring("CenterFreq".length()).trim());
                        }
                    }
                } else if (curTraces != null && isDigits(c0)) {
                    LocalDateTime ts = LocalDateTime.parse(cells[1].trim(), TIME_FMT);
                    if (t0 == null) {
                        t0 = ts;
                    }
                    double sec = Duration.between(t0, ts).toMillis() / 1000.0;
                    List<Double> powers = new ArrayList<Double>();
                    for (int i = 2; i < cells.length; i++) {
                        String c = cells[i].trim();
                        if (!c.isEmpty()) {
                            powers.add(Double.parseDouble(c));
                        }
                    }
                    double peak = Collections.max(powers);
                    curTraces.add(new MeasuredTrace(Integer.parseInt(c0), sec, peak));
                }
            }
        }
        if (curTraces != null) {
            signals.add(new RealSignal("实测信号" + (signals.size() + 1), centerFreq, modulation, polarization, curTraces));
        }
        return signals;
    }

    private static boolean isDigits(String s) {
        if (s.isEmpty()) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}