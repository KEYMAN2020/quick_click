package com.quickclick.ui;

import com.quickclick.commons.ElementInfo;
import com.quickclick.commons.SkillPackage;
import com.quickclick.commons.Step;
import com.quickclick.core.BrowserSession;
import com.quickclick.core.RecorderEngine;
import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * QuickClick 主控制面板 —— 自管理 BrowserSession + RecorderEngine
 */
public class MainWindow extends JFrame {

    private final BrowserSession browser;
    private final RecorderEngine engine;
    private final List<Step> steps = new ArrayList<>();

    private JButton startBtn, stopBtn, copyCssBtn, copyXPathBtn, copyAllBtn;
    private JButton delBtn, addWaitBtn, exportBtn, clearBtn;
    private JLabel statusLbl, urlLbl;
    private JTextArea infoArea;
    private DefaultListModel<String> stepModel;
    private JList<String> stepList;
    private JTextField nameField;
    private volatile ElementInfo lastInfo;
    private volatile boolean launched;

    /** 构造器：由 CliMain 传入已启动的 BrowserSession 和 RecorderEngine。 */
    public MainWindow(BrowserSession browser, RecorderEngine engine) {
        this.browser = browser;
        this.engine = engine;
        this.launched = true;
        setTitle("QuickClick - Web 元素录制器");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(520, 720);
        setLocationRelativeTo(null);
        initUI();
        bind();
        SwingUtilities.invokeLater(() -> {
            try {
                urlLbl.setText("URL: " + browser.getDriver().getCurrentUrl());
            } catch (Exception ignored) {}
            statusLbl.setText("状态: 就绪");
        });
    }

