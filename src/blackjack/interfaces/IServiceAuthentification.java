package blackjack.interfaces;

import blackjack.model.Utilisateur;


public interface IServiceAuthentification {

    Utilisateur seConnecter(String nomUtilisateur, String motDePasse);

    Utilisateur creerCompte(String nomUtilisateur, String motDePasse);
}