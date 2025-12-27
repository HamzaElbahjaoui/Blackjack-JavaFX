package blackjack.interfaces;

import blackjack.model.Utilisateur;

public interface IServiceDonnees {

    Utilisateur chargerUtilisateur(String nomUtilisateur);

    void sauvegarderUtilisateur(Utilisateur utilisateur);
}