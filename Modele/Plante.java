package Modele;

import java.util.Random;

import javax.swing.*;

public class Plante extends Ressource {
    
    private boolean estMure;
    private int tempsDeCroissance, phaseDeCroissance, phaseDeCroissanceMax;
    private Ressource cycledrop;
    private boolean nePoussePas;
    private int phaseDeCasse;
    private Timer timer;

    
    // Constructeur
    public Plante(String nom, Map map, Tuile Tuile, boolean estMure) {
        super(nom, map, Tuile, false);
        this.estMure = estMure;
        this.tempsDeCroissance = map.getAssets().getInfosRessources().get(nom).getTempsDeCroissance();
        this.phaseDeCroissanceMax = map.getAssets().getInfosRessources().get(nom).getPhaseDeCroissanceMax();
        this.phaseDeCasse = map.getAssets().getInfosRessources().get(getNom()).getPhaseDeCasse();
        if(estMure) {
            phaseDeCroissance = phaseDeCroissanceMax-1;
            tempsDeCroissance = 0;
        }
        if(new Random().nextInt(3) > 1) {
            cycledrop = null;
            phaseDeCroissanceMax = phaseDeCroissanceMax-1;
            timer = new Timer(0, null);
            nePoussePas = true;
            estMure = true;
        }
        croitre();
        this.tempsDeCroissance = map.getAssets().getInfosRessources().get(nom).getTempsDeCroissance();
    }

    // Fait pousser la plante jusqu'à maturité
    public void croitre() {
        if(nePoussePas) return;
        timer = new Timer(tempsDeCroissance, e -> {
            phaseDeCroissance++;
            if(phaseDeCroissance == phaseDeCroissanceMax) {
                estMure = true;
                switch(getMap().getAssets().getInfosRessources().get(getMap().getAssets().getInfosRessources().get(getNom()).getDrop()).getType()) {
                    case "Aliment" : cycledrop = new Aliment(getMap().getAssets().getInfosRessources().get(getNom()).getDrop(), getMap(), getTuile(), getMap().getAssets().getInfosRessources().get(getMap().getAssets().getInfosRessources().get(getNom()).getDrop()).getPointsDeFaim(), getMap().getAssets().getInfosRessources().get(getMap().getAssets().getInfosRessources().get(getNom()).getDrop()).getPointsHydratation()); break;
                    default : cycledrop = new Ressource(getMap().getAssets().getInfosRessources().get(getNom()).getDrop(), getMap(),  getTuile(), estFarmable()); break;
                }
                ((Timer)e.getSource()).stop();
            }
        });
        timer.start();
        timer.setRepeats(true);
    }

    // Récolter la ressource fournie à maturité et relancer la pousse
    public void recolter(Collecteur Collecteur) {
        if(estMure && cycledrop != null) {
            if(Collecteur.recolter(cycledrop, false)) {
                phaseDeCroissance--;
                cycledrop = null; 
                estMure = false;
                croitre();
            }
        }
    }

    // Action à effectuer lors d'un transfert de la map à un inventaire
    public void transfertInventaire() {
        timer.stop();
        phaseDeCroissance = 0;
        this.phaseDeCroissanceMax = getMap().getAssets().getInfosRessources().get(getNom()).getPhaseDeCroissanceMax();
        this.phaseDeCasse = getMap().getAssets().getInfosRessources().get(getNom()).getPhaseDeCasse();
        estMure = false;
        cycledrop = null;
    }

    // Action à effectuer lors d'un transfert d'un inventaire vers la map
    public void transfertMap() {croitre();}

    
    
    // GETTERS
    public ImageIcon getImage() {return getMap().getAssets().getInfosRessources().get(getNom()).getImages().get(phaseDeCroissance);}
    public boolean estMure() {return this.estMure;}
    public int getTempsDeCroissance() {return this.tempsDeCroissance;}
    public int getPhaseDeCroissance() {return this.phaseDeCroissance;}
    public int getPhaseDeCroissanceMax() {return this.phaseDeCroissanceMax;}
    public Ressource getDrop() {return this.cycledrop;}
    public Timer getTimer() {return this.timer;}
    public Integer getPhaseDeCasse() {return phaseDeCasse;}
    public int getStackMax() {return 1;}

    // SETTERS
    public void setPhaseDeCasse(int phaseDeCasse) {this.phaseDeCasse = phaseDeCasse;}

}
