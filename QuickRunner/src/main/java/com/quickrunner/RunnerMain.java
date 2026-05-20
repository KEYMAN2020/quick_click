package com.quickrunner;

import com.quickclick.commons.SkillPackage;
import com.quickrunner.core.PlayerEngine;
import com.quickrunner.model.ExecutionReport;
import com.quickrunner.util.ScreenshotUtil;
import picocli.CommandLine;
import picocli.CommandLine.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;

/**
 * QuickRunner CLI 入口
 * 用法: quickrunner run <技能名或路径> [选项]
 *
 * 技能查找顺序：
 *   1. 如果给的是完整路径 → 直接用
 *   2. 否则在 --skills-dir 目录下查找 <名字>.json
 *   3. 自动补 .json 后缀
 */
@Command(name = "quickrunner", description = "无头自动化执行器",
    version = "1.1.0", mixinStandardHelpOptions = true,
    subcommands = { RunnerMain.RunCommand.class })
public class RunnerMain implements Callable<Integer> {
    @Override public Integer call() {
        System.out.println("QuickRunner v1.0 | quickrunner run <技能名> [选项]");
        return 0;
    }

    @Command(name = "run", description = "执行技能包")
    static class RunCommand implements Callable<Integer> {
        @Parameters(index = "0", description = "技能包文件名（不含 .json）或完整路径")
        private String skillName;
        @Option(names = "--url") private String url;
        @Option(names = "--params") private String paramsJson;
        @Option(names = "--visible") private boolean visible;
        @Option(names = {"-o", "--output"}) private Path outputDir = Path.of("./output");
        @Option(names = "--timeout") private long timeout = 30000;
        @Option(names = "--retry") private int retry = 3;
        @Option(names = {"-d", "--skills-dir"}, defaultValue = "./skills",
                description = "技能包目录（默认 ./skills）")
        private Path skillsDir = Path.of("./skills");

        /** 把用戶输入的名字解析为实际文件路径。 */
        private Path resolveSkillFile() {
            Path input = Path.of(skillName);
            // 1. 已经是存在的文件 → 直接返回
            if (Files.isRegularFile(input)) return input;
            // 2. 在 skillsDir 下找 <name>.json
            Path inDir = skillsDir.resolve(skillName.endsWith(".json") ? skillName : skillName + ".json");
            if (Files.isRegularFile(inDir)) return inDir;
            // 3. 兜底：返回原路径让后续报友好错误
            return input;
        }

        @Override
        public Integer call() {
            Path skillFile = resolveSkillFile();
            if (!Files.exists(skillFile)) {
                System.err.println("[ERROR] 找不到技能包: " + skillName);
                System.err.println("  查找路径: " + skillsDir.toAbsolutePath());
                System.err.println("  提示: 用 -d 指定技能包目录，或传入完整路径");
                return 1;
            }
            SkillPackage pkg;
            try { pkg = SkillPackage.loadFromFile(skillFile);
                System.out.println("[OK] 加载: " + pkg.getName() + " (" + pkg.getSteps().size() + " 步)");
            } catch (Exception e) { System.err.println("[ERROR] " + e.getMessage()); return 1; }

            Map<String, String> params = new HashMap<>();
            if (paramsJson != null && !paramsJson.isBlank()) {
                try {
                    @SuppressWarnings("unchecked")
                    var raw = new com.fasterxml.jackson.databind.ObjectMapper().readValue(paramsJson, Map.class);
                    raw.forEach((k, v) -> params.put(k.toString(), v != null ? v.toString() : ""));
                } catch (Exception e) { System.err.println("[ERROR] 参数解析: " + e.getMessage()); return 1; }
            }
            if (pkg.getParameters() != null) pkg.getParameters().forEach((n, d) -> {
                if (!params.containsKey(n) && d.getDefaultValue() != null) params.put(n, d.getDefaultValue());
            });

            String targetUrl = url != null && !url.isBlank() ? url : pkg.getStartUrl();
            System.out.println("[INFO] URL: " + targetUrl);
            System.out.println("[INFO] 模式: " + (visible ? "有头" : "无头"));

            try {
                Files.createDirectories(outputDir);
                PlayerEngine engine = new PlayerEngine(!visible, timeout, retry, outputDir);
                ExecutionReport report = engine.execute(pkg, targetUrl, params);

                System.out.println("\n========= 执行报告 =========");
                System.out.println("  技能包: " + report.getSkillName());
                System.out.println("  状态:   " + (report.isSuccess() ? "成功" : "失败"));
                System.out.println("  步骤:   " + (report.getTotalSteps() - report.getFailedSteps())
                    + "/" + report.getTotalSteps() + " 成功");
                System.out.println("  耗时:   " + report.getTotalDurationMs() + "ms");
                for (var sr : report.getStepResults()) {
                    System.out.printf("  [%s] 步骤%d %s (%dms)\n",
                        sr.isSuccess() ? "OK" : "FAIL", sr.getStepIndex(), sr.getStepType(), sr.getDurationMs());
                    if (sr.getError() != null) System.out.println("        Error: " + sr.getError());
                }
                System.out.println("=============================");

                Path reportFile = outputDir.resolve("report_" + pkg.getName() + ".json");
                Files.writeString(reportFile, report.toJson());
                System.out.println("[OK] 报告: " + reportFile.toAbsolutePath());

                return report.isSuccess() ? 0 : 1;
            } catch (Exception e) {
                System.err.println("[FATAL] " + e.getMessage());
                e.printStackTrace();
                return 1;
            }
        }
    }

    public static void main(String[] args) {
        System.exit(new CommandLine(new RunnerMain()).execute(args));
    }
}
