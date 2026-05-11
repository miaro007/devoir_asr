/**
 * TP3 – Exercice 1  –  Client TCP (Chat)
 *
 * Le client :
 *   - se connecte au serveur (port 1027)
 *   - envoie les chaînes tapées au clavier
 *   - affiche en continu les messages reçus des autres clients (thread dédié)
 *
 * Compilation : javac ChatClient.java
 * Exécution   : java ChatClient [adresse_serveur]
 *               Exemple : java ChatClient 192.168.1.10
 */
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class ChatClient {

    public static void main(String[] args) {
        String host = (args.length > 0) ? args[0] : "localhost";

        try (Socket socket = new Socket(host, 1027)) {
            System.out.println("Connecté au serveur chat (" + host + ":1027).");

            PrintWriter    out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in  = new BufferedReader(
                                     new InputStreamReader(socket.getInputStream()));

            // ---- Thread de réception (écoute les messages des autres) ----
            Thread receiver = new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        System.out.println("[Autre] " + msg);
                    }
                } catch (IOException e) {
                    System.out.println("Déconnecté du serveur.");
                }
            });
            receiver.setDaemon(true);
            receiver.start();

            // ---- Thread principal : envoi des messages ----
            Scanner sc = new Scanner(System.in);
            System.out.println("Tapez vos messages (stop pour quitter) :");

            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                out.println(line);
                if (line.equals("stop")) {
                    System.out.println("Déconnexion.");
                    break;
                }
            }
            sc.close();

        } catch (ConnectException e) {
            System.err.println("Impossible de se connecter au serveur " + host + ":1027");
        } catch (IOException e) {
            System.err.println("Erreur : " + e.getMessage());
        }
    }
}
