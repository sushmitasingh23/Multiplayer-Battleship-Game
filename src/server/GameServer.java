
package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import model.Game;
import model.Player;

public class GameServer {

    private static final int PORT = 5000;
    private static final int MAX_PLAYERS = 2;

    private static final Path SCORE_FILE =
        Paths.get("battleship_scores.txt");

    private final List<ClientHandler> clients = new ArrayList<>();

    private Game game;

    private boolean[] ready = new boolean[2];
    private boolean[] rematchVotes = new boolean[2];

    // Persistent win counts
    private int player1Wins = 0;
    private int player2Wins = 0;

    // Prevents counting the same match more than once
    private boolean scoreRecorded = false;

    // Start server
    public void startServer() {

        loadScores();

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("Battleship Server Started!");
            System.out.println("Player 1 Wins: " + player1Wins);
            System.out.println("Player 2 Wins: " + player2Wins);
            System.out.println("Waiting for players...");

            while (clients.size() < MAX_PLAYERS) {

                Socket socket = serverSocket.accept();

                int playerNumber = clients.size() + 1;

                ClientHandler handler = new ClientHandler(
                    socket,
                    this,
                    "Player " + playerNumber,
                    playerNumber
                );

                clients.add(handler);
            }

            game = new Game("Player 1", "Player 2");

            System.out.println("Both players connected!");

            broadcast("CONNECTED|Both players joined!");

            broadcast("SETUP|Place your ships using PLACE commands.");

            sendScores();

            for (ClientHandler client : clients) {
                client.start();
            }

        } catch (IOException e) {

            System.out.println("Server Error: " + e.getMessage());
        }
    }

    // Load scores from file
    private void loadScores() {

        try {

            if (!Files.exists(SCORE_FILE)) {
                saveScores();
                return;
            }

            List<String> lines = Files.readAllLines(SCORE_FILE);

            for (String line : lines) {

                String[] parts = line.split("=");

                if (parts.length != 2) {
                    continue;
                }

                if (parts[0].equals("Player 1")) {
                    player1Wins = Integer.parseInt(parts[1]);
                }

                if (parts[0].equals("Player 2")) {
                    player2Wins = Integer.parseInt(parts[1]);
                }
            }

        } catch (Exception e) {

            System.out.println(
                "Could not load scores. Starting with zero scores."
            );

            player1Wins = 0;
            player2Wins = 0;
        }
    }

    // Save scores permanently
    private void saveScores() {

        List<String> lines = new ArrayList<>();

        lines.add("Player 1=" + player1Wins);
        lines.add("Player 2=" + player2Wins);

        try {

            Files.write(SCORE_FILE, lines);

        } catch (IOException e) {

            System.out.println(
                "Error saving scores: " + e.getMessage()
            );
        }
    }

    // Send scoreboard to both players
    private void sendScores() {

        broadcast(
            "SCORE|" + player1Wins + "|" + player2Wins
        );
    }

    // Process commands from clients
    public synchronized void handleMessage(
            ClientHandler sender, String message) {

        String[] parts = message.split("\\|");

        try {

            switch (parts[0].toUpperCase()) {

                case "PLACE":

                    if (parts.length != 6) {
                        sender.sendMessage("ERROR|Invalid PLACE command");
                        return;
                    }

                    int playerIndex = sender.getPlayerNumber() - 1;

                    if (ready[playerIndex]) {
                        sender.sendMessage("ERROR|You are already ready");
                        return;
                    }

                    String shipName = parts[1];
                    int size = Integer.parseInt(parts[2]);
                    int row = Integer.parseInt(parts[3]);
                    int col = Integer.parseInt(parts[4]);

                    boolean horizontal =
                        parts[5].equalsIgnoreCase("H");

                    if (!horizontal &&
                        !parts[5].equalsIgnoreCase("V")) {

                        sender.sendMessage("ERROR|Use H or V");
                        return;
                    }

                    boolean placed = game.placePlayerShip(
                        sender.getPlayerNumber(),
                        shipName,
                        size,
                        row,
                        col,
                        horizontal
                    );

                    if (placed) {
                        sender.sendMessage(
                            "PLACED|Ship placed successfully"
                        );
                    } else {
                        sender.sendMessage(
                            "ERROR|Invalid ship placement"
                        );
                    }

                    break;

                case "READY":

                    int index = sender.getPlayerNumber() - 1;

                    if (ready[index]) {
                        sender.sendMessage("ERROR|Already ready");
                        return;
                    }

                    Player player = index == 0
                        ? game.getPlayer1()
                        : game.getPlayer2();

                    if (player.getBoard().getShipCount() == 0) {
                        sender.sendMessage(
                            "ERROR|Place at least one ship"
                        );
                        return;
                    }

                    ready[index] = true;

                    broadcast(
                        "READY|Player " + sender.getPlayerNumber()
                        + " is ready"
                    );

                    if (ready[0] && ready[1]) {
                        broadcast("GAME_START|Both players are ready!");
                        broadcastTurn();
                    }

                    break;

                case "ATTACK":

                    if (parts.length != 3) {
                        sender.sendMessage("ERROR|Invalid ATTACK command");
                        return;
                    }

                    if (!ready[0] || !ready[1]) {
                        sender.sendMessage(
                            "ERROR|Both players must be ready"
                        );
                        return;
                    }

                    if (game.isGameOver()) {
                        sender.sendMessage("ERROR|Game is already over");
                        return;
                    }

                    Player current = game.getCurrentPlayer();

                    String expectedName =
                        "Player " + sender.getPlayerNumber();

                    if (!current.getName().equals(expectedName)) {
                        sender.sendMessage("ERROR|Not your turn");
                        return;
                    }

                    int attackRow = Integer.parseInt(parts[1]);
                    int attackCol = Integer.parseInt(parts[2]);

                    String result = game.makeAttack(
                        attackRow,
                        attackCol
                    );

                    if (result.equals("INVALID") ||
                        result.equals("ALREADY ATTACKED")) {

                        sender.sendMessage("ERROR|" + result);
                        return;
                    }

                    broadcast(
                        "RESULT|" + expectedName
                        + "|" + attackRow
                        + "|" + attackCol
                        + "|" + result
                    );

                    if (game.isGameOver()) {

                        recordWinner();

                        broadcast(
                            "WINNER|" + game.getWinner().getName()
                        );

                    } else {

                        broadcastTurn();
                    }

                    break;

                case "REMATCH":

                    handleRematchRequest(sender);

                    break;

                case "EXIT":

                    sender.sendMessage("EXIT|Disconnecting");
                    sender.disconnect();

                    break;

                default:

                    sender.sendMessage("ERROR|Unknown command");
            }

        } catch (NumberFormatException e) {

            sender.sendMessage("ERROR|Invalid number");

        } catch (Exception e) {

            sender.sendMessage("ERROR|" + e.getMessage());
        }
    }

    // Record the winner exactly once
    private void recordWinner() {

        if (scoreRecorded) {
            return;
        }

        String winnerName = game.getWinner().getName();

        if (winnerName.equals("Player 1")) {
            player1Wins++;
        } else if (winnerName.equals("Player 2")) {
            player2Wins++;
        }

        scoreRecorded = true;

        saveScores();
        sendScores();

        System.out.println(
            "Updated Score: Player 1 = " + player1Wins
            + ", Player 2 = " + player2Wins
        );
    }

    // Handle rematch votes from both players
    private void handleRematchRequest(ClientHandler sender) {

        if (!game.isGameOver()) {
            sender.sendMessage("ERROR|Finish the game first");
            return;
        }

        int index = sender.getPlayerNumber() - 1;

        if (rematchVotes[index]) {
            sender.sendMessage(
                "REMATCH_WAIT|Already accepted. Waiting for the other player."
            );
            return;
        }

        rematchVotes[index] = true;

        sender.sendMessage(
            "REMATCH_WAIT|Rematch accepted. Waiting for the other player."
        );

        broadcast(
            "REMATCH_PENDING|Player "
            + sender.getPlayerNumber()
            + " wants a rematch"
        );

        if (rematchVotes[0] && rematchVotes[1]) {

            game.rematch();

            ready[0] = false;
            ready[1] = false;

            rematchVotes[0] = false;
            rematchVotes[1] = false;

            scoreRecorded = false;

            broadcast(
                "REMATCH|Both players accepted. New game started. Place your ships again."
            );

            sendScores();
        }
    }

    // Broadcast message to both players
    public synchronized void broadcast(String message) {

        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    // Send current turn
    private void broadcastTurn() {

        broadcast(
            "TURN|" + game.getCurrentPlayer().getName()
        );
    }

    // Remove disconnected player
    public synchronized void removeClient(ClientHandler client) {

        clients.remove(client);

        broadcast(
            "DISCONNECTED|" + client.getPlayerName() + " disconnected"
        );
    }

    public static void main(String[] args) {

        new GameServer().startServer();
    }
}
