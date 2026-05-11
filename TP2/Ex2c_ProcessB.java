/**
 * TP2 – Exercice 2c  –  Processus B  (machines différentes)
 *
 * Identique à Ex2b_ProcessB — écoute sur le port 1027.
 * B accepte n'importe quel hôte (INADDR_ANY par défaut).
 *
 * Compilation : javac Ex2c_ProcessB.java
 * Exécution   : java Ex2c_ProcessB
 */
import java.net.*;
import java.io.*;

public class Ex2c_ProcessB {
    public static void main(String[] args) {
        try (ServerSocket ss = new ServerSocket(1027)) {
            System.out.println("B en attente sur le port 1027 (toutes interfaces)...");
            try (
                Socket         socket = ss.accept();
                BufferedReader in     = new BufferedReader(
                                            new InputStreamReader(socket.getInputStream()))
            ) {
                System.out.println("A connecté depuis : "
                        + socket.getInetAddress().getHostAddress());
                String line;
                while ((line = in.readLine()) != null) {
                    System.out.println("Reçu : " + line);
                    if (line.equals("stop")) break;
                }
                System.out.println("Arrêt de B.");
            }
        } catch (IOException e) {
            System.err.println("Erreur : " + e.getMessage());
        }
    }
}
