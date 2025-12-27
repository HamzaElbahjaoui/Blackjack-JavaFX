package blackjack.ui;

import blackjack.model.Carte;
import blackjack.model.Couleur;
import blackjack.model.Rang;
import javafx.animation.TranslateTransition;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

import java.util.Objects;
import java.util.function.Consumer;


public class AnimationUtil { 

    private static final double CARD_WIDTH = 101.5; 
    private static final double CARD_HEIGHT = 145; 
    private static final double ANIMATION_DURATION = 450; 

    
    public static ImageView creerVueCarte(Carte carte) {
        String nomFichier = getNomFichierCarte(carte);
        Image image = new Image(Objects.requireNonNull(AnimationUtil.class.getResourceAsStream("/cards/" + nomFichier)));
        return creerImageView(image);
    }

    
    public static ImageView creerVueDosCarte() {
        Image image = new Image(Objects.requireNonNull(AnimationUtil.class.getResourceAsStream("/cards/CARD_BACK.png")));
        return creerImageView(image);
    }

  
    private static ImageView creerImageView(Image image) {
        ImageView imageView = new ImageView(image);
        imageView.setFitHeight(CARD_HEIGHT);
        imageView.setFitWidth(CARD_WIDTH);
        imageView.setPreserveRatio(true);
        return imageView;
    }

   
    public static void animerTirageCarte(ImageView cardImage, double startX, double startY,
                                        double endX, double endY, Runnable onFinished) {
        
        
        cardImage.setTranslateX(startX);
        cardImage.setTranslateY(startY);

        
        TranslateTransition transition = new TranslateTransition(Duration.millis(ANIMATION_DURATION), cardImage);
        transition.setToX(endX);
        transition.setToY(endY);
        
        transition.setOnFinished(e -> {
            if (onFinished != null) {
                onFinished.run();
            }
        });
        
        // Lance l'animation
        transition.play();
    }
    
    
    private static String getNomFichierCarte(Carte carte) {
        String rangStr;
        String couleurStr;

        // Traduire le Rang
        switch (carte.getRang()) {
            case AS: rangStr = "ace"; break;
            case ROI: rangStr = "king"; break;
            case DAME: rangStr = "queen"; break;
            case VALET: rangStr = "jack"; break;
            case DIX: rangStr = "10"; break;
            case NEUF: rangStr = "9"; break;
            case HUIT: rangStr = "8"; break;
            case SEPT: rangStr = "7"; break;
            case SIX: rangStr = "6"; break;
            case CINQ: rangStr = "5"; break;
            case QUATRE: rangStr = "4"; break;
            case TROIS: rangStr = "3"; break;
            case DEUX: rangStr = "2"; break;
            default:
                rangStr = ""; 
        }
       
        switch (carte.getCouleur()) {
            case PIQUE: couleurStr = "spades"; break;
            case COEUR: couleurStr = "hearts"; break;
            case CARREAU: couleurStr = "diamonds"; break;
            case TREFLE: couleurStr = "clubs"; break;
            default: couleurStr = "";
        }

       
        return rangStr + "_of_" + couleurStr + ".png"; 
    }
}