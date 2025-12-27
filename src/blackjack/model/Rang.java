package blackjack.model;

public enum Rang {
    DEUX(2),
    TROIS(3),
    QUATRE(4),
    CINQ(5),
    SIX(6),
    SEPT(7),
    HUIT(8),
    NEUF(9),
    DIX(10),
    VALET(10), // Valet vaut 10
    DAME(10),  // Dame vaut 10
    ROI(10),   // Roi vaut 10
    AS(11);    // As vaut 11 par défaut (sera géré comme 1 si nécessaire)

    private final int valeur;

    Rang(int valeur) {
        this.valeur = valeur;
    }

    public int getValeur() {
        return this.valeur;
    }
}