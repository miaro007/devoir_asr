/**
 * TP2 – Exercice 1a
 * Lit des chaînes au clavier et les affiche à l'écran.
 * S'arrête à la lecture de "stop".
 *
 * Compilation : javac Ex1a_KeyboardReader.java
 * Exécution   : java Ex1a_KeyboardReader
 */
import java.util.Scanner;

public class Ex1a_KeyboardReader {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("=== Lecteur clavier ===");
        System.out.println("Tapez du texte puis ENTREE. Tapez 'stop' pour quitter.");

        while (sc.hasNextLine()) {
            String line = sc.nextLine();
            System.out.println(">>> " + line);
            if (line.equals("stop")) {
                System.out.println("Arrêt du programme.");
                break;
            }
        }
        sc.close();
    }
}
