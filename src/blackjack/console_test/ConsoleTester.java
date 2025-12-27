package blackjack.console_test; // Mettez-le dans un nouveau package

import blackjack.interfaces.IMainJoueur;
import blackjack.interfaces.IMoteurJeu;
import blackjack.interfaces.IServiceAuthentification;
import blackjack.interfaces.IServiceDonnees;
import blackjack.model.Carte;
import blackjack.model.Utilisateur;
import blackjack.services.impl.MoteurJeuImpl;
import blackjack.services.impl.ServiceAuthImpl;
import blackjack.services.impl.ServiceDonneesImpl;

import java.util.Scanner;

/**
 * Classe temporaire pour tester TOUTE la logique de l'application
 * dans la console, avant de construire l'interface JavaFX.
 */
public class ConsoleTester {

    // Les services (le "cerveau" de l'application)
    private static IServiceDonnees serviceDonnees;
    private static IServiceAuthentification serviceAuth;
    private static IMoteurJeu moteurJeu;

    // L'outil pour lire les entrées de la console
    private static Scanner scanner = new Scanner(System.in);

    /**
     * Point d'entrée du testeur console.
     */
    public static void main(String[] args) {
        System.out.println("--- DÉMARRAGE DU TESTEUR BLACKJACK ---");
        
        // 1. Initialiser tous les services (exactement comme MainApp le fera)
        try {
            serviceDonnees = new ServiceDonneesImpl();
            serviceAuth = new ServiceAuthImpl(serviceDonnees);
            moteurJeu = new MoteurJeuImpl(serviceDonnees);
            System.out.println("Services initialisés. Connexion à SQL Server... OK.");
        } catch (Exception e) {
            System.err.println("ERREUR CRITIQUE PENDANT L'INITIALISATION :");
            e.printStackTrace();
            return;
        }

        // 2. Lancer la boucle d'authentification
        Utilisateur joueurConnecte = gererAuthentification();
        if (joueurConnecte == null) {
            System.out.println("Au revoir !");
            return;
        }

        // 3. Lancer la boucle de jeu principale
        moteurJeu.setJoueurConnecte(joueurConnecte);
        boucleDeJeu();

        System.out.println("--- FIN DU TESTEUR ---");
        scanner.close();
    }

    /**
     * Gère la connexion ou la création de compte.
     */
    private static Utilisateur gererAuthentification() {
        while (true) {
            System.out.println("\n[1] Se connecter");
            System.out.println("[2] Créer un compte");
            System.out.print("Votre choix : ");
            String choix = scanner.nextLine();

            System.out.print("Nom d'utilisateur : ");
            String user = scanner.nextLine();
            System.out.print("Mot de passe : ");
            String pass = scanner.nextLine();

            if (choix.equals("1")) {
                Utilisateur u = serviceAuth.seConnecter(user, pass);
                if (u != null) {
                    System.out.println("Connexion réussie ! Bienvenue, " + u.getNomUtilisateur());
                    return u;
                } else {
                    System.err.println("Échec de la connexion. Utilisateur ou mot de passe incorrect.");
                }
            } else if (choix.equals("2")) {
                Utilisateur u = serviceAuth.creerCompte(user, pass);
                if (u != null) {
                    System.out.println("Compte créé avec succès ! Solde de départ : " + u.getSoldeCoins());
                    return u;
                } else {
                    System.err.println("Échec de la création. Cet utilisateur existe peut-être déjà.");
                }
            }
        }
    }

    /**
     * Boucle de jeu principale (Miser, Jouer).
     */
    private static void boucleDeJeu() {
        while (true) {
            System.out.println("\n----------------- NOUVELLE MAIN -----------------");
            System.out.println("Votre solde actuel : " + moteurJeu.getSoldeActuel() + " coins.");
            System.out.print("Placez votre mise (ou '0' pour quitter) : ");
            
            int mise = scanner.nextInt();
            scanner.nextLine(); // Consomme le "Entrée"
            
            if (mise <= 0) break; // Quitter

            if (!moteurJeu.placerMise(mise)) {
                System.err.println(moteurJeu.getMessageEtatJeu());
                continue; // Recommence la boucle de mise
            }

            // Démarrer la main
            moteurJeu.demarrerNouvelleMain();
            jouerMain(); // Gère la partie (piocher/rester)
            
            // Afficher le résultat final
            System.out.println("--- RÉSULTAT ---");
            System.out.println(moteurJeu.getMessageEtatJeu());
            afficherMain(moteurJeu.getMainCroupier(), "Croupier (Final)");
            afficherMain(moteurJeu.getMainJoueur(), "Joueur (Final)");
        }
    }

    /**
     * Gère le tour du joueur (Piocher / Rester).
     */
    private static void jouerMain() {
        // Boucle tant que c'est le tour du joueur
        while (true) {
            System.out.println("\n--- VOTRE TOUR ---");
            afficherMain(moteurJeu.getMainCroupier(), "Croupier"); // N'affiche que la 1ère carte
            afficherMain(moteurJeu.getMainJoueur(), "Joueur");
            
            System.out.print("[P] Piocher (Hit) ou [R] Rester (Stand) ? ");
            String choix = scanner.nextLine().toUpperCase();
            
            if (choix.equals("P")) {
                moteurJeu.actionPiocher();
                if (moteurJeu.getMainJoueur().isBust()) {
                    System.err.println("Vous avez dépassé 21 ! PERDU.");
                    break; // Sort de la boucle "jouerMain"
                }
            } else if (choix.equals("R")) {
                moteurJeu.actionRester(); // Le croupier joue
                break; // Sort de la boucle "jouerMain"
            }
        }
    }

    /**
     * Outil pour afficher une main dans la console.
     */
    private static void afficherMain(IMainJoueur main, String nom) {
        System.out.print("  " + nom + " : ");
        StringBuilder cartesStr = new StringBuilder();
        int valeur = 0;
        
        // Logique spéciale pour le croupier (cacher la 2ème carte)
        if (nom.equals("Croupier") && main.getCartes().size() == 2) {
            cartesStr.append(main.getCartes().get(0).toString());
            cartesStr.append(" | [CARTE CACHÉE]");
            valeur = main.getCartes().get(0).getValeur();
        } else {
            // Affichage normal
            for (Carte c : main.getCartes()) {
                cartesStr.append(c.toString()).append(" | ");
            }
            valeur = main.getValeur();
        }
        
        System.out.println(cartesStr.toString() + " (Score: " + valeur + ")");
    }
}