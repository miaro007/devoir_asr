/**
 * TP4 – Exercice 3  –  PingServer continu
 *
 * À partir de la première requête, le serveur envoie régulièrement
 * un message toutes les 2 secondes au client jusqu'à déconnexion.
 * Multi-clients grâce à un thread par connexion.
 *
 * Compilation : javac TP4_3_PingServerContinuous.java
 * Exécution   : java TP4_3_PingServerContinuous
 */
import java.net.*;
import java.io.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class TP4_3_PingServerContinuous {

    private static final int PORT     = 1027;
    private static final int INTERVAL = 2000; // 2 s entre chaque message
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public static void main(String[] args) {
        System.out.println("PingServer continu démarré sur le port " + PORT);

        try (ServerSocket ss = new ServerSocket(PORT)) {
            while (true) {
                Socket client = ss.accept();
                System.out.println("Nouveau client : "
                        + client.getInetAddress().getHostAddress());
                new Thread(() -> handleClient(client)).start();
            }
        } catch (IOException e) {
            System.err.println("Erreur serveur : " + e.getMessage());
        }
    }

    private static void handleClient(Socket client) {
        String ip = client.getInetAddress().getHostAddress();
        try (PrintWriter out = new PrintWriter(client.getOutputStream(), true)) {
            while (!client.isClosed()) {
                out.println("Heure serveur : " + LocalTime.now().format(FMT));
                if (out.checkError()) break;     // client déconnecté
                Thread.sleep(INTERVAL);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException e) {
            // socket fermée par le client (normal)
        } finally {
            System.out.println("Client déconnecté : " + ip);
            try { client.close(); } catch (IOException ignored) {}
        }
    }
}
