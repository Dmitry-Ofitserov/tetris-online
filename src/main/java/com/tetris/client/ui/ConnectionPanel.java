package com.tetris.client.ui;

import javax.swing.*;
import java.awt.*;
import com.tetris.client.TetrisClient;
import com.tetris.client.ServerConnector;

public class ConnectionPanel extends JPanel {
    private TetrisClient client;
    private JTextField ipField;
    private JTextField portField;
    private JButton connectButton;

    public ConnectionPanel(TetrisClient client) {
        this.client = client;
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel title = new JLabel("Tetris Online");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        add(new JLabel("Server IP:"), gbc);
        ipField = new JTextField("localhost", 15);
        gbc.gridx = 1;
        add(ipField, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        add(new JLabel("Port:"), gbc);
        portField = new JTextField("8888", 15);
        gbc.gridx = 1;
        add(portField, gbc);

        connectButton = new JButton("Connect");
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        add(connectButton, gbc);

        connectButton.addActionListener(e -> connect());
    }

    private void connect() {
        String ip = ipField.getText().trim();
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid port");
            return;
        }
        connectButton.setEnabled(false);
        connectButton.setText("Connecting...");
        client.getConnector().connect(ip, port, new ServerConnector.ConnectionCallback() {
            @Override
            public void onSuccess() {
                SwingUtilities.invokeLater(() -> {
                    client.showLoginScreen();
                    connectButton.setEnabled(true);
                    connectButton.setText("Connect");
                });
            }
            @Override
            public void onError(String error) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(ConnectionPanel.this, "Connection failed: " + error);
                    connectButton.setEnabled(true);
                    connectButton.setText("Connect");
                });
            }
        });
    }
}