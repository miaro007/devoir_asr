/**
 * TP2 – Exercice 1b
 * Lit deux noms de fichiers au clavier (in et out).
 * Copie le contenu du fichier "in" dans le fichier "out"
 * en utilisant PrintStream.
 *
 * Compilation : javac Ex1b_FileCopy.java
 * Exécution   : java Ex1b_FileCopy
 */
import java.util.Scanner;
import java.io.*;

public class Ex1b_FileCopy {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Fichier source (in)  : ");
        String in  = sc.nextLine().trim();

        System.out.print("Fichier destination (out) : ");
        String out = sc.nextLine().trim();
        sc.close();

        try (
            BufferedReader reader = new BufferedReader(new FileReader(in));
            PrintStream    ps     = new PrintStream(new FileOutputStream(out))
        ) {
            String line;
            while ((line = reader.readLine()) != null) {
                ps.println(line);
            }
            System.out.println("Copie terminée : " + in + " --> " + out);

        } catch (FileNotFoundException e) {
            System.err.println("Fichier introuvable : " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Erreur d'E/S : " + e.getMessage());
        }
    }
}
