package blackjack.services.impl;

import blackjack.interfaces.IServiceDonnees;
import blackjack.model.Utilisateur;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ServiceDonneesImpl implements IServiceDonnees {

    // --- Configuration de la Connexion MSSQL ---

    // Connexion au serveur local (localhost) sur le port 1433
    // "encrypt=false" est ajouté pour éviter les problèmes de certificat SSL en local
    private static final String DB_URL = "jdbc:sqlserver://localhost:1433;databaseName=blackjack_db;encrypt=false";
    
    // L'utilisateur et le mot de passe créés dans SSMS
    private static final String DB_USER = "blackjack_user";
    private static final String DB_PASS = "votre_mot_de_passe_securise"; // !! METTEZ VOTRE VRAI MOT DE PASSE ICI !!

    /**
     * Constructeur.
     * Tente de charger le driver JDBC et de créer la table si elle n'existe pas.
     */
    public ServiceDonneesImpl() {
        try {
            // Charge le driver Microsoft JDBC en mémoire
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            System.err.println("ERREUR CRITIQUE : Driver Microsoft SQL Server non trouvé.");
            System.err.println("Veuillez ajouter le fichier 'mssql-jdbc-....jar' au Build Path d'Eclipse !");
            e.printStackTrace();
        }
        
        creerTableSiNonExiste();
    }

    
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    /**
     * Tente de trouver un utilisateur par son nom.
     * (Implémentation du contrat de l'interface)
     */
    @Override
    public Utilisateur chargerUtilisateur(String nomUtilisateur) {
        String sql = "SELECT nomUtilisateur, motDePasseHash, soldeCoins FROM utilisateurs WHERE nomUtilisateur = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nomUtilisateur); // Remplace le "?" par le nom
            ResultSet rs = pstmt.executeQuery();

            // Si on a trouvé un résultat...
            if (rs.next()) {
                // On recrée l'objet Utilisateur depuis la BDD
                return new Utilisateur(
                    rs.getString("nomUtilisateur"),
                    rs.getString("motDePasseHash"),
                    rs.getInt("soldeCoins")
                );
            }
        } catch (SQLException e) {
            System.err.println("Erreur SQL lors du chargement de l'utilisateur: " + e.getMessage());
        }
        return null; // Pas d'utilisateur trouvé
    }

   
    @Override
    public void sauvegarderUtilisateur(Utilisateur utilisateur) {
        // La commande MERGE est la façon standard de faire un "UPSERT" en T-SQL
        String sql = "MERGE INTO utilisateurs AS T " // T = Target (la table)
                   + "USING (VALUES (?, ?, ?)) AS S (nomUtilisateur, motDePasseHash, soldeCoins) " // S = Source (nos données)
                   + "ON (T.nomUtilisateur = S.nomUtilisateur) " // La condition de jointure
                   + "WHEN MATCHED THEN " // Si l'utilisateur existe déjà
                   + "    UPDATE SET T.motDePasseHash = S.motDePasseHash, T.soldeCoins = S.soldeCoins "
                   + "WHEN NOT MATCHED THEN " // Si l'utilisateur n'existe pas
                   + "    INSERT (nomUtilisateur, motDePasseHash, soldeCoins) "
                   + "    VALUES (S.nomUtilisateur, S.motDePasseHash, S.soldeCoins);";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, utilisateur.getNomUtilisateur());
            pstmt.setString(2, utilisateur.getMotDePasseHash());
            pstmt.setInt(3, utilisateur.getSoldeCoins());
            
            pstmt.executeUpdate(); // Exécute l'ordre (INSERT ou UPDATE)
            
        } catch (SQLException e) {
            System.err.println("Erreur SQL lors de la sauvegarde de l'utilisateur: " + e.getMessage());
        }
    }

    /**
     * Méthode privée pour créer la table "utilisateurs"
     * au démarrage si elle n'existe pas.
     */
    private void creerTableSiNonExiste() {
        // Vérifie l'existence de la table avant de la créer
        String sql = "IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='utilisateurs' AND xtype='U') "
                   + "CREATE TABLE utilisateurs ("
                   + " nomUtilisateur VARCHAR(100) NOT NULL PRIMARY KEY,"
                   + " motDePasseHash VARCHAR(255) NOT NULL,"
                   + " soldeCoins INT NOT NULL"
                   + ");";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.execute(sql);
            
        } catch (SQLException e) {
            System.err.println("Erreur SQL lors de la création de la table: " + e.getMessage());
        }
    }
}