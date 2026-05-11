/**
 * TP2 – Exercice 2b  –  Processus A  (même machine)
 *
 * A se connecte à B (localhost:1027), lit des chaînes au clavier
 * et les envoie à B. La communication s'arrête quand A tape "stop".
 *
 * Protocole de terminaison (question 2a) :
 *   1. A tape "stop" → envoie "stop" à B, puis ferme la connexion (FIN actif).
 *   2. B lit "stop" (ou détecte EOF) → ferme la connexion (FIN passif).
 *
 * Compilation : javac Ex2b_ProcessA.java
 * Exécution   : java Ex2b_ProcessA          (lancer B avant A)
 */
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class Ex2b_ProcessA {
    public static void main(String[] args) {
        try (
            Socket     socket = new Socket("localhost", 1027);
            PrintWriter out   = new PrintWriter(socket.getOutputStream(), true);
            Scanner    sc     = new Scanner(System.in)
        ) {
            System.out.println("Connecté à B (localhost:1027).");
            System.out.println("Tapez des messages (stop pour quitter) :");

            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                out.println(line);          // envoi à B
                if (line.equals("stop")) {
                    System.out.println("Arrêt de A.");
                    break;
                }
            }

        } catch (ConnectException e) {
            System.err.println("Impossible de se connecter à B. Lancez d'abord Ex2b_ProcessB.");
        } catch (IOException e) {
            System.err.println("Erreur : " + e.getMessage());
        }
    }
}
