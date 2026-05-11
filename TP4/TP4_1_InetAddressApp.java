/**
 * TP4 – Exercice 1  –  Application InetAddress
 *
 * Affiche l'adresse locale, puis lit des noms de machines au clavier
 * et affiche l'adresse IP correspondante. S'arrête sur "stop".
 *
 * Compilation : javac TP4_1_InetAddressApp.java
 * Exécution   : java TP4_1_InetAddressApp
 */
import java.net.*;
import java.util.Scanner;

public class TP4_1_InetAddressApp {

    public static void main(String[] args) {
        // Affichage de l'adresse locale
        try {
            InetAddress local = InetAddress.getLocalHost();
            System.out.println("=== Adresse de cette machine ===");
            System.out.println("Nom    : " + local.getHostName());
            System.out.println("IP     : " + local.getHostAddress());
        } catch (UnknownHostException e) {
            System.err.println("Impossible d'obtenir l'adresse locale : " + e.getMessage());
        }

        // Résolution interactive de noms
        System.out.println("\nEntrez un nom de machine (stop pour quitter) :");
        Scanner sc = new Scanner(System.in);

        while (sc.hasNextLine()) {
            String name = sc.nextLine().trim();
            if (name.equals("stop")) {
                System.out.println("Arrêt.");
                break;
            }
            if (name.isEmpty()) continue;

            try {
                // Résolution : peut retourner plusieurs adresses
                InetAddress[] addrs = InetAddress.getAllByName(name);
                System.out.println("Adresse(s) pour \"" + name + "\" :");
                for (InetAddress a : addrs) {
                    System.out.println("  " + a.getHostAddress());
                }
            } catch (UnknownHostException e) {
                System.out.println("  Machine inconnue : " + name);
            }
        }
        sc.close();
    }
}
