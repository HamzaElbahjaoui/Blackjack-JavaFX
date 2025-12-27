package blackjack.ui;

import java.util.ArrayList;
import java.util.List;

import blackjack.interfaces.IMoteurJeu;
// Imports pour la logique du jeu (interfaces et modèles)
import blackjack.interfaces.IServiceAuthentification;
import blackjack.interfaces.IServiceDonnees;
import blackjack.model.Carte;
import blackjack.model.Utilisateur;
import blackjack.services.impl.MoteurJeuImpl;
import blackjack.services.impl.ServiceAuthImpl;
import blackjack.services.impl.ServiceDonneesImpl;
import javafx.animation.FadeTransition;
// Imports JavaFX pour les layouts, animations et images
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane; // Utilise AnchorPane pour le positionnement
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.scene.layout.HBox;
import javafx.scene.layout.HBox;
import javafx.geometry.Pos;

public class MainApp extends Application {

    private Stage primaryStage;
    
    private static final double APP_WIDTH = 1280;
    private static final double APP_HEIGHT = 720; 

    
    private IServiceDonnees serviceDonnees;
    private IServiceAuthentification serviceAuth;
    private IMoteurJeu moteurJeu;

    
    private int miseEnCours = 0;
   
    private static final double CARD_SPACING = 40;
  
    private static final double PACK_X = 1340;
    private static final double PACK_Y = 250;      
    private static final double DEALER_HAND_START_X = 920; // X de départ de la main du croupier
    private static final double DEALER_HAND_Y = 225;       // Y de la main du croupier
    
    private static final double PLAYER_HAND_START_X = 919; // X de départ de la main du joueur
    private static final double PLAYER_HAND_Y = 654;       // Y de la main du joueur

    private List<ImageView> joueurCardsViews = new ArrayList<>();
    private List<ImageView> croupierCardsViews = new ArrayList<>();
    
    private AnchorPane cardsLayer; 

   
    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.primaryStage.setTitle("Blackjack Casino");


