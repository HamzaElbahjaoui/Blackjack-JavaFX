package blackjack.interfaces;

import blackjack.model.Carte;
import java.util.List;

public interface IMainJoueur {

    void ajouterCarte(Carte carte);

    int getValeur();

    List<Carte> getCartes();

    void vider();
    
    boolean isBlackjack();

    boolean isBust();
}