/**
 * TP2 – Exercice 2e  –  Processus B  (avec 2 threads)
 *
 * B gère deux threads :
 *   Thread 1 (réception) : reçoit et affiche les messages de A.
 *   Thread 2 (clavier)   : lit le clavier ; "stop" déclenche la fermeture.
 *
 * Compilation : javac Ex2e_ProcessB.java
 * Exécution   : java Ex2e_ProcessB          (lancer avant A)
 */
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class Ex2e_ProcessB {

    private static volatile boolean running = true;

    public static void main(String[] args) {
        try (ServerSocket ss = new ServerSocket(1027)) {
            System.out.println("B en attente sur le port 1027...");
            Socket clientSocket = ss.accept();
            System.out.println("A connecté depuis : "
                    + clientSocket.getInetAddress().getHostAddress());

            // ---- Thread 1 : Réception des messages de A ----
            Thread receptionThread = new Thread(() -> {
                try {
                    BufferedReader in = new BufferedReader(
                            new InputStreamReader(clientSocket.getInputStream()));
                    String line;
                    while (running && (line = in.readLine()) != null) {
                        System.out.println("Reçu de A : " + line);
                    }
                } catch (IOException e) {
                    if (running) System.out.println("Connexion avec A fermée.");
                }
            });
            receptionThread.setDaemon(true);
            receptionThread.start();

            // ---- Thread 2 (principal) : Lecture clavier de B ----
            Scanner sc = new Scanner(System.in);
            System.out.println("Tapez 'stop' pour terminer la communication :");

            while (sc.hasNextLine()) {
                String cmd = sc.nextLine();
                if (cmd.equals("stop")) {
                    System.out.println("Arrêt de B.");
                    break;
                }
            }

            // Fermeture : B prend l'initiative (FIN actif)
            running = false;
            sc.close();
            clientSocket.close();   // EOF déclenché côté A
            System.out.println("Connexion fermée.");

        } catch (IOException e) {
            System.err.println("Erreur : " + e.getMessage());
        }
    }
}
