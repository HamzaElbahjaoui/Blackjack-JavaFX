package blackjack.interfaces;

import blackjack.model.Carte;

public interface IPaquet {

    void melanger();

    Carte tirerCarte();

    int cartesRestantes();

	void reinitialiserEtMelanger();
}