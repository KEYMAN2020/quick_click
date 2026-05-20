package com.quickclick.ui;

import com.quickclick.commons.SkillPackage;
import com.quickclick.commons.Step;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 导出对话框 —— 设置技能包名称、描述、参数值。
 */
public class ExportDialog extends JDialog {

    private boolean confirmed = false;

    private final JTextField nameField     = new JTextField("my-skill", 30);
    private final JTextArea descArea       = new JTextArea("录制的操作技能", 3, 30);
    private final JTextField startUrlField = new JTextField("", 30);

    // 自动从步骤中提取的变量参数
    private final Map<String, JTextField> paramFields = new LinkedHashMap<>();

    public ExportDialog(JFrame parent, List<Step> steps) {
        super(parent, "导出技能包", true);
        setLayout(new BorderLayout(10, 10));
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // 基本信息
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBorder(BorderFactory.createTitledBorder("基本信息"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(3, 5, 3, 5);

        gbc.gridx = 0; gbc.gridy = 0; infoPanel.add(new JLabel("名称:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1; infoPanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; infoPanel.add(new JLabel("描述:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1;
        descArea.setLineWrap(true);
        infoPanel.add(new JScrollPane(descArea), gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0; infoPanel.add(new JLabel("起始URL:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 1; infoPanel.add(startUrlField, gbc);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(infoPanel, BorderLayout.CENTER);

        // 变量参数（从步骤中提取带 variable 标记的）
        List<Step> varSteps = steps.stream().filter(Step::isVariable).collect(Collectors.toList());
        if (!varSteps.isEmpty()) {
            JPanel paramPanel = new JPanel(new GridBagLayout());
            paramPanel.setBorder(BorderFactory.createTitledBorder("参数默认值"));
            int row = 0;
            for (Step s : varSteps) {
                gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
                paramPanel.add(new JLabel(s.getVariableName() + ":"), gbc);
                JTextField valField = new JTextField(s.getValue() != null ?
                    s.getValue().replace("{{" + s.getVariableName() + "}}", "") : "", 20);
                gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 1;
                paramPanel.add(valField, gbc);
                paramFields.put(s.getVariableName(), valField);
                row++;
            }
            topPanel.add(paramPanel, BorderLayout.SOUTH);
        }

        mainPanel.add(topPanel, BorderLayout.CENTER);

        // 按钮
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton okBtn = new JButton("导出");
        JButton cancelBtn = new JButton("取消");
        btnBar.add(okBtn);
        btnBar.add(cancelBtn);
        mainPanel.add(btnBar, BorderLayout.SOUTH);

        okBtn.addActionListener(e -> { confirmed = true; setVisible(false); });
        cancelBtn.addActionListener(e -> setVisible(false));

        add(mainPanel);
        pack();
        setLocationRelativeTo(parent);

        // 设置默认起始 URL
        if (!steps.isEmpty() && steps.get(0).getElement() != null) {
            startUrlField.setText(steps.get(0).getElement().getPageUrl());
        }
    }

    public boolean isConfirmed() { return confirmed; }
    public String getSkillName() { return nameField.getText().trim(); }
    public String getSkillDescription() { return descArea.getText().trim(); }
    public String getStartUrl() { return startUrlField.getText().trim(); }

    public Map<String, SkillPackage.ParamDef> getParameters() {
        Map<String, SkillPackage.ParamDef> params = new LinkedHashMap<>();
        for (var entry : paramFields.entrySet()) {
            params.put(entry.getKey(),
                new SkillPackage.ParamDef("string", entry.getValue().getText().trim(), ""));
        }
        return params;
    }
}
