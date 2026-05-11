/**
 * TP4 – Exercice 3  –  PingClient continu
 *
 * Le client reçoit en continu les messages du serveur.
 * Il appuie sur ENTRÉE pour mettre fin à la communication
 * (arrêt à l'initiative du client).
 *
 * Compilation : javac TP4_3_PingClientContinuous.java
 * Exécution   : java TP4_3_PingClientContinuous [ip_serveur]
 */
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class TP4_3_PingClientContinuous {

    private static final int PORT = 1027;

    public static void main(String[] args) {
        String host = (args.length > 0) ? args[0] : "localhost";

        try (Socket socket = new Socket(host, PORT)) {
            System.out.println("Connecté au serveur " + host + ":" + PORT);
            System.out.println("Appuyez sur ENTRÉE pour arrêter.");

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            // Thread de réception
            Thread receiver = new Thread(() -> {
                try {
                    String line;
                    while ((line = in.readLine()) != null) {
                        System.out.println("[Serveur] " + line);
                    }
                } catch (IOException e) {
                    // connexion fermée
                }
                System.out.println("Flux serveur fermé.");
            });
            receiver.setDaemon(true);
            receiver.start();

            // Thread principal : attendre ENTRÉE puis fermer
            new Scanner(System.in).nextLine();
            System.out.println("Déconnexion à l'initiative du client.");
            // La fermeture de la socket (try-with-resources) provoque un EOF côté serveur

        } catch (ConnectException e) {
            System.err.println("Impossible de joindre " + host + ":" + PORT);
        } catch (IOException e) {
            System.err.println("Erreur : " + e.getMessage());
        }
    }
}
