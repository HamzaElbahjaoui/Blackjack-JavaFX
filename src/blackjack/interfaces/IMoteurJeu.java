package blackjack.interfaces;

import blackjack.model.Utilisateur;

public interface IMoteurJeu {

    void setJoueurConnecte(Utilisateur utilisateur);

    boolean placerMise(int montant);

    void demarrerNouvelleMain();

    void actionPiocher();

    void actionRester();

    int getSoldeActuel();

    IMainJoueur getMainJoueur();

    IMainJoueur getMainCroupier();
   
    String getMessageEtatJeu();
}