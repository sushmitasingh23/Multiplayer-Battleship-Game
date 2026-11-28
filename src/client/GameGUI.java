
package client;

import javax.swing.*;
import java.awt.*;

public class GameGUI extends JFrame {

    // Game boards
    private JButton[][] ownBoard = new JButton[10][10];
    private JButton[][] enemyBoard = new JButton[10][10];

    // Ship placement data
    private boolean[][] ownShips = new boolean[10][10];
    private boolean[][] selectedAttacks = new boolean[10][10];

    private int[] shipSizes = {5, 4, 3, 3, 2};

    private String[] shipNames = {
        "Carrier",
        "Battleship",
        "Cruiser",
        "Submarine",
        "Destroyer"
    };

    private boolean[] shipPlaced = new boolean[5];

    // Game state
    private boolean horizontal = true;
    private boolean playerReady = false;
    private boolean gameStarted = false;
    private boolean myTurn = false;
    private boolean attackPending = false;
    private boolean gameOver = false;
    private boolean rematchRequested = false;

    private String myPlayerName = "";

    // GUI components
    private JComboBox<String> shipSelector;

    private JLabel statusLabel;
    private JLabel turnLabel;
    private JLabel scoreLabel;

    private JButton readyButton;
    private JButton directionButton;
    private JButton connectButton;
    private JButton rematchButton;

    // Networking
    private GameClient client;

