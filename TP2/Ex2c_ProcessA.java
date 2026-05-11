/**
 * TP2 – Exercice 2c  –  Processus A  (machines différentes)
 *
 * A se connecte à B en utilisant l'adresse IP passée en argument.
 *
 * Compilation : javac Ex2c_ProcessA.java
 * Exécution   : java Ex2c_ProcessA <ip_de_B>
 *               Exemple : java Ex2c_ProcessA 192.168.1.10
 */
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class Ex2c_ProcessA {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage : java Ex2c_ProcessA <ip_de_B>");
            System.exit(1);
        }
        String host = args[0];

        try (
            Socket      socket = new Socket(host, 1027);
            PrintWriter out    = new PrintWriter(socket.getOutputStream(), true);
            Scanner     sc     = new Scanner(System.in)
        ) {
            System.out.println("Connecté à B (" + host + ":1027).");
            System.out.println("Tapez des messages (stop pour quitter) :");

            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                out.println(line);
                if (line.equals("stop")) {
                    System.out.println("Arrêt de A.");
                    break;
                }
            }

        } catch (ConnectException e) {
            System.err.println("Connexion refusée. Vérifiez que B tourne sur " + host + ":1027");
        } catch (IOException e) {
            System.err.println("Erreur : " + e.getMessage());
        }
    }
}
