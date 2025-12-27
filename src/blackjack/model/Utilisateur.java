package blackjack.model;

public class Utilisateur {

    // --- Attributs ---

    private String nomUtilisateur;
    private String motDePasseHash; // Devrait être un hash sécurisé (ex: BCrypt)
    private int soldeCoins;

    public Utilisateur(String nomUtilisateur, String motDePasseHash) {
        this.nomUtilisateur = nomUtilisateur;
        this.motDePasseHash = motDePasseHash;
        this.soldeCoins = 1000; // Solde de départ pour tout nouveau compte
    }
    
    public Utilisateur(String nomUtilisateur, String motDePasseHash, int soldeCoins) {
        this.nomUtilisateur = nomUtilisateur;
        this.motDePasseHash = motDePasseHash;
        this.soldeCoins = soldeCoins;
    }


    public String getNomUtilisateur() {
        return nomUtilisateur;
    }

    public void setNomUtilisateur(String nomUtilisateur) {
        this.nomUtilisateur = nomUtilisateur;
    }

    public String getMotDePasseHash() {
        return motDePasseHash;
    }

    public void setMotDePasseHash(String motDePasseHash) {
        this.motDePasseHash = motDePasseHash;
    }

    public int getSoldeCoins() {
        return soldeCoins;
    }

    public void setSoldeCoins(int soldeCoins) {
        this.soldeCoins = soldeCoins;
    }


    @Override
    public String toString() {
        return "Utilisateur[" +
                "nom='" + nomUtilisateur + '\'' +
                ", solde=" + soldeCoins +
                ']';
    }
}