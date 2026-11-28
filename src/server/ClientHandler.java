
package server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler extends Thread {

    private Socket socket;
    private GameServer server;

    private BufferedReader input;
    private PrintWriter output;

    private String playerName;
    private int playerNumber;

    public ClientHandler(
            Socket socket,
            GameServer server,
            String playerName,
            int playerNumber) {

        this.socket = socket;
        this.server = server;
        this.playerName = playerName;
        this.playerNumber = playerNumber;

        try {

            input = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );

            output = new PrintWriter(
                socket.getOutputStream(), true
            );

        } catch (IOException e) {

            System.out.println("Handler initialization failed.");
        }
    }

    @Override
    public void run() {

        try {
            sendMessage("WELCOME|" + playerName);
            String message;

            while ((message = input.readLine()) != null) {

                System.out.println(
                    playerName + ": " + message
                );

                server.handleMessage(this, message);
            }

        } catch (IOException e) {

            System.out.println(playerName + " connection lost.");

        } finally {

            server.removeClient(this);

            try {
                socket.close();
            } catch (IOException e) {
                System.out.println("Error closing socket.");
            }
        }
    }

    // Send message to player
    public void sendMessage(String message) {

        if (output != null) {
            output.println(message);
        }
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getPlayerNumber() {
        return playerNumber;
    }

    // Disconnect player
    public void disconnect() {

        try {
            socket.close();
        } catch (IOException e) {
            System.out.println("Disconnect error.");
        }
    }
}
