/**
 * TP4 – Exercice 2a  –  PingClient  (une machine)
 *
 * Le client lit une adresse IP au clavier, envoie une requête au serveur
 * sur le port 1027 et affiche la réponse si la machine est active.
 *
 * Compilation : javac TP4_2a_PingClient.java
 * Exécution   : java TP4_2a_PingClient
 */
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class TP4_2a_PingClient {

    private static final int PORT    = 1027;
    private static final int TIMEOUT = 3000; // 3 secondes

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("=== PingClient ===");
        System.out.println("Entrez une adresse IP (stop pour quitter) :");

        while (sc.hasNextLine()) {
            String addr = sc.nextLine().trim();
            if (addr.equals("stop")) break;
            if (addr.isEmpty()) continue;

            pingHost(addr);
        }
        sc.close();
    }

    static void pingHost(String addr) {
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress(addr, PORT), TIMEOUT);
            s.setSoTimeout(TIMEOUT);
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(s.getInputStream()));
            System.out.println("[ACTIVE] " + addr + " → " + in.readLine());
        } catch (SocketTimeoutException e) {
            System.out.println("[TIMEOUT] " + addr + " ne répond pas.");
        } catch (ConnectException e) {
            System.out.println("[REFUS]   " + addr + " : connexion refusée.");
        } catch (IOException e) {
            System.out.println("[ERREUR]  " + addr + " : " + e.getMessage());
        }
    }
}
