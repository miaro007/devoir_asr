/**
 * TP4 – Exercice 4  –  Serveur Proxy (port 1026)
 *
 * Architecture :
 *   Client → Proxy (port 1026) → Serveurs distants (port 1027)
 *
 * Question 4a – Raisons d'un tel choix :
 *   1. Sécurité / firewall : seul le proxy est exposé à l'extérieur.
 *   2. NAT : les machines internes n'ont pas d'IP publique.
 *   3. Cache : le proxy peut mémoriser les réponses récentes.
 *   4. Contrôle centralisé : journalisation, filtrage, politique d'accès.
 *   5. Réduction du trafic : un seul flux sortant pour N clients.
 *
 * Question 4b – Syntaxe de la requête (protocole texte) :
 *   Client → Proxy : "CHECK <adresse_ip>\n"
 *   Proxy → Client : "ACTIVE: <ip> → <message_serveur>\n"
 *            ou    : "INACTIVE: <ip>\n"
 *            ou    : "ERROR: <raison>\n"
 *
 * Compilation : javac TP4_4_ProxyServer.java
 * Exécution   : java TP4_4_ProxyServer
 */
import java.net.*;
import java.io.*;
import java.util.concurrent.*;

public class TP4_4_ProxyServer {

    private static final int PROXY_PORT  = 1026;  // port d'écoute proxy
    private static final int REMOTE_PORT = 1027;  // port des serveurs distants
    private static final int TIMEOUT     = 3000;  // délai de connexion (ms)

    public static void main(String[] args) {
        System.out.println("Serveur Proxy démarré sur le port " + PROXY_PORT);
        System.out.println("Protocole  : CHECK <ip>");

        ExecutorService pool = Executors.newCachedThreadPool();

        try (ServerSocket ss = new ServerSocket(PROXY_PORT)) {
            while (true) {
                Socket client = ss.accept();
                System.out.println("Client connecté : "
                        + client.getInetAddress().getHostAddress());
                pool.submit(() -> handleClient(client));
            }
        } catch (IOException e) {
            System.err.println("Erreur proxy : " + e.getMessage());
        } finally {
            pool.shutdown();
        }
    }

    /** Traite une session client (peut enchaîner plusieurs requêtes) */
    private static void handleClient(Socket client) {
        String clientIp = client.getInetAddress().getHostAddress();
        try (
            BufferedReader in  = new BufferedReader(
                                     new InputStreamReader(client.getInputStream()));
            PrintWriter    out = new PrintWriter(client.getOutputStream(), true)
        ) {
            String request;
            while ((request = in.readLine()) != null) {
                request = request.trim();
                System.out.println("[Proxy] Requête de " + clientIp + " : " + request);

                if (request.startsWith("CHECK ")) {
                    String targetIp = request.substring(6).trim();
                    String response = pingRemoteMachine(targetIp);
                    out.println(response);

                } else {
                    out.println("ERROR: commande inconnue. Syntaxe : CHECK <ip>");
                }
            }
        } catch (IOException e) {
            System.out.println("Client " + clientIp + " déconnecté.");
        } finally {
            try { client.close(); } catch (IOException ignored) {}
        }
    }

    /** Interroge un serveur distant (port 1027) et retourne le résultat */
    private static String pingRemoteMachine(String ip) {
        try (Socket remote = new Socket()) {
            remote.connect(new InetSocketAddress(ip, REMOTE_PORT), TIMEOUT);
            remote.setSoTimeout(TIMEOUT);
            BufferedReader remoteIn = new BufferedReader(
                    new InputStreamReader(remote.getInputStream()));
            String msg = remoteIn.readLine();
            return "ACTIVE: " + ip + " → " + msg;
        } catch (IOException e) {
            return "INACTIVE: " + ip;
        }
    }
}
