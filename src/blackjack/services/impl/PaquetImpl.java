package blackjack.services.impl;

import blackjack.interfaces.IPaquet;
import blackjack.model.Carte;
import blackjack.model.Couleur;
import blackjack.model.Rang;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class PaquetImpl implements IPaquet {

    private List<Carte> cartes;

    public PaquetImpl() {
        this.creerEtMelanger();
    }

    @Override
    public void melanger() {
        Collections.shuffle(this.cartes);
    }

    @Override
    public Carte tirerCarte() {
        if (this.cartes.isEmpty()) {
            System.out.println("Paquet vide. Re-création et mélange...");
            this.creerEtMelanger();
        }
        
        return this.cartes.remove(0);
    }

    @Override
    public int cartesRestantes() {
        return this.cartes.size();
    }
    
  
    private void creerEtMelanger() {
        this.cartes = new ArrayList<>(52);
        
        for (Couleur couleur : Couleur.values()) {
            
            for (Rang rang : Rang.values()) {
                
                this.cartes.add(new Carte(rang, couleur));
            }
        }
        
        this.melanger();
    }

	@Override
	public void reinitialiserEtMelanger() {
		
	}
}