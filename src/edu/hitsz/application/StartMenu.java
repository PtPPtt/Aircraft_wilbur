package edu.hitsz.application;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class StartMenu {
    private JPanel mainPanel;
    private JButton hardButton;
    private JButton easyButton;
    private JButton normalButton;
    private JComboBox MusicComboBox;

    private boolean ifSound = true;

    public StartMenu() {
        // 在构造函数中只添加样式优化，不改变Swing UI Designer生成的结构
        setupUIStyles();

        hardButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                AbstractGame game = new GameHard(ifSound);
                Main.cardPanel.add(game);
                Main.cardLayout.last(Main.cardPanel);
                game.action();
            }
        });
        normalButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                AbstractGame game = new GameNormal(ifSound);
                Main.cardPanel.add(game);
                Main.cardLayout.last(Main.cardPanel);
                game.action();
            }
        });
        easyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                AbstractGame game = new GameEasy(ifSound);
                Main.cardPanel.add(game);
                Main.cardLayout.last(Main.cardPanel);
                game.action();
            }
        });

        MusicComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selectedSound = (String) MusicComboBox.getSelectedItem();
                if ("开启音效".equals(selectedSound)) {
                    ifSound = true;
                    System.out.println("音效已开启");
                } else if ("关闭音效".equals(selectedSound)) {
                    ifSound = false;
                    System.out.println("音效已关闭");
                }
            }
        });
    }

    /**
     * 设置UI样式 - 只进行外观美化，不改变组件结构
     */
    private void setupUIStyles() {
        // 设置主面板样式
        mainPanel.setBackground(new Color(245, 248, 250)); // 浅灰蓝色背景
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50)); // 增加内边距

        // 设置按钮样式
        setupButtonStyle(easyButton, new Color(46, 204, 113), new Color(39, 174, 96), "简单模式");
        setupButtonStyle(normalButton, new Color(52, 152, 219), new Color(41, 128, 185), "普通模式");
        setupButtonStyle(hardButton, new Color(155, 89, 182), new Color(142, 68, 173), "困难模式");

        // 设置下拉框样式
        setupComboBoxStyle();
    }

    /**
     * 设置按钮样式
     */
    private void setupButtonStyle(JButton button, Color bgColor, Color hoverColor, String text) {
        // 保存原有文本，如果传入了新文本则使用新文本
        if (text != null) {
            button.setText(text);
        }

        button.setFont(new Font("Microsoft YaHei", Font.BOLD, 16));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 2),
                BorderFactory.createEmptyBorder(12, 25, 12, 25)
        ));
        button.setOpaque(true);

        // 添加鼠标悬停效果
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor);
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(hoverColor.darker(), 2),
                        BorderFactory.createEmptyBorder(12, 25, 12, 25)
                ));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(bgColor.darker(), 2),
                        BorderFactory.createEmptyBorder(12, 25, 12, 25)
                ));
            }
        });
    }

    /**
     * 设置下拉框样式
     */
    private void setupComboBoxStyle() {
        MusicComboBox.setFont(new Font("Microsoft YaHei", Font.PLAIN, 14));
        MusicComboBox.setBackground(Color.WHITE);
        MusicComboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        // 设置下拉框渲染器
        MusicComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                if (isSelected) {
                    label.setBackground(new Color(240, 240, 240));
                }
                return label;
            }
        });
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }
}