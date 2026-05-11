/**
 * TP3 – Exercice 2  –  Client UDP
 *
 * Le client lit des chaînes au clavier et les envoie au serveur UDP (port 9876).
 *
 * Compilation : javac UDPClient.java
 * Exécution   : java UDPClient [adresse_serveur]
 *               Exemple : java UDPClient 192.168.1.10
 */
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class UDPClient {

    private static final int SERVER_PORT = 9876;

    public static void main(String[] args) {
        String host = (args.length > 0) ? args[0] : "localhost";

        try {
            InetAddress serverAddr = InetAddress.getByName(host);

            try (DatagramSocket socket = new DatagramSocket();
                 Scanner sc = new Scanner(System.in)) {

                System.out.println("Client UDP → serveur " + host + ":" + SERVER_PORT);
                System.out.println("Tapez des messages (stop pour quitter) :");

                while (sc.hasNextLine()) {
                    String line  = sc.nextLine();
                    byte[] bytes = line.getBytes();

                    DatagramPacket packet = new DatagramPacket(
                            bytes, bytes.length, serverAddr, SERVER_PORT);
                    socket.send(packet);

                    if (line.equals("stop")) {
                        System.out.println("Fin du client UDP.");
                        break;
                    }
                }
            }

        } catch (UnknownHostException e) {
            System.err.println("Hôte inconnu : " + host);
        } catch (IOException e) {
            System.err.println("Erreur UDP : " + e.getMessage());
        }
    }
}
