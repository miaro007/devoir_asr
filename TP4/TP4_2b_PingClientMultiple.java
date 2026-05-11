/**
 * TP4 – Exercice 2b  –  PingClient multi-machines (25 hôtes)
 *
 * L'utilisateur fournit une adresse IP de base.
 * Le client teste en parallèle 25 machines à partir de cette adresse
 * (addr+0 à addr+24) sur le port 1027.
 *
 * Compilation : javac TP4_2b_PingClientMultiple.java
 * Exécution   : java TP4_2b_PingClientMultiple
 */
import java.net.*;
import java.io.*;
import java.util.Scanner;
import java.util.concurrent.*;

public class TP4_2b_PingClientMultiple {

    private static final int PORT    = 1027;
    private static final int TIMEOUT = 2000; // 2 s par hôte
    private static final int NB_HOSTS = 25;

    public static void main(String[] args) throws InterruptedException {
        Scanner sc = new Scanner(System.in);
        System.out.print("Adresse IP de base (ex: 192.168.1.1) : ");
        String base = sc.nextLine().trim();
        sc.close();

        // Décomposition de l'adresse de base
        String[] parts = base.split("\\.");
        if (parts.length != 4) {
            System.err.println("Adresse IPv4 invalide.");
            return;
        }
        String prefix   = parts[0] + "." + parts[1] + "." + parts[2] + ".";
        int    startOct = Integer.parseInt(parts[3]);

        System.out.printf("Scan de %s%d à %s%d sur le port %d%n",
                prefix, startOct, prefix, startOct + NB_HOSTS - 1, PORT);

        // Pool de threads pour les scans simultanés
        ExecutorService pool = Executors.newFixedThreadPool(NB_HOSTS);
        CountDownLatch  latch = new CountDownLatch(NB_HOSTS);

        for (int i = 0; i < NB_HOSTS; i++) {
            final String addr = prefix + (startOct + i);
            pool.submit(() -> {
                try {
                    pingHost(addr);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();          // attendre la fin de tous les threads
        pool.shutdown();
        System.out.println("Scan terminé.");
    }

    static void pingHost(String addr) {
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress(addr, PORT), TIMEOUT);
            s.setSoTimeout(TIMEOUT);
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(s.getInputStream()));
            System.out.println("[ACTIVE]   " + addr + " → " + in.readLine());
        } catch (IOException e) {
            System.out.println("[INACTIVE] " + addr);
        }
    }
}
