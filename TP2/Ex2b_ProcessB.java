/**
 * TP2 – Exercice 2b  –  Processus B  (même machine)
 *
 * B attend A sur le port 1027, affiche les chaînes reçues.
 * S'arrête quand A envoie "stop" ou ferme la connexion.
 *
 * Compilation : javac Ex2b_ProcessB.java
 * Exécution   : java Ex2b_ProcessB          (lancer B avant A)
 */
import java.net.*;
import java.io.*;

public class Ex2b_ProcessB {
    public static void main(String[] args) {
        try (ServerSocket ss = new ServerSocket(1027)) {
            System.out.println("B en attente sur le port 1027...");
            try (
                Socket         socket = ss.accept();
                BufferedReader in     = new BufferedReader(
                                            new InputStreamReader(socket.getInputStream()))
            ) {
                System.out.println("A connecté depuis : " + socket.getInetAddress());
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
