# Quick-Click

> Browser automation record-and-replay toolkit — click to capture, one command to replay.

**Quick-Click** 是一套浏览器自动化「录制-回放」工具。在 Chrome 中点击页面元素即可自动捕获 CSS / XPath 选择器并导出为技能包 JSON，随后通过命令行一键无头回放。无需编写任何选择器代码。

[English](#english) | [中文](#chinese)

---

<a name="english"></a>
## English

### Modules

| Module | Description |
|---|---|
| **QuickClick** | Interactive recorder with Swing GUI. Click any element in Chrome and it auto-captures CSS / XPath, exports as a SkillPackage JSON. |
| **QuickRunner** | Headless replay executor (CLI). Loads a SkillPackage JSON, replays steps in Headless Chrome, generates an Execution Report. |
| **quick-commons** | Shared data model library: `ElementInfo`, `Step`, `SkillPackage`, `ElementAnalyzer`. |

### Key Features

- **One-click capture** — click any element in Chrome during recording; smart CSS/XPath selectors are generated automatically.
- **Priority-based localization** — `ElementAnalyzer` generates selectors in order: `#id` → `[data-*]` → `.class` → tag → nth-child.
- **Headless replay** — `QuickRunner` replays recorded steps in headless Chrome (visible mode optional).
- **Parameterized skills** — support `{{variableName}}` placeholders; resolve at replay time via `--params '{"key":"value"}'`.
- **Retry with fallback** — failed steps are retried (configurable), with CSS selector → XPath fallback.
- **Failure screenshots** — automatic page screenshot on step failure saved to output directory.
- **Anti-bot detection** — Chrome launched with `--disable-blink-features=AutomationControlled` and other stealth flags.
- **Native EXE builds** — package as standalone Windows EXE via `jlink` + `jpackage`.

### Requirements

- JDK 17+
- Maven 3.9+ (auto-downloaded by build scripts if missing)
- Chrome browser + chromedriver (placed in `tools/chromedriver/` or system PATH)

### Quick Start

```bash
# 1. Build all modules
build-all.bat

# 2. Record a skill (launches GUI + Chrome)
QuickClick/target/QuickClick.exe

# 3. Replay a skill (headless)
QuickRunner/target/QuickRunner.exe run skills/my_skill.json

# 4. Replay with parameters and visible browser
QuickRunner/target/QuickRunner.exe run skills/my_skill.json \
  --url https://example.com \
  --visible \
  --timeout 10 \
  --params '{"keyword":"hello"}'
```

### Skill Package Format

```json
{
  "name": "google_search_demo",
  "version": "1.0",
  "startUrl": "https://www.google.com",
  "params": [
    {"name": "keyword", "type": "string", "default": "test"}
  ],
  "steps": [
    {"type": "input",  "selector": "textarea[name='q']",       "value": "{{keyword}}"},
    {"type": "click",  "selector": "input[name='btnK']",       "waitAfter": 2000},
    {"type": "click",  "selector": "#search h3 a",             "waitAfter": 1000}
  ]
}
```

**Step types:** `click`, `input`, `select`, `wait`, `scroll`, `navigate`

### Build Native EXE

```bash
cd QuickClick  && build-exe.bat   # → target/installer/QuickClick/QuickClick.exe
cd QuickRunner && build-exe.bat   # → target/installer/QuickRunner/QuickRunner.exe
```

---

<a name="chinese"></a>
## 中文

### 模块

| 模块 | 说明 |
|---|---|
| **QuickClick** | 交互式录制器（Swing GUI），在 Chrome 中点击元素自动捕获 CSS/XPath 选择器，导出技能包 JSON |
| **QuickRunner** | 无头回放执行器（CLI），加载技能包 JSON，用 Headless Chrome 按步骤回放，输出执行报告 |
| **quick-commons** | 共享数据模型库：`ElementInfo` / `Step` / `SkillPackage` / `ElementAnalyzer` |

### 核心特性

- **一键捕获** — 录制时点击 Chrome 中任意元素，自动生成最优 CSS/XPath 选择器。
- **优先级定位策略** — `ElementAnalyzer` 按 `#id` → `[data-*]` → `.class` → tag → nth-child 顺序生成选择器。
- **无头回放** — `QuickRunner` 使用 Headless Chrome 按步骤回放（可切换可见模式）。
- **参数化技能** — 支持 `{{variableName}}` 占位符，回放时通过 `--params` 注入实际值。
- **失败重试** — 失败步骤自动重试，CSS 选择器失败后自动降级到 XPath。
- **失败截图** — 步骤失败时自动截取页面状态保存为 PNG。
- **反自动化检测** — Chrome 启动时注入 `--disable-blink-features=AutomationControlled` 等反检测标志。
- **打包 EXE** — 通过 `jlink` + `jpackage` 打包为独立 Windows EXE，无需安装 JRE。

### 环境要求

- JDK 17+
- Maven 3.9+（构建脚本会自动下载 Maven）
- Chrome 浏览器 + chromedriver（放到 `tools/chromedriver/` 目录或系统 PATH）

### 快速开始

```bash
# 1. 一键构建全部模块
build-all.bat

# 2. 启动录制器（GUI + Chrome）
QuickClick/target/QuickClick.exe
```

录制流程：
1. 输入目标 URL
2. 点击「开始录制」
3. 在 Chrome 页面中点击任意元素 → 自动捕获选择器
4. 点击「停止录制」
5. 填写技能名，导出 JSON

```bash
# 3. 无头回放
QuickRunner/target/QuickRunner.exe run skills/my_skill.json

# 4. 可见模式 + 自定义参数
QuickRunner/target/QuickRunner.exe run skills/my_skill.json \
  --url https://example.com \
  --visible \
  --timeout 10 \
  --params '{"keyword":"你好"}'
```

### 打包 EXE

```bash
cd QuickClick  && build-exe.bat   # → target/installer/QuickClick/QuickClick.exe
cd QuickRunner && build-exe.bat   # → target/installer/QuickRunner/QuickRunner.exe
```

### 项目结构

```
Quick-Click/
├── QuickClick/              # 录制器（Swing GUI + Selenium）
│   ├── src/main/java/com/quickclick/
│   │   ├── CliMain.java           # 入口
│   │   ├── core/                  # BrowserSession, RecorderEngine
│   │   └── ui/                    # MainWindow, ExportDialog
│   ├── build-exe.bat              # 打包为 EXE
│   └── pom.xml
├── QuickRunner/             # 回放器（picocli CLI + Headless Chrome）
│   ├── src/main/java/com/quickrunner/
│   │   ├── RunnerMain.java        # 入口（picocli）
│   │   ├── core/                  # HeadlessBrowser, PlayerEngine, ElementFinder
│   │   └── util/                  # ScreenshotUtil
│   ├── build-exe.bat
│   └── pom.xml
├── QuickCommons/            # 共享数据模型
│   ├── src/main/java/com/quickclick/
│   │   ├── ElementInfo.java       # 元素信息模型
│   │   ├── Step.java              # 操作步骤模型（含 6 种 StepType）
│   │   ├── SkillPackage.java      # 技能包（序列化/反序列化）
│   │   └── ElementAnalyzer.java   # 选择器生成引擎
│   └── pom.xml
├── skills/                  # 技能包 JSON 示例
├── tools/                   # chromedriver 及工具脚本
├── build-all.bat            # 一键构建脚本
└── README.md
```

---

## License

MIT
