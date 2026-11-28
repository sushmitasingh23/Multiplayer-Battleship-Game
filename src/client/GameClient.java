
package client;

import java.io.*;
import java.net.Socket;
import java.util.function.Consumer;

public class GameClient {

    private Socket socket;
    private BufferedReader input;
    private PrintWriter output;

    private Thread receiverThread;

    private Consumer<String> messageListener;

    private volatile boolean connected = false;

    // Connect to server
    public void connect(Consumer<String> listener)
            throws IOException {

        messageListener = listener;

        socket = new Socket("localhost", 5000);

        input = new BufferedReader(
            new InputStreamReader(socket.getInputStream())
        );

        output = new PrintWriter(
            socket.getOutputStream(), true
        );

        connected = true;

        receiverThread = new Thread(() -> {

            try {

                String message;

                while (connected &&
                       (message = input.readLine()) != null) {

                    if (messageListener != null) {
                        messageListener.accept(message);
                    }
                }

            } catch (IOException e) {

                if (connected && messageListener != null) {
                    messageListener.accept(
                        "ERROR|Connection lost"
                    );
                }

            } finally {
                connected = false;
            }

        });

        receiverThread.setDaemon(true);
        receiverThread.start();
    }

    // Send command to server
    public void sendCommand(String command) {

        if (connected && output != null) {
            output.println(command);
        }
    }

    public boolean isConnected() {
        return connected;
    }

    // Disconnect
    public void disconnect() {

        connected = false;

        try {

            if (socket != null) {
                socket.close();
            }

        } catch (IOException e) {

            System.out.println("Error disconnecting.");
        }
    }
}
