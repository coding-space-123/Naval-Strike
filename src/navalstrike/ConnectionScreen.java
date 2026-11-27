
package navalstrike;

import java.awt.*;
import java.awt.event.*;
import java.io.IOException;

public class ConnectionScreen extends Frame implements ActionListener {

    private MainMenu mainMenu;

    private TextField nameField;
    private TextField ipField;

    private Button actionButton;
    private Button backButton;

    private Label statusLabel;

    private boolean isHost;

    private GameServer gameServer;
    private GameClient gameClient;

    public ConnectionScreen(MainMenu mainMenu, boolean isHost) {

        this.mainMenu = mainMenu;
        this.isHost = isHost;

        setTitle("Naval Strike - Connection");
        setSize(450, 350);
        setLayout(new BorderLayout(10, 10));
        setLocationRelativeTo(null);

        Label heading = new Label(
                isHost ? "CREATE NEW GAME" : "JOIN GAME",
                Label.CENTER);

        heading.setFont(new Font("Arial", Font.BOLD, 22));
        add(heading, BorderLayout.NORTH);

        Panel form = new Panel(new GridLayout(0, 1, 8, 8));

        form.add(new Label("Enter Your Player Name:"));

        nameField = new TextField(20);
        form.add(nameField);

        if (!isHost) {
            form.add(new Label("Enter Server IP Address:"));

            ipField = new TextField("localhost", 20);
            form.add(ipField);
        } else {
            form.add(new Label("Your server will use port 5055."));
        }

        actionButton = new Button(
                isHost ? "Start Server" : "Connect to Server");

        actionButton.addActionListener(this);
        form.add(actionButton);

        backButton = new Button("Back");
        backButton.addActionListener(this);
        form.add(backButton);

        add(form, BorderLayout.CENTER);

        statusLabel = new Label("Enter details to continue.", Label.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closeScreen();
            }
        });

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == actionButton) {
            startConnection();
        }

        if (e.getSource() == backButton) {
            closeScreen();
        }
    }

    private void startConnection() {

        String playerName = nameField.getText().trim();

        if (playerName.isEmpty()) {
            statusLabel.setText("Please enter your player name!");
            return;
        }

        String serverIP = "localhost";

        if (!isHost) {
            serverIP = ipField.getText().trim();

            if (serverIP.isEmpty()) {
                statusLabel.setText("Please enter server IP!");
                return;
            }
        }

        final String finalIP = serverIP;

        actionButton.setEnabled(false);
        backButton.setEnabled(false);

        if (isHost) {
            try {
                gameServer = new GameServer();
                gameServer.startServer();

                statusLabel.setText("Server started! Waiting for opponent...");

            } catch (IOException ex) {
                statusLabel.setText("Server Error: " + ex.getMessage());
                actionButton.setEnabled(true);
                backButton.setEnabled(true);
                return;
            }
        } else {
            statusLabel.setText("Connecting to server...");
        }

        gameClient = new GameClient();

        Thread connectionThread = new Thread(() -> {

            try {
                String opponentName = gameClient.connect(finalIP, playerName);

                EventQueue.invokeLater(() -> {

                    statusLabel.setText("Connected! Opponent: " + opponentName);

                    new GameScreen(
                            playerName,
                            opponentName,
                            gameClient,
                            gameClient.getPlayerIndex());

                    dispose();
                });

            } catch (IOException ex) {

                EventQueue.invokeLater(() -> {
                    statusLabel.setText("Connection Failed: " + ex.getMessage());

                    actionButton.setEnabled(true);
                    backButton.setEnabled(true);
                });
            }

        });

        connectionThread.start();
    }

    private void closeScreen() {

        if (gameClient != null) {
            gameClient.closeConnection();
        }

        if (gameServer != null) {
            gameServer.stopServer();
        }

        dispose();
        mainMenu.setVisible(true);
    }
}
