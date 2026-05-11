/**
 * TP3 – Exercice 1  –  Serveur TCP multi-clients (Chat)
 *
 * Le serveur écoute sur le port 1027.
 * Chaque message reçu d'un client est diffusé à tous les autres clients.
 *
 * Question 3.1a – Synchronisation des threads :
 *   La liste des clients (PrintWriter) est une CopyOnWriteArrayList thread-safe.
 *   La diffusion (broadcast) itère sur cette liste sans verrou explicite.
 *   Chaque thread client est indépendant ; la liste gère la concurrence.
 *
 * Question 3.1c – Départ d'un client :
 *   Quand la lecture retourne null (client fermé), le ClientHandler supprime
 *   le PrintWriter correspondant de la liste et ferme la socket.
 *
 * Compilation : javac ChatServer.java
 * Exécution   : java ChatServer
 */
import java.net.*;
import java.io.*;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ChatServer {

    /** Liste thread-safe des flux d'écriture vers chaque client connecté */
    private static final List<PrintWriter> clients = new CopyOnWriteArrayList<>();

    public static void main(String[] args) {
        try (ServerSocket ss = new ServerSocket(1027)) {
            System.out.println("Serveur chat démarré sur le port 1027.");
            System.out.println("En attente de clients...");

            while (true) {
                Socket s = ss.accept();
                System.out.println("Nouveau client : " + s.getInetAddress().getHostAddress());
                // Un thread par client
                new Thread(new ClientHandler(s)).start();
            }

        } catch (IOException e) {
            System.err.println("Erreur serveur : " + e.getMessage());
        }
    }

    /**
     * Diffuse un message à tous les clients SAUF l'expéditeur.
     * @param msg    message à diffuser
     * @param sender flux de l'expéditeur (exclu)
     */
    static void broadcast(String msg, PrintWriter sender) {
        for (PrintWriter pw : clients) {
            if (pw != sender) {
                pw.println(msg);
            }
        }
    }

    // -----------------------------------------------------------------------
    /** Gestionnaire d'un client (exécuté dans son propre thread) */
    static class ClientHandler implements Runnable {
        private final Socket     socket;
        private       PrintWriter out;

        ClientHandler(Socket s) throws IOException {
            this.socket = s;
            this.out    = new PrintWriter(s.getOutputStream(), true);
            clients.add(out);   // enregistrement
        }

        @Override
        public void run() {
            try (BufferedReader in = new BufferedReader(
                         new InputStreamReader(socket.getInputStream()))) {

                String line;
                while ((line = in.readLine()) != null) {
                    System.out.println("[" + socket.getInetAddress().getHostAddress()
                            + "] " + line);
                    broadcast(line, out);
                }

            } catch (IOException e) {
                System.out.println("Client déconnecté : "
                        + socket.getInetAddress().getHostAddress());
            } finally {
                // ---- Départ du client (question 3.1c) ----
                clients.remove(out);
                try { socket.close(); } catch (IOException ignored) {}
                System.out.println("Client retiré. Clients restants : " + clients.size());
            }
        }
    }
}
