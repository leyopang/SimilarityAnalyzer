package com.spectrum.similarity.io;

import com.spectrum.similarity.model.SimPoint;
import com.spectrum.similarity.model.SimSignal;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 仿真数据解析器（Java 8）。
 *
 * <p>支持两种格式：
 * 1. 单信号：表头 time,freq,power,module,polarization（freq 单位 MHz，换算为 Hz）
 * 2. 多信号：表头 signal,time,freq,power,module,polarization（signal 列区分各路）
 */
public final class SimDataLoader {

    private SimDataLoader() {
    }

    public static List<SimSignal> load(Path path) throws IOException {
        Map<String, List<SimPoint>> groups = new LinkedHashMap<String, List<SimPoint>>();
        Map<String, Double> freqMap = new LinkedHashMap<String, Double>();
        Map<String, String> modMap = new LinkedHashMap<String, String>();
        Map<String, String> polMap = new LinkedHashMap<String, String>();
        boolean multi = false;
        boolean isHeader = true;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(Files.newInputStream(path), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (isHeader) {
                    String[] h = line.split(",", -1);
                    multi = h.length >= 6 && h[0].trim().equalsIgnoreCase("signal");
                    isHeader = false;
                    continue;
                }
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] c = line.split(",", -1);
                String key;
                double t;
                double freqHz;
                double power;
                String mod;
                String pol;
                if (multi) {
                    key = c[0].trim();
                    t = Double.parseDouble(c[1].trim());
                    freqHz = Double.parseDouble(c[2].trim()) * 1e6;
                    power = Double.parseDouble(c[3].trim());
                    mod = c[4].trim();
                    pol = c[5].trim();
                } else {
                    key = "signal1";
                    t = Double.parseDouble(c[0].trim());
                    freqHz = Double.parseDouble(c[1].trim()) * 1e6;
                    power = Double.parseDouble(c[2].trim());
                    mod = c.length > 3 ? c[3].trim() : "";
                    pol = c.length > 4 ? c[4].trim() : "";
                }
                List<SimPoint> list = groups.get(key);
                if (list == null) {
                    list = new ArrayList<SimPoint>();
                    groups.put(key, list);
                    freqMap.put(key, freqHz);
                    modMap.put(key, mod);
                    polMap.put(key, pol);
                }
                list.add(new SimPoint(t, power));
            }
        }
        List<SimSignal> signals = new ArrayList<SimSignal>();
        int idx = 1;
        for (Map.Entry<String, List<SimPoint>> e : groups.entrySet()) {
            String key = e.getKey();
            signals.add(new SimSignal("仿真信号" + idx, freqMap.get(key),
                    modMap.get(key), polMap.get(key), e.getValue()));
            idx++;
        }
        return signals;
    }
}