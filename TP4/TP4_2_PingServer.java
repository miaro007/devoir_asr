/**
 * TP4 – Exercice 2a/b  –  PingServer
 *
 * Le serveur écoute sur le port 1027.
 * À chaque connexion, il envoie un message contenant l'heure locale,
 * puis ferme la connexion.
 * Chaque client est géré dans un thread dédié.
 *
 * Compilation : javac TP4_2_PingServer.java
 * Exécution   : java TP4_2_PingServer
 */
import java.net.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TP4_2_PingServer {

    private static final int PORT = 1027;
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        System.out.println("PingServer démarré sur le port " + PORT);

        try (ServerSocket ss = new ServerSocket(PORT)) {
            while (true) {
                Socket client = ss.accept();
                // Un thread par client pour ne pas bloquer les autres
                new Thread(() -> handleClient(client)).start();
            }
        } catch (IOException e) {
            System.err.println("Erreur serveur : " + e.getMessage());
        }
    }

    private static void handleClient(Socket client) {
        String clientIp = client.getInetAddress().getHostAddress();
        System.out.println("Requête de : " + clientIp);

        try (PrintWriter out = new PrintWriter(client.getOutputStream(), true)) {
            String msg = "Machine active – heure locale : "
                         + LocalDateTime.now().format(FMT);
            out.println(msg);
        } catch (IOException e) {
            System.err.println("Erreur avec " + clientIp + " : " + e.getMessage());
        } finally {
            try { client.close(); } catch (IOException ignored) {}
        }
    }
}
