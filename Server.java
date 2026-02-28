/***
 *
 * Implementation of Server class seen in SYSC3303
 * In this instance the server processes all packets sent from the host on
 * port 6000. It uses the GameState to transform commands into real changes
 *
 *
 * @author Brant Dimitrievski
 * @studentNumber 101272046
 */


import java.io.*;
import java.net.*;

public class Server implements Runnable {

    private DatagramPacket receivePacket, sendPacket;
    private DatagramSocket socket;
    private GameState gameState;

    public Server() {
        try {
            socket = new DatagramSocket(6000);
            gameState = new GameState();
        } catch (SocketException se) {
            se.printStackTrace();
            System.exit(1);
        }
    }

    @Override
    public void run() {
        System.out.println("Battle Royale Server started on port 6000\n");
        while (true) {
            receiveAndRespond();
        }
    }

    private void receiveAndRespond() {
        byte[] data = new byte[1000];
        receivePacket = new DatagramPacket(data, data.length);

        try {
            socket.receive(receivePacket);
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        int len = receivePacket.getLength();
        String received = new String(receivePacket.getData(), 0, len);

        System.out.println("Server: received:");
        System.out.println("From host: " + receivePacket.getAddress() + ":" + receivePacket.getPort());
        System.out.println("Length: " + len);
        System.out.println("Containing: " + received);

        String[] parts = received.split(":");
        String response = "ERROR:UNKNOWN_COMMAND";

        try {
            switch (parts[0]) {
                case "JOIN": {
                    Player p = gameState.addNewPlayer(parts[1]);
                    response = "JOINED:" + p.getId();
                    break;
                }
                case "MOVE": {
                    int playerId = Integer.parseInt(parts[1]);
                    int dx = Integer.parseInt(parts[2]);
                    int dy = Integer.parseInt(parts[3]);
                    gameState.movePlayer(playerId, dx, dy);
                    response = "MOVE_OK";
                    break;
                }
                case "PICKUP": {
                    int playerId = Integer.parseInt(parts[1]);
                    int lootId = Integer.parseInt(parts[2]);
                    response = gameState.processPickup(playerId, lootId) ? "PICKUP_OK" : "PICKUP_FAIL";
                    break;
                }
                case "STATE": {
                    response = gameState.serialize();
                    break;
                }
                case "QUIT": {
                    int playerId = Integer.parseInt(parts[1]);
                    response = "QUIT_OK";
                    break;
                }
                default:
                    response = "ERROR:UNKNOWN_COMMAND";
            }
        } catch (Exception ex) {
            response = "ERROR: BAD_FORMAT";
        }

        byte[] responseBytes = response.getBytes();
        sendPacket = new DatagramPacket(
                responseBytes, responseBytes.length,
                receivePacket.getAddress(), receivePacket.getPort()
        );

        System.out.println("Server: sending:");
        System.out.println("To host: " + sendPacket.getAddress() + ":" + sendPacket.getPort());
        System.out.println("Length: " + sendPacket.getLength());
        System.out.println("Containing: " + response);

        try {
            socket.send(sendPacket);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public static void main(String[] args) {
        Server server = new Server();
        new Thread(server).start();
    }
}
