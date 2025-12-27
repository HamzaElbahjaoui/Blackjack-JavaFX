package blackjack.model;

public class Carte {

    private final Rang rang;
    private final Couleur couleur;

    public Carte(Rang rang, Couleur couleur) {
        this.rang = rang;
        this.couleur = couleur;
    }

    public Rang getRang() {
        return rang;
    }

    public Couleur getCouleur() {
        return couleur;
    }

    
    public int getValeur() {
        return rang.getValeur();
    }

   
    @Override
    public String toString() {
        // Utilise les noms des enums (ex: "AS", "PIQUE")
        return rang.name() + " de " + couleur.name();
    }
}