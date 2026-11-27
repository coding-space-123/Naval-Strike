
package navalstrike;

import java.awt.*;
import java.awt.event.*;

public class GameScreen extends Frame {

    private GameBoard myBoard;
    private GameBoard enemyBoard;

    private Choice shipChoice;
    private Choice directionChoice;

    private TextField rowField;
    private TextField colField;

    private Label statusLabel;

    // Score variables
    private int myScore = 0;
    private int opponentScore = 0;

    private Label scoreLabel;

    private GameClient gameClient;
    private int playerIndex;

    private boolean localReady = false;
    private boolean opponentReady = false;
    private boolean gameStarted = false;
    private boolean myTurn = false;
    private int myShipHits = 0;

    private boolean[][] firedShots = new boolean[10][10];

    private boolean[] placedShips = new boolean[5];

    private String[] shipNames = {
            "Carrier (5)",
            "Battleship (4)",
            "Cruiser (3)",
            "Submarine (3)",
            "Destroyer (2)"
    };

    private int[] shipSizes = { 5, 4, 3, 3, 2 };

    public GameScreen(String playerName, String opponentName,
            GameClient gameClient, int playerIndex) {

        this.gameClient = gameClient;
        this.playerIndex = playerIndex;

        setTitle("Naval Strike - Battleship");
        setSize(1000, 700);
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(20, 40, 65));

        Label heading = new Label(
                "NAVAL STRIKE - BATTLESHIP",
                Label.CENTER);

        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setForeground(Color.WHITE);

        Panel topPanel = new Panel(new GridLayout(2, 1));
        topPanel.setBackground(new Color(20, 40, 65));

        topPanel.add(heading);

        scoreLabel = new Label(
                "YOUR SCORE: 0     |     OPPONENT SCORE: 0",
                Label.CENTER);

        scoreLabel.setFont(new Font("Arial", Font.BOLD, 18));
        scoreLabel.setForeground(Color.YELLOW);
        scoreLabel.setBackground(new Color(20, 40, 65));

        topPanel.add(scoreLabel);

        add(topPanel, BorderLayout.NORTH);

        Panel boards = new Panel(new GridLayout(1, 2, 20, 10));

        // My Board
        Panel myPanel = new Panel(new BorderLayout());
        myPanel.setBackground(new Color(25, 55, 85));
        Label myLabel = new Label(
                playerName + " - YOUR BOARD",
                Label.CENTER);

        myLabel.setFont(new Font("Arial", Font.BOLD, 20));
        myLabel.setForeground(Color.WHITE);
        myLabel.setBackground(new Color(25, 55, 85));

        myLabel.setFont(new Font("Arial", Font.BOLD, 16));

        myBoard = new GameBoard();

        myPanel.add(myLabel, BorderLayout.NORTH);
        myPanel.add(myBoard, BorderLayout.CENTER);

        // Enemy Board
        Panel enemyPanel = new Panel(new BorderLayout());
        enemyPanel.setBackground(new Color(25, 55, 85));
        Label enemyLabel = new Label(
                opponentName + " - ENEMY BOARD",
                Label.CENTER);

        enemyLabel.setFont(new Font("Arial", Font.BOLD, 20));
        enemyLabel.setForeground(Color.WHITE);
        enemyLabel.setBackground(new Color(25, 55, 85));

        enemyLabel.setFont(new Font("Arial", Font.BOLD, 16));

        enemyBoard = new GameBoard();

        enemyBoard.setCellClickListener((row, col) -> {
            attackCell(row, col);
        });

        enemyPanel.add(enemyLabel, BorderLayout.NORTH);
        enemyPanel.add(enemyBoard, BorderLayout.CENTER);

        boards.add(myPanel);
        boards.add(enemyPanel);

        add(boards, BorderLayout.CENTER);

        // Ship Placement Controls
        Panel controls = new Panel(new GridLayout(0, 2, 8, 8));
        controls.setBackground(new Color(25, 55, 85));

        // Select Ship Label
        Label shipLabel = new Label("Select Ship:");
        shipLabel.setForeground(Color.WHITE);
        shipLabel.setBackground(new Color(25, 55, 85));
        controls.add(shipLabel);

        shipChoice = new Choice();
        shipChoice.setBackground(Color.WHITE);
        shipChoice.setForeground(Color.BLACK);

        for (String ship : shipNames) {
            shipChoice.add(ship);
        }

        controls.add(shipChoice);

        // Direction Label
        Label directionLabel = new Label("Direction:");
        directionLabel.setForeground(Color.WHITE);
        directionLabel.setBackground(new Color(25, 55, 85));
        controls.add(directionLabel);

