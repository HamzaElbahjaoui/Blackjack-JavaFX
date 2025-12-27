package blackjack.services.impl;

import blackjack.interfaces.IMainJoueur;
import blackjack.interfaces.IMoteurJeu;
import blackjack.interfaces.IPaquet;
import blackjack.interfaces.IServiceDonnees;
import blackjack.model.Utilisateur;

public class MoteurJeuImpl implements IMoteurJeu {

    // --- Services et Composants ---
    private final IServiceDonnees serviceDonnees;
    private final IPaquet paquet;
    private final IMainJoueur mainJoueur;
    private final IMainJoueur mainCroupier;

    // --- État du jeu ---
    private Utilisateur joueurConnecte;
    private int miseActuelle;
    private String messageEtatJeu;
    private boolean tourDuJoueur;

    public MoteurJeuImpl(IServiceDonnees serviceDonnees) {
        this.serviceDonnees = serviceDonnees;
        
        // Crée les composants du jeu
        this.paquet = new PaquetImpl(); // Crée un paquet de 52 cartes et le mélange
        this.mainJoueur = new MainJoueurImpl();
        this.mainCroupier = new MainJoueurImpl();
        
        // Initialise l'état
        this.miseActuelle = 0;
        this.tourDuJoueur = false; // Le jeu n'a pas commencé
        this.messageEtatJeu = "Veuillez placer une mise pour commencer.";
    }

    @Override
    public void setJoueurConnecte(Utilisateur utilisateur) {
        this.joueurConnecte = utilisateur;
    }

    @Override
    public int getSoldeActuel() {
        if (this.joueurConnecte != null) {
            return this.joueurConnecte.getSoldeCoins();
        }
        return 0;
    }

    @Override
    public boolean placerMise(int montant) {
        if (montant <= 0) {
            this.messageEtatJeu = "La mise doit être positive.";
            return false;
        }
        if (montant > this.joueurConnecte.getSoldeCoins()) {
            this.messageEtatJeu = "Solde insuffisant.";
            return false;
        }

        this.miseActuelle = montant;
        this.joueurConnecte.setSoldeCoins(this.joueurConnecte.getSoldeCoins() - montant);
        this.messageEtatJeu = "Mise de " + montant + " acceptée.";
        
        this.serviceDonnees.sauvegarderUtilisateur(this.joueurConnecte);
        return true;
    }

    @Override
    public void demarrerNouvelleMain() {
        // 1. Vider les mains
        this.mainJoueur.vider();
        this.mainCroupier.vider();
        this.tourDuJoueur = true;
        this.messageEtatJeu = "À vous de jouer !";

        if (this.paquet.cartesRestantes() < 20) {
            System.out.println("Moins de 20 cartes, nouveau paquet mélangé.");
            this.paquet.reinitialiserEtMelanger(); // Méthode de PaquetImpl
        }

        this.mainJoueur.ajouterCarte(this.paquet.tirerCarte());
        this.mainCroupier.ajouterCarte(this.paquet.tirerCarte()); // 1ère carte Croupier
        this.mainJoueur.ajouterCarte(this.paquet.tirerCarte());
        this.mainCroupier.ajouterCarte(this.paquet.tirerCarte()); // 2ème carte Croupier

        // 3. Vérifier les Blackjacks naturels
        if (this.mainJoueur.isBlackjack()) {
            this.tourDuJoueur = false;
            if (this.mainCroupier.isBlackjack()) {
                // Égalité
                finaliserMain("EGALITE");
            } else {
                // Le joueur gagne
                finaliserMain("BLACKJACK");
            }
        }
    }

    @Override
    public void actionPiocher() {
        if (!this.tourDuJoueur) return;

        this.mainJoueur.ajouterCarte(this.paquet.tirerCarte());

        // Vérifier si le joueur a dépassé 21
        if (this.mainJoueur.isBust()) {
            this.tourDuJoueur = false;
            finaliserMain("PERDU");
        } else {
            this.messageEtatJeu = "Vous avez pioché. Score : " + this.mainJoueur.getValeur();
        }
    }

    @Override
    public void actionRester() {
        if (!this.tourDuJoueur) return;
        
        this.tourDuJoueur = false;
        jouerTourCroupier();
    }

    private void jouerTourCroupier() {
        // Le croupier pioche tant que son score est 16 ou moins
        while (this.mainCroupier.getValeur() < 17) {
            this.mainCroupier.ajouterCarte(this.paquet.tirerCarte());
        }

        // Le tour du croupier est fini, on détermine le gagnant
        determinerGagnant();
    }

    
    private void determinerGagnant() {
        int scoreJoueur = this.mainJoueur.getValeur();
        int scoreCroupier = this.mainCroupier.getValeur();

        if (this.mainCroupier.isBust()) {
            finaliserMain("GAGNE");
        } else if (scoreJoueur > scoreCroupier) {
            finaliserMain("GAGNE");
        } else if (scoreCroupier > scoreJoueur) {
            finaliserMain("PERDU");
        } else {
            // Égalité (push)
            finaliserMain("EGALITE");
        }
    }

    private void finaliserMain(String resultat) {
        int soldeActuel = this.joueurConnecte.getSoldeCoins();
        int gainNet = 0; // Ce qu'on ajoute au solde (peut être 0)

        switch (resultat) {
            case "BLACKJACK":
                // Paie 3:2 (mise * 1.5) + la mise de départ
                int gainBlackjack = (int) (this.miseActuelle * 1.5);
                gainNet = this.miseActuelle + gainBlackjack; // Total récupéré
                this.messageEtatJeu = "BLACKJACK ! Vous gagnez " + gainBlackjack + " !";
                break;
                
            case "GAGNE":
                // Paie 1:1 (mise * 1) + la mise de départ
                gainNet = this.miseActuelle * 2; // Total récupéré
                this.messageEtatJeu = "Vous gagnez ! (Score " + this.mainJoueur.getValeur() + 
                                       " vs " + this.mainCroupier.getValeur() + ")";
                break;
                
            case "PERDU":
                // Aucun gain, la mise est perdue
                gainNet = 0;
                this.messageEtatJeu = "Vous avez perdu. (Score " + this.mainJoueur.getValeur() + 
                                       " vs " + this.mainCroupier.getValeur() + ")";
                break;
                
            case "EGALITE":
                // Récupère la mise
                gainNet = this.miseActuelle;
                this.messageEtatJeu = "Égalité. (Score " + this.mainJoueur.getValeur() + ")";
                break;
        }

        this.joueurConnecte.setSoldeCoins(soldeActuel + gainNet);
        
        this.serviceDonnees.sauvegarderUtilisateur(this.joueurConnecte);
        
        // 3. Réinitialiser la mise
        this.miseActuelle = 0;
    }

    @Override
    public IMainJoueur getMainJoueur() {
        return this.mainJoueur;
    }

    @Override
    public IMainJoueur getMainCroupier() {
        return this.mainCroupier;
    }

    @Override
    public String getMessageEtatJeu() {
        return this.messageEtatJeu;
    }
}