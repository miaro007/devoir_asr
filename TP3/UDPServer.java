/**
 * TP3 – Exercice 2  –  Serveur UDP
 *
 * Le serveur attend des datagrammes UDP sur le port 9876.
 * À chaque réception, il affiche le message et l'adresse de l'expéditeur.
 *
 * Compilation : javac UDPServer.java
 * Exécution   : java UDPServer
 */
import java.net.*;
import java.io.*;

public class UDPServer {

    private static final int PORT        = 9876;
    private static final int BUFFER_SIZE = 1024;

    public static void main(String[] args) {
        System.out.println("Serveur UDP démarré sur le port " + PORT);

        try (DatagramSocket socket = new DatagramSocket(PORT)) {
            byte[] buffer = new byte[BUFFER_SIZE];

            while (true) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);     // bloquant

                String msg  = new String(packet.getData(), 0, packet.getLength());
                String from = packet.getAddress().getHostAddress()
                              + ":" + packet.getPort();

                System.out.println("Reçu de [" + from + "] : " + msg);
            }

        } catch (IOException e) {
            System.err.println("Erreur serveur UDP : " + e.getMessage());
        }
    }
}