    public MainWindow() {
        // 无参构造器：自行创建 BrowserSession 和 RecorderEngine
        this.browser = new BrowserSession();
        this.engine = new RecorderEngine(browser.getDriver());
        this.launched = false;
        setTitle("QuickClick - Web 元素录制器");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(520, 720);
        setLocationRelativeTo(null);
        initUI();
        bind();
        // 后台启动 Chrome
        new Thread(() -> {
            try {
                browser.start();
                browser.getDriver().get("about:blank");
                launched = true;
                SwingUtilities.invokeLater(() -> {
                    urlLbl.setText("URL: about:blank");
                    statusLbl.setText("状态: 就绪");
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this,
                        "启动 Chrome 失败。\n请确认已安装 Chrome 浏览器。\n\n" + e.getMessage(),
                        "启动失败", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout(8, 8));
        main.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(3, 3, 3, 3);

        // 顶部
        JPanel top = new JPanel(new GridBagLayout());
        startBtn = new JButton("开始录制");
        stopBtn = new JButton("停止");
        stopBtn.setEnabled(false);
        statusLbl = new JLabel("状态: 正在启动浏览器...", SwingConstants.CENTER);
        statusLbl.setFont(statusLbl.getFont().deriveFont(Font.BOLD));
        urlLbl = new JLabel("URL: ...");
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; top.add(statusLbl, g);
        g.gridy = 1; top.add(urlLbl, g);
        g.gridy = 2; g.gridwidth = 1; top.add(startBtn, g); g.gridx = 1; top.add(stopBtn, g);
        main.add(top, BorderLayout.NORTH);

        // 元素信息
        JPanel infoPan = new JPanel(new BorderLayout(5, 5));
        infoPan.setBorder(BorderFactory.createTitledBorder("最新捕获的元素"));
        infoArea = new JTextArea(8, 40);
        infoArea.setEditable(false);
        infoArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        infoArea.setText("等待浏览器启动...");
        JPanel ibtns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        copyCssBtn = new JButton("复制CSS"); copyXPathBtn = new JButton("复制XPath"); copyAllBtn = new JButton("复制全部");
        ibtns.add(copyCssBtn); ibtns.add(copyXPathBtn); ibtns.add(copyAllBtn);
        infoPan.add(new JScrollPane(infoArea), BorderLayout.CENTER);
        infoPan.add(ibtns, BorderLayout.SOUTH);

        // 步骤列表
        JPanel stepPan = new JPanel(new BorderLayout(5, 5));
        stepPan.setBorder(BorderFactory.createTitledBorder("录制步骤"));
        stepModel = new DefaultListModel<>();
        stepList = new JList<>(stepModel);
        stepList.setFont(new Font("Consolas", Font.PLAIN, 12));
        JPanel sbtns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        delBtn = new JButton("删除"); addWaitBtn = new JButton("+ 等待");
        sbtns.add(delBtn); sbtns.add(addWaitBtn);
        stepPan.add(new JScrollPane(stepList), BorderLayout.CENTER);
        stepPan.add(sbtns, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, infoPan, stepPan);
        split.setDividerLocation(200); split.setResizeWeight(0.4);
        main.add(split, BorderLayout.CENTER);

        // 底部导出
        JPanel bot = new JPanel(new GridBagLayout());
        bot.setBorder(BorderFactory.createTitledBorder("导出"));
        g = new GridBagConstraints(); g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(3, 3, 3, 3);
        g.gridx = 0; g.gridy = 0; bot.add(new JLabel("技能名:"), g);
        g.gridx = 1; g.weightx = 1.0; nameField = new JTextField("my_skill"); bot.add(nameField, g);
        g.gridx = 0; g.gridy = 1; g.gridwidth = 2; exportBtn = new JButton("导出技能包 JSON"); bot.add(exportBtn, g);
        g.gridy = 2; clearBtn = new JButton("清空全部"); bot.add(clearBtn, g);
        main.add(bot, BorderLayout.SOUTH);

        setContentPane(main);
    }

    private void bind() {
        startBtn.addActionListener(e -> {
            if (!launched) { JOptionPane.showMessageDialog(this, "浏览器尚未启动"); return; }
            engine.startRecording(info -> SwingUtilities.invokeLater(() -> onCapture(info)));
            startBtn.setEnabled(false); stopBtn.setEnabled(true);
            statusLbl.setText("状态: ● 录制中"); statusLbl.setForeground(new Color(200, 50, 50));
            new Thread(() -> {
                while (engine.isRecording()) {
                    try { urlLbl.setText("URL: " + browser.getDriver().getCurrentUrl()); } catch (Exception ignored) {}
                    try { Thread.sleep(500); } catch (InterruptedException ex) { break; }
                }
            }).start();
        });
        stopBtn.addActionListener(e -> {
            engine.stopRecording(); startBtn.setEnabled(true); stopBtn.setEnabled(false);
            statusLbl.setText("状态: 已停止"); statusLbl.setForeground(Color.BLACK);
        });
        copyCssBtn.addActionListener(e -> copy("css"));
        copyXPathBtn.addActionListener(e -> copy("xpath"));
        copyAllBtn.addActionListener(e -> copy("all"));
        delBtn.addActionListener(e -> delStep());
        addWaitBtn.addActionListener(e -> addWait());
        clearBtn.addActionListener(e -> { steps.clear(); stepModel.clear(); infoArea.setText("点击浏览器页面中的任意元素..."); });
        exportBtn.addActionListener(e -> export());

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) {
                engine.stopRecording(); browser.close();
            }
        });
    }

    private void onCapture(ElementInfo info) {
        lastInfo = info;
        showInfo(info);
        Step s = new Step();
        s.setIndex(steps.size() + 1);
        s.setType(Step.StepType.click);
        s.setSelector(info.getCssSelector());
        s.setXpath(info.getXpath());
        s.setElement(info);
        s.setDescription("点击 " + info.toShortString());
        steps.add(s);
        stepModel.addElement(fmt(s));
        stepList.ensureIndexIsVisible(stepModel.size() - 1);
    }

    private void showInfo(ElementInfo info) {
        StringBuilder sb = new StringBuilder();
        sb.append("══════════════════════════════════\n");
        sb.append(String.format("  标签:   %s\n", info.getTagName()));
        if (info.getElementId() != null && !info.getElementId().isBlank())
            sb.append(String.format("  ID:     %s\n", info.getElementId()));
        if (info.getClassName() != null && !info.getClassName().isBlank())
            sb.append(String.format("  Class:  %s\n", info.getClassName()));
        sb.append(String.format("  CSS:    %s\n", info.getCssSelector()));
        sb.append(String.format("  XPath:  %s\n", info.getXpath()));
        if (info.getText() != null && !info.getText().isBlank())
            sb.append(String.format("  文本:   \"%s\"\n", info.getText().trim()));
        if (info.getAttributes() != null) {
            for (String k : new String[]{"name", "type", "href", "data-testid", "aria-label", "title", "role", "value"}) {
                String v = info.getAttributes().get(k);
                if (v != null && !v.isBlank()) sb.append(String.format("  @%s:  %s\n", k, v));
            }
        }
        sb.append("══════════════════════════════════");
        infoArea.setText(sb.toString()); infoArea.setCaretPosition(0);
    }

    private String fmt(Step s) {
        return String.format("[%d] %s - %s", s.getIndex(), s.getType(),
            s.getDescription() != null ? s.getDescription() : "");
    }

    private void copy(String w) {
        if (lastInfo == null) return;
        String t = w.equals("css") ? lastInfo.getCssSelector() : w.equals("xpath") ? lastInfo.getXpath() : infoArea.getText();
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(t), null);
    }

