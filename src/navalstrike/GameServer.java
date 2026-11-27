
package navalstrike;

import java.io.*;
import java.net.*;

public class GameServer implements Runnable {

    private static final int PORT = 5055;

    private ServerSocket serverSocket;

    private Socket[] players = new Socket[2];

    private DataInputStream[] input = new DataInputStream[2];
    private DataOutputStream[] output = new DataOutputStream[2];

    private String[] playerNames = new String[2];

    public void startServer() throws IOException {

        serverSocket = new ServerSocket(PORT);

        System.out.println("Naval Strike Server Started!");

        Thread serverThread = new Thread(this);
        serverThread.start();
    }

    @Override
    public void run() {

        try {

            System.out.println("Waiting for two players...");

            // Accept both players
            for (int i = 0; i < 2; i++) {

                players[i] = serverSocket.accept();

                input[i] = new DataInputStream(
                        players[i].getInputStream());

                output[i] = new DataOutputStream(
                        players[i].getOutputStream());

                System.out.println("Player " + (i + 1) + " connected.");
            }

            // Receive player names
            for (int i = 0; i < 2; i++) {

                playerNames[i] = input[i].readUTF();

                System.out.println(playerNames[i] + " joined.");
            }

            // Send opponent names
            output[0].writeUTF("START|" + playerNames[1] + "|0");
            output[1].writeUTF("START|" + playerNames[0] + "|1");

            output[0].flush();
            output[1].flush();

            System.out.println("Both players connected!");

            // Start receiving game messages
            Thread playerA = new Thread(() -> handleMessages(0));
            Thread playerB = new Thread(() -> handleMessages(1));

            playerA.start();
            playerB.start();

        } catch (IOException e) {

            System.out.println("Server Error: " + e.getMessage());
        }
    }

    // Receive message and forward to opponent
    private void handleMessages(int playerIndex) {

        int opponentIndex = 1 - playerIndex;

        try {

            while (!players[playerIndex].isClosed()) {

                String message = input[playerIndex].readUTF();

                System.out.println(
                        playerNames[playerIndex] + ": " + message);

                synchronized (output[opponentIndex]) {

                    output[opponentIndex].writeUTF(message);
                    output[opponentIndex].flush();
                }
            }

        } catch (IOException e) {

            System.out.println(
                    playerNames[playerIndex] + " disconnected.");
        }
    }

    public void stopServer() {

        try {

            for (int i = 0; i < 2; i++) {

                if (players[i] != null) {
                    players[i].close();
                }
            }

            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }

            System.out.println("Server stopped.");

        } catch (IOException e) {

            System.out.println("Server closing error: " + e.getMessage());
        }
    }
}