        directionChoice = new Choice();
        directionChoice.add("Horizontal");
        directionChoice.add("Vertical");
        directionChoice.setBackground(Color.WHITE);
        directionChoice.setForeground(Color.BLACK);

        controls.add(directionChoice);

        // Row Label
        Label rowLabel = new Label("Starting Row (0-9):");
        rowLabel.setForeground(Color.WHITE);
        rowLabel.setBackground(new Color(25, 55, 85));
        controls.add(rowLabel);

        rowField = new TextField("0");
        rowField.setBackground(Color.WHITE);
        rowField.setForeground(Color.BLACK);
        controls.add(rowField);

        // Column Label
        Label columnLabel = new Label("Starting Column (0-9):");
        columnLabel.setForeground(Color.WHITE);
        columnLabel.setBackground(new Color(25, 55, 85));
        controls.add(columnLabel);

        colField = new TextField("0");
        colField.setBackground(Color.WHITE);
        colField.setForeground(Color.BLACK);
        controls.add(colField);
        // place ship button
        Canvas placeButton = new Canvas() {

            {
                setPreferredSize(new Dimension(100, 35));

                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        placeSelectedShip();
                    }
                });
            }

            @Override
            public void paint(Graphics g) {

                g.setColor(Color.WHITE);
                g.fillRect(0, 0, getWidth(), getHeight());

                g.setColor(new Color(25, 55, 85));
                g.setFont(new Font("Arial", Font.BOLD, 16));

                String text = "PLACE SHIP";

                FontMetrics fm = g.getFontMetrics();

                int x = (getWidth() - fm.stringWidth(text)) / 2;
                int y = (getHeight() - fm.getHeight()) / 2
                        + fm.getAscent();

                g.drawString(text, x, y);
            }
        };

        controls.add(placeButton);

        // Status Label
        statusLabel = new Label(
                "Select a ship and enter its position.",
                Label.CENTER);
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setBackground(new Color(25, 55, 85));
        controls.add(statusLabel);

        add(controls, BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                gameClient.closeConnection();
                dispose();
            }
        });

        setLocationRelativeTo(null);
        setVisible(true);

        startMessageListener();
    }

    // Receive messages from server
    private void startMessageListener() {

        Thread messageThread = new Thread(() -> {

            try {

                while (true) {

                    String message = gameClient.receiveMessage();

                    EventQueue.invokeLater(() -> {

                        String[] parts = message.split("\\|");

                        // Opponent is ready
                        if (message.equals("READY")) {

                            opponentReady = true;

                            if (localReady) {
                                startGame();
                            } else {
                                statusLabel.setText(
                                        "Opponent is ready. Place your ships!");
                            }
                        }

                        // Opponent attacks our board
                        else if (parts.length == 3 &&
                                parts[0].equals("ATTACK")) {

                            try {

                                int row = Integer.parseInt(parts[1]);
                                int col = Integer.parseInt(parts[2]);

                                if (row < 0 || row > 9 ||
                                        col < 0 || col > 9 ||
                                        !gameStarted ||
                                        myBoard.isAlreadyAttacked(row, col)) {

                                    statusLabel.setText(
                                            "Invalid or repeated attack received!");
                                    return;
                                }

                                myBoard.markAttacked(row, col);

                                boolean hit = myBoard.isShipAt(row, col);

                                if (hit) {
                                    myShipHits++;
                                    opponentScore += 1;
                                    updateScoreDisplay();
                                }
                                if (hit) {
                                    myBoard.setCell(row, col, "X");
                                    myBoard.setCellColor(row, col, Color.RED);
                                } else {
                                    myBoard.setCell(row, col, "O");
                                    myBoard.setCellColor(row, col, Color.WHITE);
                                }

                                String result = hit ? "HIT" : "MISS";

                                gameClient.sendMessage(
                                        "RESULT|" + row + "|" + col + "|" + result);

                                if (myShipHits == 17) {

                                    gameClient.sendMessage("GAME_OVER|WIN");

                                    gameStarted = false;
                                    myTurn = false;

                                    statusLabel.setText("Game Over! You Lost!");

                                } else {

                                    myTurn = true;

                                    statusLabel.setText(
                                            "YOUR TURN! Opponent attacked: " + result);
                                }

                            } catch (Exception ex) {

                                statusLabel.setText(
                                        "Error processing opponent's attack!");
                            }
                        }

                        // Receive attack result
                        else if (parts.length == 4 &&
                                parts[0].equals("RESULT")) {

                            try {

                                int row = Integer.parseInt(parts[1]);
                                int col = Integer.parseInt(parts[2]);

                                if (row < 0 || row > 9 ||
                                        col < 0 || col > 9) {
                                    return;
                                }

                                String result = parts[3];

                                if (result.equals("HIT")) {

                                    enemyBoard.markAttacked(row, col);
                                    enemyBoard.setCell(row, col, "X");
                                    enemyBoard.setCellColor(row, col, Color.RED);

                                    myScore += 1;

                                } else if (result.equals("MISS")) {

                                    enemyBoard.markAttacked(row, col);
                                    enemyBoard.setCell(row, col, "O");
                                    enemyBoard.setCellColor(row, col, Color.WHITE);

                                } else {
                                    return;
                                }

                                updateScoreDisplay();

                                myTurn = false;

                                statusLabel.setText(
                                        "OPPONENT'S TURN! Your attack: " + result);

                            } catch (Exception ex) {

                                statusLabel.setText(
                                        "Error receiving attack result!");
                            }
                        }
                        // Winner receives GAME_OVER message
                        else if (message.equals("GAME_OVER|WIN")) {

                            gameStarted = false;
                            myTurn = false;

                            statusLabel.setText("CONGRATULATIONS! YOU WON!");
                        }

                    });
                }

            } catch (Exception e) {

                EventQueue.invokeLater(() -> {
                    statusLabel.setText("Connection lost!");

                });
            }

        });

        messageThread.setDaemon(true);
        messageThread.start();
    }

    // Start game after both players are ready
    private void startGame() {

        if (localReady && opponentReady && !gameStarted) {

            gameStarted = true;
            myTurn = (playerIndex == 0);

            statusLabel.setText(
                    myTurn
                            ? "YOUR TURN - Attack the enemy board!"
                            : "OPPONENT'S TURN - Please wait!");
        }
    }

    // Handle attack on enemy board
    private void attackCell(int row, int col) {

        if (!gameStarted) {
            statusLabel.setText("Game has not started yet!");
            return;
        }

        if (!myTurn) {
            statusLabel.setText("Wait for your turn!");
            return;
        }

        if (firedShots[row][col]) {
            statusLabel.setText("You already attacked this cell!");
            return;
        }

        try {

            gameClient.sendMessage(
                    "ATTACK|" + row + "|" + col);

            firedShots[row][col] = true;
            myTurn = false;

            statusLabel.setText(
                    "Attack sent! Waiting for opponent's response...");

        } catch (Exception e) {

            statusLabel.setText(
                    "Attack failed: " + e.getMessage());
        }
    }

    // Place selected ship

    // Place selected ship
    private void placeSelectedShip() {

        int index = shipChoice.getSelectedIndex();

        if (index < 0 || localReady) {
            return;
        }

        if (placedShips[index]) {
            statusLabel.setText("This ship is already placed!");
            return;
        }

        try {

            int row = Integer.parseInt(rowField.getText().trim());
            int col = Integer.parseInt(colField.getText().trim());

            if (row < 0 || row > 9 || col < 0 || col > 9) {
                statusLabel.setText("Enter row and column from 0 to 9!");
                return;
            }

            int length = shipSizes[index];

            boolean horizontal = directionChoice.getSelectedItem().equals("Horizontal");

            boolean success = myBoard.placeShip(
                    row, col, length, horizontal);

            if (success) {

                placedShips[index] = true;

                statusLabel.setText(
                        shipNames[index] + " placed successfully!");

                if (allShipsPlaced() && !localReady) {

                    localReady = true;

                    try {
                        gameClient.sendMessage("READY");

                        statusLabel.setText(
                                "You are ready! Waiting for opponent...");

                        startGame();

                    } catch (Exception ex) {
                        statusLabel.setText("Unable to send READY message!");
                    }
                }

            } else {
                statusLabel.setText(
                        "Invalid position! Try another location.");
            }

        } catch (NumberFormatException ex) {
            statusLabel.setText("Please enter valid row and column!");
        }
    }

    // Check whether all ships are placed
    private boolean allShipsPlaced() {

        for (boolean placed : placedShips) {
            if (!placed) {
                return false;
            }
        }

        return true;
    }

    // Update score display
    private void updateScoreDisplay() {

        scoreLabel.setText(
                "YOUR SCORE: " + myScore +
                        "     |     OPPONENT SCORE: " + opponentScore);
    }

}

// run
// cd ~/Desktop/NavalStrike
// javac -d out src/navalstrike/*.java
// java -cp out navalstrike.Main
