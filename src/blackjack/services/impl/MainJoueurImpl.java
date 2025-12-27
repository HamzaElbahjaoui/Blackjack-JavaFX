package blackjack.services.impl;

import blackjack.interfaces.IMainJoueur;
import blackjack.model.Carte;
import blackjack.model.Rang;

import java.util.ArrayList;
import java.util.List;

public class MainJoueurImpl implements IMainJoueur {

  
    private List<Carte> cartes;

    public MainJoueurImpl() {
        // Crée une liste vide
        this.cartes = new ArrayList<>();
    }
    @Override
    public void ajouterCarte(Carte carte) {
        this.cartes.add(carte);
    }
    @Override
    public int getValeur() {
        int valeurTotale = 0;
        int nombreAs = 0;

        for (Carte carte : this.cartes) {
            valeurTotale += carte.getValeur();
            if (carte.getRang() == Rang.AS) {
                nombreAs++;
            }
        }

        while (valeurTotale > 21 && nombreAs > 0) {
            valeurTotale -= 10;
            nombreAs--;
        }

        return valeurTotale;
    }
    @Override
    public List<Carte> getCartes() {
        return new ArrayList<>(this.cartes);
    }
    @Override
    public void vider() {
        this.cartes.clear();
    }

    @Override
    public boolean isBlackjack() {
        // Un Blackjack c'est : 2 cartes exactement ET un score de 21
        return this.cartes.size() == 2 && this.getValeur() == 21;
    }

    @Override
    public boolean isBust() {
        return this.getValeur() > 21;
    }
}