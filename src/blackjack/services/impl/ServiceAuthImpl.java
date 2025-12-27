package blackjack.services.impl;

import blackjack.interfaces.IServiceAuthentification;
import blackjack.interfaces.IServiceDonnees;
import blackjack.model.Utilisateur;

public class ServiceAuthImpl implements IServiceAuthentification {

    private final IServiceDonnees serviceDonnees;

    public ServiceAuthImpl(IServiceDonnees serviceDonnees) {
        this.serviceDonnees = serviceDonnees;
    }

    @Override
    public Utilisateur seConnecter(String nomUtilisateur, String motDePasse) {
        // 1. Essayer de charger l'utilisateur depuis la base de données
        Utilisateur utilisateur = serviceDonnees.chargerUtilisateur(nomUtilisateur);

        // 2. Vérifier si l'utilisateur existe ET si le mot de passe correspond
        if (utilisateur != null && verifierMotDePasse(motDePasse, utilisateur.getMotDePasseHash())) {
            // Succès ! On renvoie l'objet Utilisateur complet
            return utilisateur;
        }

        // 3. Échec (utilisateur non trouvé ou mot de passe incorrect)
        return null;
    }

    @Override
    public Utilisateur creerCompte(String nomUtilisateur, String motDePasse) {
        // 1. Vérifier si l'utilisateur existe déjà
        if (serviceDonnees.chargerUtilisateur(nomUtilisateur) != null) {
            // On ne peut pas créer un compte qui existe déjà
            System.err.println("Erreur : L'utilisateur " + nomUtilisateur + " existe déjà.");
            return null;
        }
        
        // 2. Vérifier que les champs ne sont pas vides
        if (nomUtilisateur == null || nomUtilisateur.trim().isEmpty() ||
            motDePasse == null || motDePasse.trim().isEmpty()) {
            System.err.println("Erreur : Le nom d'utilisateur et le mot de passe ne peuvent pas être vides.");
            return null;
        }


        // 3. Hasher le mot de passe (IMPORTANT POUR LA SÉCURITÉ)
        String motDePasseHash = hasherMotDePasse(motDePasse);

        // (Le constructeur de Utilisateur fixe le solde à 1000)
        Utilisateur nouvelUtilisateur = new Utilisateur(nomUtilisateur, motDePasseHash);

        // 5. Sauvegarder le nouvel utilisateur dans la base de données
        serviceDonnees.sauvegarderUtilisateur(nouvelUtilisateur);

        return nouvelUtilisateur;
    }

    private String hasherMotDePasse(String motDePasse) {
      
        return "hash:" + motDePasse;
    }
    private boolean verifierMotDePasse(String motDePasseFourni, String hashStocke) {
        String hashFourni = "hash:" + motDePasseFourni;
        return hashFourni.equals(hashStocke);
    }
}