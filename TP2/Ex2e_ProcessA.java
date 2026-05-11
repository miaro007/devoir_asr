/**
 * TP2 – Exercice 2e  –  Processus A  (avec 2 threads)
 *
 * A et B terminent lorsque B lit "stop" au clavier.
 *
 * Protocole de terminaison (question 2d) :
 *   - B possède 2 threads : un qui reçoit les messages de A (Thread-réception),
 *     un qui lit le clavier (Thread-clavier, thread principal).
 *   - Quand B tape "stop", B ferme la socket → EOF côté A.
 *   - Le Thread de A détecte l'EOF et appelle System.exit().
 *   - A et B se terminent proprement.
 *
 * Compilation : javac Ex2e_ProcessA.java
 * Exécution   : java Ex2e_ProcessA [ip_de_B]   (défaut : localhost)
 */
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class Ex2e_ProcessA {
    public static void main(String[] args) {
        String host = (args.length > 0) ? args[0] : "localhost";

        try {
            Socket      socket = new Socket(host, 1027);
            PrintWriter out    = new PrintWriter(socket.getOutputStream(), true);
            System.out.println("Connecté à B (" + host + ":1027).");
            System.out.println("Tapez des messages. A s'arrête quand B ferme la connexion.");

            // Thread de surveillance : détecte la fermeture par B
            Thread watchdog = new Thread(() -> {
                try {
                    BufferedReader in = new BufferedReader(
                            new InputStreamReader(socket.getInputStream()));
                    // On lit jusqu'à EOF (B ferme la socket)
                    while (in.readLine() != null) { /* ignorer */ }
                } catch (IOException ignored) {}
                System.out.println("\nB a fermé la connexion. Arrêt de A.");
                System.exit(0);
            });
            watchdog.setDaemon(true);
            watchdog.start();

            // Thread principal : lecture clavier et envoi
            Scanner sc = new Scanner(System.in);
            while (sc.hasNextLine() && !socket.isClosed()) {
                String line = sc.nextLine();
                out.println(line);
            }
            sc.close();
            socket.close();

        } catch (ConnectException e) {
            System.err.println("Impossible de joindre B. Lancez Ex2e_ProcessB d'abord.");
        } catch (IOException e) {
            System.err.println("Erreur : " + e.getMessage());
        }
    }
}
