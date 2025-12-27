module projet_java {

    // 1. Requis pour l'interface graphique JavaFX
    requires javafx.controls;
    requires javafx.graphics;

    // 2. Requis pour la connexion à la base de données (JDBC)
    requires java.sql;

    // 3. Ouvre le package UI (la vue) à JavaFX
    // (Ceci remplace votre ancien "opens app to javafx.graphics;")
    opens blackjack.ui to javafx.graphics;

    // 4. (Optionnel) Ouvre les modèles si vous utilisez FXML
    // opens blackjack.model to javafx.fxml;
}