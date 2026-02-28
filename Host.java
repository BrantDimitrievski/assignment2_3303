/***
 *
 * Implementation of Server class seen in SYSC3303
 * In this instance the server called "host" simply forwards all datagram packet data
 * to another server called "Server" through port 6000.
 * It saves the socket from which the client sent the information and after receiving another packet
 * from the Server it forwards the packet to the client
 *
 *
 * @author Brant Dimitrievski
 * @studentNumber 101272046
 */


import java.io.*;
import java.net.*;
import java.util.Arrays;

public class Host implements Runnable {
    private DatagramSocket receiveSocket;
    private DatagramSocket serverSocket;
    private InetAddress serverAddress;

    public Host() {
        try {
            receiveSocket = new DatagramSocket(5000);
            serverSocket = new DatagramSocket();
            serverAddress = InetAddress.getByName("127.0.0.1");
        } catch (IOException e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

    @Override
    public void run() {
        System.out.println("Battle Royale Host started on port " + 5000 + "\n");

        while (true) {
            try {
                byte[] dataFromClient = new byte[1000];
                DatagramPacket fromClient = new DatagramPacket(dataFromClient, dataFromClient.length);
                receiveSocket.receive(fromClient);

                int clientLen = fromClient.getLength();
                String clientMsg = new String(fromClient.getData(), 0, clientLen);

                System.out.println("Host: received from client:");
                System.out.println("From: " + fromClient.getAddress() + ":" + fromClient.getPort());
                System.out.println("Length: " + clientLen);
                System.out.println("Containing: " + clientMsg);

                DatagramPacket toServer = new DatagramPacket(
                        fromClient.getData(), clientLen,
                        serverAddress, 6000
                );
                serverSocket.send(toServer);

                byte[] dataFromServer = new byte[1000];
                DatagramPacket fromServer = new DatagramPacket(dataFromServer, dataFromServer.length);
                serverSocket.receive(fromServer);

                int serverLen = fromServer.getLength();
                String serverMsg = new String(fromServer.getData(), 0, serverLen);

                System.out.println("Host: received from server:");
                System.out.println("From: " + fromServer.getAddress() + ":" + fromServer.getPort());
                System.out.println("Length: " + serverLen);
                System.out.println("Containing: " + serverMsg);


                DatagramPacket toClient = new DatagramPacket(
                        fromServer.getData(), serverLen,
                        fromClient.getAddress(), fromClient.getPort()
                );
                receiveSocket.send(toClient);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        new Thread(new Host()).start();
    }
}
