/**
 * TP4 – Exercice 4  –  Client Proxy
 *
 * Le client se connecte au serveur proxy (port 1026) et envoie des commandes.
 *
 * Protocole :
 *   CHECK <ip>   → demande au proxy de vérifier si la machine <ip> est active
 *   stop         → déconnexion
 *
 * Compilation : javac TP4_4_ProxyClient.java
 * Exécution   : java TP4_4_ProxyClient [ip_du_proxy]
 *               Exemple : java TP4_4_ProxyClient 192.168.1.1
 */
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class TP4_4_ProxyClient {

    private static final int PROXY_PORT = 1026;

    public static void main(String[] args) {
        String proxyHost = (args.length > 0) ? args[0] : "localhost";

        System.out.println("=== Client Proxy ===");
        System.out.println("Connexion au proxy " + proxyHost + ":" + PROXY_PORT + "...");

        try (
            Socket         socket = new Socket(proxyHost, PROXY_PORT);
            PrintWriter    out    = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in     = new BufferedReader(
                                       new InputStreamReader(socket.getInputStream()));
            Scanner        sc     = new Scanner(System.in)
        ) {
            System.out.println("Connecté.");
            System.out.println("Commandes disponibles :");
            System.out.println("  CHECK <ip>   – vérifier si une machine est active");
            System.out.println("  stop         – quitter");
            System.out.println();

            while (sc.hasNextLine()) {
                String cmd = sc.nextLine().trim();

                if (cmd.isEmpty()) continue;

                if (cmd.equals("stop")) {
                    System.out.println("Déconnexion.");
                    break;
                }

                // Envoi de la commande au proxy
                out.println(cmd);

                // Lecture de la réponse
                String response = in.readLine();
                System.out.println("→ " + response);
            }

        } catch (ConnectException e) {
            System.err.println("Impossible de joindre le proxy "
                    + proxyHost + ":" + PROXY_PORT);
        } catch (IOException e) {
            System.err.println("Erreur : " + e.getMessage());
        }
    }
}