    public GameGUI() {

        setTitle("Multiplayer Battleship");
        setSize(1150, 800);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        getContentPane().setBackground(
            new Color(15, 32, 55)
        );

        client = new GameClient();

        // Handle window closing
        addWindowListener(new java.awt.event.WindowAdapter() {

            @Override
            public void windowClosing(
                    java.awt.event.WindowEvent e) {

                if (client.isConnected()) {
                    client.sendCommand("EXIT");
                    client.disconnect();
                }

                dispose();
            }
        });

        // TITLE
        JLabel title = new JLabel(
            "MULTIPLAYER BATTLESHIP",
            SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        add(title, BorderLayout.NORTH);

        // GAME BOARDS
        JPanel mainPanel = new JPanel(
            new GridLayout(1, 2, 25, 10)
        );

        mainPanel.setBackground(new Color(15, 32, 55));

        mainPanel.add(
            createBoardPanel("YOUR BOARD", ownBoard, true)
        );

        mainPanel.add(
            createBoardPanel("OPPONENT BOARD", enemyBoard, false)
        );

        add(mainPanel, BorderLayout.CENTER);

        // CONTROL PANEL
        JPanel bottomPanel = new JPanel(
            new GridLayout(2, 1)
        );

        bottomPanel.setBackground(new Color(15, 32, 55));

        JPanel controls = new JPanel();

        controls.setBackground(new Color(15, 32, 55));

        shipSelector = new JComboBox<>(new String[]{
            "Carrier (5)",
            "Battleship (4)",
            "Cruiser (3)",
            "Submarine (3)",
            "Destroyer (2)"
        });

        directionButton = new JButton("Horizontal");

        readyButton = new JButton("READY");
        readyButton.setEnabled(false);

        connectButton = new JButton("CONNECT TO SERVER");

        rematchButton = new JButton("REMATCH");
        rematchButton.setEnabled(false);

        controls.add(shipSelector);
        controls.add(directionButton);
        controls.add(readyButton);
        controls.add(connectButton);
        controls.add(rematchButton);

        bottomPanel.add(controls);

        // STATUS PANEL
        JPanel infoPanel = new JPanel();

        infoPanel.setBackground(new Color(15, 32, 55));

        statusLabel = new JLabel(
            "Connect to server to begin!"
        );

        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(
            new Font("Arial", Font.BOLD, 15)
        );

        turnLabel = new JLabel("Not connected");

        turnLabel.setForeground(Color.YELLOW);
        turnLabel.setFont(
            new Font("Arial", Font.BOLD, 15)
        );

        // SCOREBOARD
        scoreLabel = new JLabel(
            "SCORE: Player 1 - 0 | Player 2 - 0"
        );

        scoreLabel.setForeground(Color.GREEN);
        scoreLabel.setFont(
            new Font("Arial", Font.BOLD, 15)
        );

        infoPanel.add(statusLabel);
        infoPanel.add(Box.createHorizontalStrut(15));
        infoPanel.add(turnLabel);
        infoPanel.add(Box.createHorizontalStrut(15));
        infoPanel.add(scoreLabel);

        bottomPanel.add(infoPanel);

        add(bottomPanel, BorderLayout.SOUTH);

        // BUTTON ACTIONS
        connectButton.addActionListener(e -> connectToServer());

        directionButton.addActionListener(e -> {

            horizontal = !horizontal;

            directionButton.setText(
                horizontal ? "Horizontal" : "Vertical"
            );
        });

        readyButton.addActionListener(e -> sendReady());

        rematchButton.addActionListener(e -> requestRematch());

        setLocationRelativeTo(null);
        setVisible(true);
    }

    // CREATE BOARD
    private JPanel createBoardPanel(
            String title,
            JButton[][] board,
            boolean own) {

        JPanel panel = new JPanel(
            new BorderLayout(5, 5)
        );

        panel.setBackground(new Color(15, 32, 55));

        JLabel heading = new JLabel(
            title,
            SwingConstants.CENTER
        );

        heading.setForeground(Color.WHITE);
        heading.setFont(
            new Font("Arial", Font.BOLD, 18)
        );

        panel.add(heading, BorderLayout.NORTH);

        JPanel grid = new JPanel(
            new GridLayout(10, 10, 3, 3)
        );

        grid.setBackground(new Color(15, 32, 55));

        for (int i = 0; i < 10; i++) {

            for (int j = 0; j < 10; j++) {

                final int row = i;
                final int col = j;

                JButton button = new JButton("~");

                button.setBackground(
                    new Color(135, 190, 220)
                );

                button.setFocusPainted(false);

                board[i][j] = button;

                if (own) {

                    button.addActionListener(e ->
                        placeShip(row, col)
                    );

                } else {

                    button.addActionListener(e ->
                        attack(row, col)
                    );
                }

                grid.add(button);
            }
        }

        panel.add(grid, BorderLayout.CENTER);

        return panel;
    }

    // CONNECT TO SERVER
    private void connectToServer() {

        if (client.isConnected()) {
            return;
        }

        try {

            client.connect(this::handleServerMessage);

            connectButton.setEnabled(false);

            statusLabel.setText("Connecting to server...");

        } catch (Exception e) {

            statusLabel.setText(
                "Connection failed: " + e.getMessage()
            );

            connectButton.setEnabled(true);
        }
    }

    // PLACE SHIP
    private void placeShip(int row, int col) {

        if (!client.isConnected()) {
            statusLabel.setText("Connect to server first!");
            return;
        }

        if (playerReady || gameStarted || gameOver) {
            return;
        }

        int index = shipSelector.getSelectedIndex();

        if (shipPlaced[index]) {
            statusLabel.setText("This ship is already placed!");
            return;
        }

        int size = shipSizes[index];

        // CHECK BOUNDARIES
        if (horizontal && col + size > 10) {
            statusLabel.setText("Ship exceeds board boundary!");
            return;
        }

        if (!horizontal && row + size > 10) {
            statusLabel.setText("Ship exceeds board boundary!");
            return;
        }

        // CHECK OVERLAPPING
        for (int i = 0; i < size; i++) {

            int r = horizontal ? row : row + i;
            int c = horizontal ? col + i : col;

            if (ownShips[r][c]) {
                statusLabel.setText("Ships cannot overlap!");
                return;
            }
        }

        // SEND COMMAND
        String command = "PLACE|"
            + shipNames[index] + "|"
            + size + "|"
            + row + "|"
            + col + "|"
            + (horizontal ? "H" : "V");

        client.sendCommand(command);

        // UPDATE LOCAL BOARD
        for (int i = 0; i < size; i++) {

            int r = horizontal ? row : row + i;
            int c = horizontal ? col + i : col;

            ownShips[r][c] = true;

            ownBoard[r][c].setText("S");

            ownBoard[r][c].setBackground(
                new Color(50, 110, 180)
            );
        }

        shipPlaced[index] = true;

        statusLabel.setText(
            shipNames[index] + " placement sent!"
        );

        readyButton.setEnabled(allShipsPlaced());
    }

    // CHECK ALL SHIPS PLACED
    private boolean allShipsPlaced() {

        for (boolean placed : shipPlaced) {

            if (!placed) {
                return false;
            }
        }

        return true;
    }

    // SEND READY
    private void sendReady() {

        if (!allShipsPlaced()) {
            statusLabel.setText("Place all five ships first!");
            return;
        }

        if (!client.isConnected()) {
            statusLabel.setText("Not connected to server!");
            return;
        }

        client.sendCommand("READY");

        readyButton.setEnabled(false);

        statusLabel.setText(
            "Waiting for server confirmation..."
        );
    }

    // ATTACK OPPONENT
    private void attack(int row, int col) {

        if (!gameStarted) {
            statusLabel.setText(
                "Wait for both players to be ready!"
            );
            return;
        }

        if (!myTurn) {
            statusLabel.setText("Wait for your turn!");
            return;
        }

        if (attackPending) {
            statusLabel.setText(
                "Waiting for previous attack..."
            );
            return;
        }

        if (selectedAttacks[row][col]) {
            statusLabel.setText(
                "Already attacked this position!"
            );
            return;
        }

        attackPending = true;

        client.sendCommand(
            "ATTACK|" + row + "|" + col
        );

        statusLabel.setText(
            "Attack sent. Waiting for result..."
        );
    }

    // REQUEST REMATCH
    private void requestRematch() {

        if (!client.isConnected()) {
            statusLabel.setText("Not connected to server!");
            return;
        }

        if (!gameOver) {
            return;
        }

        if (rematchRequested) {
            statusLabel.setText(
                "Already accepted. Waiting for opponent..."
            );
            return;
        }

        rematchRequested = true;

        rematchButton.setEnabled(false);
        rematchButton.setText("WAITING...");

        client.sendCommand("REMATCH");

        statusLabel.setText(
            "Rematch request sent. Waiting for opponent..."
        );
    }

    // RECEIVE SERVER MESSAGES
    private void handleServerMessage(String message) {

        SwingUtilities.invokeLater(() -> {

            String[] parts = message.split("\\|", -1);

            switch (parts[0]) {

                case "WELCOME":

                    myPlayerName = parts[1];

                    statusLabel.setText(
                        "Connected as " + myPlayerName
                    );

                    turnLabel.setText("Waiting for opponent");

                    break;

                case "CONNECTED":

                    statusLabel.setText(parts[1]);

                    break;

                case "PLACED":

                    statusLabel.setText(parts[1]);

                    break;

                case "READY":

                    statusLabel.setText(parts[1]);

                    if (parts[1].startsWith(
                            myPlayerName + " is ready")) {

                        playerReady = true;

                        shipSelector.setEnabled(false);
                        directionButton.setEnabled(false);
                    }

                    break;

                case "GAME_START":

                    gameStarted = true;
                    gameOver = false;

                    statusLabel.setText(
                        "GAME STARTED! Good luck!"
                    );

                    break;

                case "TURN":

                    myTurn = parts[1].equals(myPlayerName);

                    turnLabel.setText(
                        myTurn ? "YOUR TURN" : "OPPONENT'S TURN"
                    );

                    break;

                case "RESULT":

                    processAttackResult(parts);

                    break;

                // UPDATE SCOREBOARD
                case "SCORE":

                    if (parts.length >= 3) {

                        scoreLabel.setText(
                            "SCORE: Player 1 - " + parts[1]
                            + " | Player 2 - " + parts[2]
                        );
                    }

                    break;

                case "WINNER":

                    gameStarted = false;
                    gameOver = true;
                    myTurn = false;
                    attackPending = false;

                    statusLabel.setText(
                        "GAME OVER! Winner: " + parts[1]
                    );

                    turnLabel.setText("GAME FINISHED");

                    rematchRequested = false;

                    rematchButton.setText("REMATCH");
                    rematchButton.setEnabled(true);

                    break;

                case "REMATCH_WAIT":

                    rematchButton.setEnabled(false);
                    rematchButton.setText("WAITING...");

                    statusLabel.setText(parts[1]);

                    break;

                case "REMATCH_PENDING":

                    statusLabel.setText(parts[1]);

                    break;

                case "REMATCH":

                    resetGame();

                    statusLabel.setText(
                        "Both players accepted! Place your ships."
                    );

                    turnLabel.setText("New game setup");

                    break;

                case "ERROR":

                    attackPending = false;

                    statusLabel.setText(
                        "Server error: " + parts[1]
                    );

                    if (gameOver && !rematchRequested) {
                        rematchButton.setEnabled(true);
                    }

                    break;

                case "DISCONNECTED":

                    gameStarted = false;
                    myTurn = false;

                    statusLabel.setText(
                        "Opponent disconnected!"
                    );

                    turnLabel.setText("Connection lost");

                    rematchButton.setEnabled(false);

                    break;

                default:

                    statusLabel.setText(message);
            }
        });
    }

    // PROCESS HIT / MISS
    private void processAttackResult(String[] parts) {

        if (parts.length < 5) {
            return;
        }

        String attacker = parts[1];

        int row = Integer.parseInt(parts[2]);
        int col = Integer.parseInt(parts[3]);

        String result = parts[4];

        JButton target;

        if (attacker.equals(myPlayerName)) {

            target = enemyBoard[row][col];

            selectedAttacks[row][col] = true;

            attackPending = false;

        } else {

            target = ownBoard[row][col];
        }

        if (result.startsWith("HIT")) {

            target.setText("X");
            target.setBackground(Color.RED);

        } else {

            target.setText("O");
            target.setBackground(Color.LIGHT_GRAY);
        }

        statusLabel.setText(
            attacker + " attacked: " + result
        );
    }

    // RESET GAME FOR REMATCH
    private void resetGame() {

        playerReady = false;
        gameStarted = false;
        myTurn = false;
        attackPending = false;
        gameOver = false;
        rematchRequested = false;

        horizontal = true;

        ownShips = new boolean[10][10];

        selectedAttacks = new boolean[10][10];

        shipPlaced = new boolean[5];

        for (int i = 0; i < 10; i++) {

            for (int j = 0; j < 10; j++) {

                ownBoard[i][j].setText("~");

                ownBoard[i][j].setBackground(
                    new Color(135, 190, 220)
                );

                enemyBoard[i][j].setText("~");

                enemyBoard[i][j].setBackground(
                    new Color(135, 190, 220)
                );
            }
        }

        shipSelector.setSelectedIndex(0);
        shipSelector.setEnabled(true);

        directionButton.setEnabled(true);
        directionButton.setText("Horizontal");

        readyButton.setEnabled(false);

        rematchButton.setEnabled(false);
        rematchButton.setText("REMATCH");
    }

    // MAIN
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new GameGUI();
        });
    }
}