    private void delStep() {
        int i = stepList.getSelectedIndex(); if (i < 0) return;
        steps.remove(i); stepModel.remove(i);
        for (int j = 0; j < steps.size(); j++) { steps.get(j).setIndex(j + 1); stepModel.set(j, fmt(steps.get(j))); }
    }

    private void addWait() {
        String in = JOptionPane.showInputDialog(this, "等待时长(ms):", "2000");
        if (in != null && !in.isBlank()) {
            try {
                Step s = new Step(); s.setType(Step.StepType.wait);
                s.setIndex(steps.size() + 1); s.setDuration(Long.parseLong(in.trim()));
                s.setDescription("等待 " + in + "ms");
                steps.add(s); stepModel.addElement(fmt(s));
            } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "无效数字"); }
        }
    }

    private void export() {
        String name = nameField.getText().trim();
        if (name.isBlank()) { JOptionPane.showMessageDialog(this, "请输入技能名"); return; }
        SkillPackage pkg = new SkillPackage();
        pkg.setName(name); pkg.setDescription("QuickClick 录制的技能包");
        try { pkg.setStartUrl(browser.getDriver().getCurrentUrl()); } catch (Exception ignored) {}
        pkg.setSteps(new ArrayList<>(steps));
        for (Step s : steps) {
            if (s.isVariable() && s.getValue() != null) {
                int sx = s.getValue().indexOf("{{"), ex = s.getValue().indexOf("}}");
                if (sx >= 0 && ex > sx) pkg.getParameters().put(s.getValue().substring(sx + 2, ex).trim(),
                    new SkillPackage.ParamDef("string", "", ""));
            }
        }
        // 导出到 skills/ 目录（优先 exe/jar 同目录，兜底当前目录）
        Path dir = Path.of("skills");
        try {
            var url = MainWindow.class.getProtectionDomain().getCodeSource().getLocation();
            if (url != null) {
                Path jarParent = Path.of(url.toURI()).getParent();
                if (jarParent != null) dir = jarParent.resolve("skills");
            }
        } catch (Exception ignored) {}
        try { Files.createDirectories(dir); } catch (IOException ignored) {}
        JFileChooser fc = new JFileChooser(dir.toFile());
        fc.setSelectedFile(dir.resolve(name + ".json").toFile());
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try { pkg.saveToFile(fc.getSelectedFile().toPath());
                JOptionPane.showMessageDialog(this, "已导出: " + fc.getSelectedFile());
            } catch (IOException ex) { JOptionPane.showMessageDialog(this, "导出失败: " + ex.getMessage()); }
        }
    }
}