        this.primaryStage.setFullScreen(true); 

     
        initialiserServices();
        
    
        afficherEcranConnexion();
    }

  
    private void initialiserServices() {
        this.serviceDonnees = new ServiceDonneesImpl();
        this.serviceAuth = new ServiceAuthImpl(this.serviceDonnees);
        this.moteurJeu = new MoteurJeuImpl(this.serviceDonnees);
    }
    
    
    
    
    private ImageView creerChipView(String nomFichier, int valeur, Label labelMise) {
        Image img = new Image(getClass().getResourceAsStream("/chips/" + nomFichier));
        ImageView imgView = new ImageView(img);
        imgView.setFitHeight(150); // Une hauteur de 50px
        imgView.setPreserveRatio(true);
        
        // Logique de clic
        imgView.setOnMouseClicked(e -> ajouterMise(valeur, labelMise));
        
        // Effet visuel au survol
        imgView.setOnMouseEntered(e -> {
            imgView.setEffect(new javafx.scene.effect.DropShadow(10, Color.WHITE));
            imgView.getScene().setCursor(javafx.scene.Cursor.HAND);
        });
        imgView.setOnMouseExited(e -> {
            imgView.setEffect(null);
            imgView.getScene().setCursor(javafx.scene.Cursor.DEFAULT);
        });
        
        return imgView;
    }

    private void ajouterMise(int valeur, Label labelMise) {
        this.miseEnCours += valeur;
        labelMise.setText("Mise : " + this.miseEnCours);
    }

    public void afficherEcranConnexion() {
     
        StackPane rootLayout = new StackPane();

       
        Image backgroundImage = new Image(getClass().getResourceAsStream("/blackjack_splash.jpg")); 
        ImageView backgroundView = new ImageView(backgroundImage);
        backgroundView.fitWidthProperty().bind(primaryStage.widthProperty());
        backgroundView.fitHeightProperty().bind(primaryStage.heightProperty());
        backgroundView.setPreserveRatio(false);

        VBox loginPanel = new VBox(15); // 15px d'espacement vertical
        loginPanel.setAlignment(Pos.CENTER);
        loginPanel.setPadding(new Insets(30));
        
        loginPanel.setId("login-panel"); 
        loginPanel.setMaxWidth(400);
        Label titre = new Label("BLACKJACK CASINO");
        titre.setId("login-title"); 

        Label labelUser = new Label("Utilisateur");
        labelUser.getStyleClass().add("login-label"); 
        TextField userTextField = new TextField();
        userTextField.getStyleClass().add("login-field"); // Classe CSS
        userTextField.setPromptText("Entrez votre nom");

        Label labelPass = new Label("Mot de passe");
        labelPass.getStyleClass().add("login-label");
        PasswordField pwBox = new PasswordField();
        pwBox.getStyleClass().add("login-field");
        pwBox.setPromptText("Entrez votre mot de passe");

        Button btnLogin = new Button("Se connecter");
        btnLogin.getStyleClass().add("login-button"); // Classe CSS
        btnLogin.setMaxWidth(Double.MAX_VALUE); 

        Button btnRegister = new Button("Créer un compte");
        btnRegister.getStyleClass().add("login-button");
        btnRegister.setMaxWidth(Double.MAX_VALUE);

        Label messageAction = new Label();
        messageAction.setId("message-action"); // ID pour le CSS

        loginPanel.getChildren().addAll(titre, labelUser, userTextField, labelPass, pwBox, btnLogin, btnRegister, messageAction);

        AnchorPane anchor = new AnchorPane();
        // Colle le panneau à 50px du bord droit
        AnchorPane.setRightAnchor(loginPanel, 50.0); 
        // Centre verticalement
        AnchorPane.setTopAnchor(loginPanel, 0.0);
        AnchorPane.setBottomAnchor(loginPanel, 0.0);
        anchor.getChildren().add(loginPanel);
      
        rootLayout.getChildren().addAll(backgroundView, anchor);
        
        // --- 6. Logique des boutons (inchangée) ---
        btnLogin.setOnAction(e -> {
            String user = userTextField.getText();
            String pass = pwBox.getText();
            Utilisateur utilisateur = serviceAuth.seConnecter(user, pass);
            
            if (utilisateur != null) {
                afficherEcranJeu(utilisateur);
            } else {
                messageAction.setText("Nom ou mot de passe incorrect.");
            }
        });
        
        btnRegister.setOnAction(e -> {
            String user = userTextField.getText();
            String pass = pwBox.getText();
            Utilisateur nouvelUtilisateur = serviceAuth.creerCompte(user, pass);
            
            if (nouvelUtilisateur != null) {
                afficherEcranJeu(nouvelUtilisateur);
            } else {
                messageAction.setText("Échec : l'utilisateur existe déjà.");
            }
        });

        loginPanel.setOpacity(0); // Commence invisible
        FadeTransition ft = new FadeTransition(Duration.millis(1000), loginPanel);
        ft.setToValue(1.0); // Devient visible en 1 seconde
        ft.play();

        Scene scene = new Scene(rootLayout); 
        
        // CHARGE LE FICHIER CSS
        scene.getStylesheets().add(getClass().getResource("/styles/login.css").toExternalForm());
        
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public void afficherEcranJeu(Utilisateur utilisateur) {
        
        moteurJeu.setJoueurConnecte(utilisateur);

        // --- Layout principal et Fond (inchangé) ---
        AnchorPane rootLayout = new AnchorPane();
        Image backgroundImage = new Image(getClass().getResourceAsStream("/blackjack_table.jpg"));
        BackgroundSize backgroundSize = new BackgroundSize(100, 100, true, true, false, true);
        BackgroundImage background = new BackgroundImage(backgroundImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, backgroundSize);
        rootLayout.setBackground(new Background(background));

        cardsLayer = new AnchorPane();
        rootLayout.getChildren().add(cardsLayer);
        AnchorPane.setTopAnchor(cardsLayer, 0.0);
        AnchorPane.setLeftAnchor(cardsLayer, 0.0);
        AnchorPane.setRightAnchor(cardsLayer, 0.0);
        AnchorPane.setBottomAnchor(cardsLayer, 0.0);

       
        HBox playerNameBox = new HBox(); // Le conteneur
        playerNameBox.getStyleClass().add("glowing-frame"); // Applique le style de cadre

        Label labelBienvenue = new Label("Joueur : " + utilisateur.getNomUtilisateur());
        labelBienvenue.getStyleClass().add("glowing-frame-text"); // Applique le style de texte

        playerNameBox.getChildren().add(labelBienvenue); // Met le texte dans le cadre
        AnchorPane.setTopAnchor(playerNameBox, 670.0); 
        AnchorPane.setLeftAnchor(playerNameBox, 700.0);
        
     // --- NOUVEL AFFICHAGE DU SOLDE ---
        HBox soldeBox = new HBox(10); // 10px d'espacement
        soldeBox.setAlignment(Pos.CENTER_LEFT);
        
        // APPLIQUE LE STYLE DU CADRE BRILLANT
        soldeBox.getStyleClass().add("glowing-frame"); 

        Image chipIcon = new Image(getClass().getResourceAsStream("/chips/c100.png"));
        ImageView chipIconView = new ImageView(chipIcon);
        chipIconView.setFitHeight(30); 
        chipIconView.setPreserveRatio(true);

        Label labelSolde = new Label(utilisateur.getSoldeCoins() + " coins");
        labelSolde.getStyleClass().add("glowing-frame-text"); 
        soldeBox.getChildren().addAll(chipIconView, labelSolde);
        AnchorPane.setTopAnchor(soldeBox, 900.0);
        AnchorPane.setLeftAnchor(soldeBox, 300.0);
        HBox croupierScoreBox = new HBox(); // Le conteneur
        croupierScoreBox.getStyleClass().add("glowing-frame"); // Applique le style de cadre

        Label labelScoreCroupier = new Label("Score Croupier : 0");
        labelScoreCroupier.getStyleClass().add("glowing-frame-text"); // Applique le style de texte

        croupierScoreBox.getChildren().add(labelScoreCroupier);
        AnchorPane.setTopAnchor(croupierScoreBox, 260.0); 
        AnchorPane.setLeftAnchor(croupierScoreBox, 700.0);

        HBox playerScoreBox = new HBox(); // Le conteneur
        playerScoreBox.getStyleClass().add("glowing-frame"); // Applique le style de cadre

        Label labelScoreJoueur = new Label("Score Joueur : 0");
        labelScoreJoueur.getStyleClass().add("glowing-frame-text"); // Applique le style de texte

        playerScoreBox.getChildren().add(labelScoreJoueur);
        AnchorPane.setTopAnchor(playerScoreBox, 720.0); 
        AnchorPane.setLeftAnchor(playerScoreBox, 700.0);
        
        Label labelMessage = new Label("Placez votre mise pour commencer.");
        labelMessage.setId("message-label"); // ID CSS
        AnchorPane.setTopAnchor(labelMessage, 580.0); 
        AnchorPane.setLeftAnchor(labelMessage, 800.0); 

        HBox miseBox = new HBox(); // Le conteneur
        miseBox.getStyleClass().add("glowing-frame"); // Applique le style de cadre

        Label labelMiseActuelle = new Label("Mise : 0");
        labelMiseActuelle.getStyleClass().add("glowing-frame-text"); // Applique le style de texte

        miseBox.getChildren().add(labelMiseActuelle);
        AnchorPane.setTopAnchor(miseBox, 840.0);
        AnchorPane.setLeftAnchor(miseBox, 1450.0);
        
        // Conteneur pour les jetons cliquables
        HBox chipBox = new HBox(10); // 10px d'espacement
        chipBox.setAlignment(Pos.CENTER);
        
        // Crée les jetons (utilise la nouvelle méthode helper)
        ImageView chip1 = creerChipView("c1.png", 1, labelMiseActuelle);
        ImageView chip5 = creerChipView("c5.png", 5, labelMiseActuelle);
        ImageView chip10 = creerChipView("c10.png", 10, labelMiseActuelle);
        ImageView chip50 = creerChipView("c50.png", 50, labelMiseActuelle);
        ImageView chip100 = creerChipView("c100.png", 100, labelMiseActuelle);
        ImageView chip500 = creerChipView("c500.png", 500, labelMiseActuelle);
        // (On peut ignorer le 1000 si on veut)
        
        chipBox.getChildren().addAll(chip1, chip5, chip10, chip50, chip100, chip500);
        AnchorPane.setTopAnchor(chipBox, 850.0);
        AnchorPane.setLeftAnchor(chipBox, 510.0);
        
        // Nouveaux boutons de contrôle de la mise
        Button btnConfirmerMise = new Button("Confirmer la Mise");
        btnConfirmerMise.getStyleClass().add("game-button");
        AnchorPane.setTopAnchor(btnConfirmerMise, 890.0);
        AnchorPane.setLeftAnchor(btnConfirmerMise, 1450.0);

        Button btnAnnulerMise = new Button("Annuler la Mise");
        btnAnnulerMise.getStyleClass().add("game-button");
        AnchorPane.setTopAnchor(btnAnnulerMise, 930.0);
        AnchorPane.setLeftAnchor(btnAnnulerMise, 1450.0);

        // --- Boutons de Jeu (Piocher / Rester) ---
        Button btnPiocher = new Button("Piocher");
        btnPiocher.getStyleClass().add("game-button");
        AnchorPane.setTopAnchor(btnPiocher, 820.0); 
        AnchorPane.setLeftAnchor(btnPiocher, 895.0); // Déplacé à droite

        Button btnRester = new Button("Rester");
        btnRester.getStyleClass().add("game-button");
        AnchorPane.setTopAnchor(btnRester, 820.0); 
        AnchorPane.setLeftAnchor(btnRester, 975.0); // Déplacé à droite

        btnPiocher.setDisable(true);
        btnRester.setDisable(true);
        btnConfirmerMise.setDisable(false);
        btnAnnulerMise.setDisable(false);
        chipBox.setDisable(false);

    
        rootLayout.getChildren().addAll(
                playerNameBox,     
                soldeBox,          
                croupierScoreBox,  
                playerScoreBox,   
                labelMessage, 
                miseBox,       
                chipBox, 
                btnConfirmerMise, 
                btnAnnulerMise,
                btnPiocher, 
                btnRester
            );

        VueJeuElements vue = new VueJeuElements(
            labelSolde, labelScoreCroupier, labelScoreJoueur, labelMessage,
            labelMiseActuelle, chipBox, btnConfirmerMise, btnAnnulerMise, 
            btnPiocher, btnRester
        );
        
        btnConfirmerMise.setOnAction(e -> {
            int mise = this.miseEnCours; // Utilise la variable
            if (mise <= 0) {
                vue.labelMessage.setText("Vous devez miser pour jouer !");
                return;
            }
            
            if (moteurJeu.placerMise(mise)) {
                moteurJeu.demarrerNouvelleMain();
                clearCardsViews(); 
                
                // Désactive la zone de mise
                btnConfirmerMise.setDisable(true);
                btnAnnulerMise.setDisable(true);
                chipBox.setDisable(true);
                
                // Lance la séquence d'animation
                animerDistributionInitiale(vue);
                
            } else {
                // La mise a échoué (solde insuffisant)
                vue.labelMessage.setText(moteurJeu.getMessageEtatJeu());
            }
        });

        // Logique pour ANNULER la mise
        btnAnnulerMise.setOnAction(e -> {
            this.miseEnCours = 0;
            vue.labelMiseActuelle.setText("Mise : 0");
        });

        // Logique de JEU (inchangée)
        btnPiocher.setOnAction(e -> {
            btnPiocher.setDisable(true);
            btnRester.setDisable(true);
            moteurJeu.actionPiocher(); 
            
            animerCarte(
                moteurJeu.getMainJoueur().getCartes().get(joueurCardsViews.size()),
                joueurCardsViews.size(), true, false, 
                () -> {
                    mettreAJourVue(vue, false); 
                    if (moteurJeu.getMainJoueur().isBust()) {
                        vue.labelMessage.setText("Vous avez dépassé 21 ! PERDU.");
                        finaliserTour(vue); 
                    } else {
                        btnPiocher.setDisable(false);
                        btnRester.setDisable(false);
                    }
                }
            );
        });

        btnRester.setOnAction(e -> {
            btnPiocher.setDisable(true);
            btnRester.setDisable(true);
            finaliserTour(vue); 
        });

        // --- Affichage de la scène ---
        Scene scene = new Scene(rootLayout, APP_WIDTH, APP_HEIGHT);
        scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());
        primaryStage.setScene(scene);
    }
    
    private static class VueJeuElements {
        Label labelSolde, labelScoreCroupier, labelScoreJoueur, labelMessage;
        Label labelMiseActuelle; // <-- NOUVEAU
        HBox chipBox; // <-- NOUVEAU
        Button btnConfirmerMise, btnAnnulerMise, btnPiocher, btnRester; // <-- NOUVEAU

        public VueJeuElements(Label solde, Label cScore, Label jScore, Label msg,
                              Label labelMise, HBox cBox, Button bConfirmer, 
                              Button bAnnuler, Button bPiocher, Button bRester) {
            
            this.labelSolde = solde; this.labelScoreCroupier = cScore;
            this.labelScoreJoueur = jScore; this.labelMessage = msg;
            this.labelMiseActuelle = labelMise;
            this.chipBox = cBox;
            this.btnConfirmerMise = bConfirmer;
            this.btnAnnulerMise = bAnnuler;
            this.btnPiocher = bPiocher;
            this.btnRester = bRester;
        }
    }

   
    private void finaliserTour(VueJeuElements vue) {

        ImageView carteCachee = croupierCardsViews.get(1);
        cardsLayer.getChildren().remove(carteCachee);
        
        Carte vraieCarte = moteurJeu.getMainCroupier().getCartes().get(1);
        ImageView vraieCarteView = AnimationUtil.creerVueCarte(vraieCarte);
        
        vraieCarteView.setTranslateX(DEALER_HAND_START_X + (1 * CARD_SPACING));
        vraieCarteView.setTranslateY(DEALER_HAND_Y);
        cardsLayer.getChildren().add(vraieCarteView);
        croupierCardsViews.set(1, vraieCarteView); // Remplace dans la liste
        
        mettreAJourVue(vue, false); 

        moteurJeu.actionRester(); 

        clearCroupierViewsSaufPremiere(); 
        for (int i = 1; i < moteurJeu.getMainCroupier().getCartes().size(); i++) {
            Carte c = moteurJeu.getMainCroupier().getCartes().get(i);
            ImageView iv = AnimationUtil.creerVueCarte(c);
            iv.setTranslateX(DEALER_HAND_START_X + (i * CARD_SPACING));
            iv.setTranslateY(DEALER_HAND_Y);
            cardsLayer.getChildren().add(iv);
            croupierCardsViews.add(iv);
        }

        // Affiche le résultat final
        mettreAJourVue(vue, true);
        reinitialiserBoutons(vue);
    }
    
   
    private void reinitialiserBoutons(VueJeuElements vue) {
        PauseTransition pause = new PauseTransition(Duration.seconds(2)); // Attend 2s
        pause.setOnFinished(e -> {
            
            // Réactive la zone de mise (jetons)
            vue.btnConfirmerMise.setDisable(false);
            vue.btnAnnulerMise.setDisable(false);
            vue.chipBox.setDisable(false);
            
            // Désactive la zone de jeu
            vue.btnPiocher.setDisable(true);
            vue.btnRester.setDisable(true);
            
            // Réinitialise les textes
            vue.labelMessage.setText("Placez votre mise pour la prochaine main.");
            this.miseEnCours = 0; // Réinitialise la variable de mise
            vue.labelMiseActuelle.setText("Mise : 0");
            
            // Nettoie les cartes pour la prochaine main
            clearCardsViews();
            vue.labelScoreCroupier.setText("Score Croupier : ?");
            vue.labelScoreJoueur.setText("Score Joueur : 0");
        });
        pause.play();
    }

    private void mettreAJourVue(VueJeuElements vue, boolean mainTerminee) {
        vue.labelSolde.setText("Solde : " + moteurJeu.getSoldeActuel() + " coins");
        vue.labelMessage.setText(moteurJeu.getMessageEtatJeu());
        vue.labelScoreJoueur.setText("Score Joueur : " + moteurJeu.getMainJoueur().getValeur());
        
        if (mainTerminee) {
            vue.labelScoreCroupier.setText("Score Croupier : " + moteurJeu.getMainCroupier().getValeur());
        } else if (!croupierCardsViews.isEmpty()){
            // Montre le score de la première carte
            vue.labelScoreCroupier.setText("Score Croupier : " + moteurJeu.getMainCroupier().getCartes().get(0).getValeur());
        }
    }

    /**
     * Nettoie toutes les cartes de l'écran.
     */
    private void clearCardsViews() {
        cardsLayer.getChildren().removeAll(joueurCardsViews);
        cardsLayer.getChildren().removeAll(croupierCardsViews);
        joueurCardsViews.clear();
        croupierCardsViews.clear();
    }
    
    /**
     * Nettoie les cartes du croupier sauf la première.
     */
    private void clearCroupierViewsSaufPremiere() {
        // Enlève toutes les cartes sauf la première
        if (croupierCardsViews.size() > 1) {
            List<ImageView> toRemove = new ArrayList<>(croupierCardsViews.subList(1, croupierCardsViews.size()));
            cardsLayer.getChildren().removeAll(toRemove);
            croupierCardsViews.removeAll(toRemove);
        }
    }

  
    private void animerDistributionInitiale(VueJeuElements vue) {
        // Crée une séquence d'animations avec des pauses
        PauseTransition p1 = new PauseTransition(Duration.millis(100)); // Délai avant la 1ère carte
        p1.setOnFinished(e -> animerCarte(
            moteurJeu.getMainJoueur().getCartes().get(0), 0, true, false, // Joueur 1
            () -> { // Quand la 1ère carte est arrivée
                mettreAJourVue(vue, false);
                PauseTransition p2 = new PauseTransition(Duration.millis(300));
                p2.setOnFinished(e2 -> animerCarte(
                    moteurJeu.getMainCroupier().getCartes().get(0), 0, false, false, // Croupier 1
                    () -> { // Quand la 2ème carte est arrivée
                        mettreAJourVue(vue, false);
                        PauseTransition p3 = new PauseTransition(Duration.millis(300));
                        p3.setOnFinished(e3 -> animerCarte(
                            moteurJeu.getMainJoueur().getCartes().get(1), 1, true, false, // Joueur 2
                            () -> { // Quand la 3ème carte est arrivée
                                mettreAJourVue(vue, false);
                                PauseTransition p4 = new PauseTransition(Duration.millis(300));
                                p4.setOnFinished(e4 -> animerCarte(
                                    null, 1, false, true, // Croupier 2 (cachée)
                                    () -> { // Quand la 4ème carte est arrivée
                                        mettreAJourVue(vue, false);
                                        // Gérer le Blackjack naturel
                                        if (moteurJeu.getMainJoueur().isBlackjack()) {
                                            vue.labelMessage.setText("BLACKJACK !");
                                            finaliserTour(vue);
                                        } else {
                                            // Activer les boutons de jeu
                                            vue.btnPiocher.setDisable(false);
                                            vue.btnRester.setDisable(false);
                                        }
                                    }
                                ));
                                p4.play();
                            }
                        ));
                        p3.play();
                    }
                ));
                p2.play();
            }
        ));
        p1.play();
    }
    
    /**
     * Gère la création de l'ImageView et l'animation de déplacement.
     */
    private void animerCarte(Carte carte, int index, boolean isJoueur, boolean isHidden, Runnable onFinished) {
        ImageView cardImageView;
        if (isHidden) {
            cardImageView = AnimationUtil.creerVueDosCarte();
        } else {
            cardImageView = AnimationUtil.creerVueCarte(carte);
        }
        
        if (isJoueur) {
            joueurCardsViews.add(cardImageView);
        } else {
            croupierCardsViews.add(cardImageView);
        }
        cardsLayer.getChildren().add(cardImageView);

        // Calculer la position finale
        double endX;
        double endY;

        if (isJoueur) {
            endY = PLAYER_HAND_Y;
            endX = PLAYER_HAND_START_X + (index * CARD_SPACING);
        } else {
            endY = DEALER_HAND_Y;
            endX = DEALER_HAND_START_X + (index * CARD_SPACING);
        }
        AnimationUtil.animerTirageCarte(cardImageView, PACK_X, PACK_Y, endX, endY, onFinished);
    }

    public static void main(String[] args) {
        launch(args);
    }
}