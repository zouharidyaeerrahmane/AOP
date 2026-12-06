package test;

import metier.Compte;
import metier.IMetierBanque;
import metier.MetierBanqueImpl;

import java.util.Scanner;

public class Application {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            new Application().start(scanner);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public void start(Scanner scanner) {
        System.out.println("Démarrage de l'application");
        System.out.println("Code du compte :");
        Long code = scanner.nextLong();
        System.out.println("Solde initial :");
        double solde = scanner.nextDouble();

        IMetierBanque metier = new MetierBanqueImpl();
        metier.addCompte(new Compte(code, solde));

        while (true) {
            System.out.println("Type d'opération (V : versement, R : retrait, quitter) :");
            if (!scanner.hasNext()) {
                break;
            }
            String type = scanner.next();
            if ("quitter".equalsIgnoreCase(type)) {
                break;
            }
            if (!"V".equalsIgnoreCase(type) && !"R".equalsIgnoreCase(type)) {
                System.out.println("Opération inconnue");
                continue;
            }

            try {
                System.out.println("Montant de l'opération :");
                double montant = scanner.nextDouble();
                if ("V".equalsIgnoreCase(type)) {
                    metier.verser(code, montant);
                } else {
                    metier.retirer(code, montant);
                }
                System.out.println(metier.consulter(code));
            } catch (RuntimeException e) {
                System.out.println(e.getMessage());
            }
        }
        System.out.println("Fin de l'application");
    }
}
