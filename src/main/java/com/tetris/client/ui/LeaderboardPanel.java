package com.tetris.client.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import com.tetris.client.TetrisClient;
import com.tetris.common.messages.LeaderboardResponse.LeaderboardEntry;
import java.util.List;

public class LeaderboardPanel extends JPanel {
    private TetrisClient client;
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton refreshButton;
    private JButton backButton;

    public LeaderboardPanel(TetrisClient client) {
        this.client = client;
        setLayout(new BorderLayout());

        tableModel = new DefaultTableModel(new String[]{"Rank", "Username", "Score", "Date"}, 0);
        table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        refreshButton = new JButton("Refresh");
        backButton = new JButton("Back");
        buttonPanel.add(refreshButton);
        buttonPanel.add(backButton);
        add(buttonPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> refresh());
        backButton.addActionListener(e -> client.showMainMenu());

        refresh();
    }

    public void refresh() {
        client.getConnector().sendLeaderboardRequest();
        Timer timer = new Timer(500, e -> {
            List<LeaderboardEntry> entries = client.getGamePanel().getLeaderboardData();
            if (entries != null) {
                updateTable(entries);
                ((Timer)e.getSource()).stop();
            }
        });
        timer.start();
    }

    private void updateTable(List<LeaderboardEntry> entries) {
        tableModel.setRowCount(0);
        int rank = 1;
        for (LeaderboardEntry entry : entries) {
            tableModel.addRow(new Object[]{rank++, entry.getUsername(), entry.getScore(), entry.getDate()});
        }
    }
}