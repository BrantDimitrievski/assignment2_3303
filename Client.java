/***
 *
 * Implementation of Client class seen in SYSC 3303
 *
 * After running it will ask for a username. It stores the playerId and sends commands using the playerid.
 * It sends all commands as datagram packets to Host.java on port 5000
 *
 * @author Brant Dimitrievski
 * @studentNumber 101272046
 */




import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client implements Runnable {
    private DatagramPacket sendPacket, receivePacket;
    private DatagramSocket sendReceiveSocket;
    private int playerId = -1;

    public Client() {
        try {
            sendReceiveSocket = new DatagramSocket(); // ephemeral port
        } catch (SocketException se) {
            se.printStackTrace();
            System.exit(1);
        }
    }

    @Override
    public void run() {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter your name: ");
        String name = scanner.nextLine();

        sendAndReceive("JOIN:" + name);

        if (playerId < 0) {
            System.out.println("Failed to join. Ending session");
            return;
        }

        while (true) {
            System.out.print("Commands: MOVE dx dy | PICKUP lootId | STATE | QUIT\nCommand: ");
            String command = scanner.nextLine().trim();
            String[] parts = command.split("\\s+");

            try {
                switch (parts[0]) {
                    case "MOVE":
                        sendAndReceive("MOVE:" + playerId + ":" + parts[1] + ":" + parts[2]);
                        break;

                    case "PICKUP":
                        sendAndReceive("PICKUP:" + playerId + ":" + parts[1]);
                        break;

                    case "STATE":
                        sendAndReceive("STATE");
                        break;

                    case "QUIT":
                        sendAndReceive("QUIT:" + playerId);
                        sendReceiveSocket.close();
                        return;

                    default:
                        System.out.println("Unknown command.");
                }
            } catch (Exception e) {
                System.out.println("Bad command format. Try again.");
            }
        }
    }

    private void sendAndReceive(String s) {
        System.out.println("\nClient: sending:\n" + s);

        byte[] msg = s.getBytes();

        try {
            sendPacket = new DatagramPacket(msg, msg.length, InetAddress.getLocalHost(), 5000);
            sendReceiveSocket.send(sendPacket);
        } catch (IOException e) {
            e.printStackTrace();
            System.exit(1);
        }

        System.out.println("Client: Packet sent.");

        byte[] data = new byte[1000];
        receivePacket = new DatagramPacket(data, data.length);

        try {
            sendReceiveSocket.receive(receivePacket);
        } catch (IOException e) {
            e.printStackTrace();
            System.exit(1);
        }

        int len = receivePacket.getLength();
        String received = new String(receivePacket.getData(), 0, len);

        System.out.println("Client: received:\n" + received);

        // Store PlayerId
        if (received.startsWith("JOINED:")) {
            String[] parts = received.split(":");
            playerId = Integer.parseInt(parts[1]);
            System.out.println("Joined game with playerId = " + playerId);
        }
    }
    public static void main(String[] args) {
        Client client1 = new Client();
        new Thread(client1).start();
    }
}
