
package navalstrike;

import java.io.*;
import java.net.*;

public class GameClient {

    private Socket socket;
    private DataInputStream input;
    private DataOutputStream output;
    private int playerIndex = -1;

    // Connect to server
    public String connect(String serverIP, String playerName)
            throws IOException {

        try {
            socket = new Socket();

            socket.connect(
                    new InetSocketAddress(serverIP, 5055), 5000);

            input = new DataInputStream(socket.getInputStream());
            output = new DataOutputStream(socket.getOutputStream());

            output.writeUTF(playerName);
            output.flush();

            String response = input.readUTF();

            if (response.startsWith("START|")) {

                String[] parts = response.split("\\|");

                if (parts.length != 3) {
                    throw new IOException("Invalid server response!");
                }

                playerIndex = Integer.parseInt(parts[2]);

                return parts[1];
            }

            throw new IOException("Invalid server response!");

        } catch (IOException e) {
            closeConnection();
            throw e;
        }
    }

    // Send a message to server
    public synchronized void sendMessage(String message)
            throws IOException {

        output.writeUTF(message);
        output.flush();
    }

    // Receive a message from server
    public String receiveMessage() throws IOException {

        return input.readUTF();
    }

    // Close connection
    public void closeConnection() {

        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            System.out.println("Closing Error: " + e.getMessage());
        }
    }

    public int getPlayerIndex() {
        return playerIndex;
    }
}
