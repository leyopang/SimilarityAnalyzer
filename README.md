# SimilarityAnalyzer（仿真与实测数据相似度分析工具）

基于 Java 的数据相似度分析工具：从**时间（Time）、频率（Freq）、功率（Power）**三个维度量化仿真数据与实测数据的相似度，输出 **0~100 分**的量化评分与图文分析报告。支持多组不同频率信号、功率随时间波动（非恒定）等场景。

## 功能特性

- **双数据解析**：仿真 CSV（单信号/多信号格式）与 Keysight 频谱仪 CSV（多 State）
- **三维度相似度（0~100 分）**：
  - Freq：相对偏差（容差 0.1%）
  - Power：电平（±3 dB 容差，每超 1 dB 扣 8 分）× 0.6 + 形态（波动一致性）× 0.4
  - Time：形态（序列波动一致性）
  - 综合 = 0.4 × Freq + 0.4 × Power + 0.2 × Time（权重可配置）
- **数据扩充**：仿真序列按实测时间网格线性插值重采样对齐（恒定序列零失真），支持逐点 RMSE / 带内覆盖率计算
- **补偿分析**：偏差校正（均值对齐）的标准做法，评分采用不补偿口径，补偿结果仅作补充说明
- **信号属性对比**：modulation / polarization，实测侧由命令行参数手动输入
- **多信号批量**：多组不同频率信号逐对分析 + 汇总（含自造测试数据生成器）
- 输出：中文文本报告 + HTML 图表报告（功率-时间曲线、综合分条形图，浏览器打开即看）

## 使用方法

```
java com.spectrum.similarity.Main [仿真csv] [实测csv] [--modulation 值] [--polarization 值]
```

示例：

```
java com.spectrum.similarity.Main 仿真数据5路.csv 5路信号不同时间.csv --modulation FM --polarization HORIZATION
```

- 实测数据的 modulation / polarization 由参数手动输入（作用于全部实测信号）
- 报告输出到工作区根目录 `output` 文件夹（analysis_report.txt / analysis_report.html）

## 项目结构

```
src\com\spectrum\similarity\
├── Main.java            入口
├── io\SimDataLoader     仿真解析（单/多信号）
├── io\RealDataLoader    实测解析（多 State）
├── io\TestDataGenerator 测试数据生成器（生成多路仿真数据）
├── model\               数据模型（SimSignal / RealSignal 等）
├── analysis\            三维度评分（SimilarityCalculator）
└── report\              文本 / HTML 报告生成
```

## 技术说明

- Java 8+，Eclipse 原生 Java 项目，**无第三方依赖**
- 评分参数（容差、扣分系数、权重）集中在 `SimilarityCalculator`，可配置调整
- 仿真多信号格式：`signal,time,freq,power,module,polarization`（freq 单位 MHz）

作者：leyopang