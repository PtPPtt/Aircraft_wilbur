package edu.hitsz.application;

import edu.hitsz.ranking.ScoreRecord;
import edu.hitsz.ranking.ScoreService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class EndMenu {
    private JPanel MainPanel;
    private JPanel ButtonPanel;
    private JPanel TopPanel;
    private JScrollPane tableScrollPanel;
    private JTable scoreTable;
    private JLabel scoreLabel;
    private JButton saveButton;
    private JButton deleteButton;
    private JLabel difficultyLabel;
    private JLabel difficultyShowLabel;

    private ScoreService scoreService;
    private int score;

    public EndMenu(ScoreService scoreService, int score, int difficultyChoose) {
        this.scoreService = scoreService;
        this.score = score;

        // 设置UI样式
        setupUIStyles();

        scoreTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // 设置表格样式
        setupTableStyle();

        setDifficulty(difficultyChoose);
        updateTable();

        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String playerName = (String) JOptionPane.showInputDialog(
                        MainPanel,
                        "请输入您的玩家名称:",
                        "保存分数",
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        null,
                        "Player"
                );
                if(playerName == null) {
                    playerName = "default";
                }
                scoreService.saveScore(playerName, score);
                updateTable();
            }
        });
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int row = scoreTable.getSelectedRow();
                System.out.println(row);
                int result = JOptionPane.showConfirmDialog(deleteButton, "是否确定删除该记录？");
                if (JOptionPane.YES_OPTION == result && row != -1) {
                    // 注意：这里需要根据表格中的排名序号找到对应的记录ID
                    Object rankValue = scoreTable.getValueAt(row, 0);
                    if (rankValue instanceof Integer) {
                        int rank = (Integer) rankValue;
                        // 假设排名从1开始，需要转换为0开始的索引
                        scoreService.deleteByIndex(rank - 1);
                        updateTable();
                    }
                }
            }
        });
    }

    /**
     * 设置UI样式
     */
    private void setupUIStyles() {
        // 设置主面板样式
        MainPanel.setBackground(new Color(245, 248, 250));
        MainPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

        // 设置顶部面板样式
        TopPanel.setBackground(new Color(245, 248, 250));
        TopPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        // 设置按钮面板样式
        ButtonPanel.setBackground(new Color(245, 248, 250));
        ButtonPanel.setBorder(new EmptyBorder(20, 0, 0, 0));

        // 设置标签样式
        setupLabelStyle(scoreLabel, "最终得分: " + score, 24, new Color(44, 62, 80));
        setupLabelStyle(difficultyLabel, "游戏难度:", 16, new Color(52, 73, 94));
        setupLabelStyle(difficultyShowLabel, "", 18, new Color(231, 76, 60));

        // 设置按钮样式
        setupButtonStyle(saveButton, new Color(46, 204, 113), new Color(39, 174, 96), "保存分数");
        setupButtonStyle(deleteButton, new Color(231, 76, 60), new Color(192, 57, 43), "删除记录");

        // 设置滚动面板样式
        tableScrollPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(2, 2, 2, 2)
        ));
        tableScrollPanel.getViewport().setBackground(Color.WHITE);
    }

    /**
     * 设置标签样式
     */
    private void setupLabelStyle(JLabel label, String text, int fontSize, Color color) {
        if (text != null && !text.isEmpty()) {
            label.setText(text);
        }
        label.setFont(new Font("Microsoft YaHei", Font.BOLD, fontSize));
        label.setForeground(color);
        label.setHorizontalAlignment(SwingConstants.CENTER);
    }

    /**
     * 设置按钮样式
     */
    private void setupButtonStyle(JButton button, Color bgColor, Color hoverColor, String text) {
        if (text != null) {
            button.setText(text);
        }

        button.setFont(new Font("Microsoft YaHei", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 1),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        button.setOpaque(true);

        // 添加鼠标悬停效果
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor);
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(hoverColor.darker(), 1),
                        BorderFactory.createEmptyBorder(10, 20, 10, 20)
                ));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(bgColor.darker(), 1),
                        BorderFactory.createEmptyBorder(10, 20, 10, 20)
                ));
            }
        });
    }

    /**
     * 设置表格样式
     */
    private void setupTableStyle() {
        // 设置表格字体
        scoreTable.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
        scoreTable.setRowHeight(30);
        scoreTable.setShowGrid(true);
        scoreTable.setGridColor(new Color(220, 220, 220));
        scoreTable.setSelectionBackground(new Color(52, 152, 219));
        scoreTable.setSelectionForeground(Color.WHITE);

        // 设置表头样式
        JTableHeader tableHeader = scoreTable.getTableHeader();
        tableHeader.setFont(new Font("Microsoft YaHei", Font.BOLD, 14));
        tableHeader.setBackground(new Color(52, 73, 94));
        tableHeader.setForeground(Color.WHITE);
        tableHeader.setReorderingAllowed(false);

        // 设置表格渲染器
        scoreTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                // 设置默认文字颜色为深色，确保可读性
                c.setForeground(new Color(60, 60, 60));

                // 设置行交替颜色
                if (!isSelected) {
                    if (row % 2 == 0) {
                        c.setBackground(Color.WHITE);
                    } else {
                        c.setBackground(new Color(248, 248, 248));
                    }
                }

                // 设置居中对齐
                ((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);

                // 为排名前三的行添加特殊样式
                if (row < 3) {
                    // 确保前三名的文字颜色与背景有足够对比度
                    c.setForeground(Color.WHITE);
                    switch(row) {
                        case 0: // 第一名
                            c.setBackground(new Color(255, 193, 7)); // 更亮的金色
                            break;
                        case 1: // 第二名
                            c.setBackground(new Color(158, 158, 158)); // 更亮的银色
                            break;
                        case 2: // 第三名
                            c.setBackground(new Color(205, 127, 50)); // 铜色
                            break;
                    }
                }

                return c;
            }
        });
    }

    public void updateTable() {
        List<ScoreRecord> data = scoreService.getTopN(10);
        // 重新加上排名列
        String[] columnNames = {"排名", "玩家名称", "得分", "记录时间"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // 添加排名序号逻辑
        int rank = 1;
        for (ScoreRecord record : data) {
            String formattedTime = record.getRecordTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            Object[] rowData = {
                    rank++, // 使用自增的排名序号
                    record.getPlayerName(),
                    record.getScore(),
                    formattedTime
            };
            tableModel.addRow(rowData);
        }

        scoreTable.setModel(tableModel);

        // 调整列宽
        scoreTable.getColumnModel().getColumn(0).setPreferredWidth(60);  // 排名
        scoreTable.getColumnModel().getColumn(1).setPreferredWidth(120); // 玩家名称
        scoreTable.getColumnModel().getColumn(2).setPreferredWidth(80);  // 得分
        scoreTable.getColumnModel().getColumn(3).setPreferredWidth(150); // 记录时间

        tableScrollPanel.setViewportView(scoreTable);
    }

    public JPanel getMainPanel() {
        return MainPanel;
    }

    public void setDifficulty(int difficulty) {
        String difficultyText;
        Color difficultyColor;

        switch(difficulty){
            case 0:
                difficultyText = "简单模式";
                difficultyColor = new Color(46, 204, 113);
                break;
            case 1:
                difficultyText = "普通模式";
                difficultyColor = new Color(52, 152, 219);
                break;
            case 2:
                difficultyText = "困难模式";
                difficultyColor = new Color(231, 76, 60);
                break;
            default:
                difficultyText = "未知模式";
                difficultyColor = new Color(149, 165, 166);
                break;
        }
        difficultyShowLabel.setText(difficultyText);
        difficultyShowLabel.setForeground(difficultyColor);
    }
}