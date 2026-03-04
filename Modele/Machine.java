package Modele;

import java.io.*;
import javax.swing.*;

public class Machine implements Serializable, Collectable, Collecteur {

    private String nom;
    protected Inventaire inventaire;
    protected Map map; 
    protected Tuile Tuile;
    private int stack = 1;
    private Collecteur Collecteur;
    protected Timer timer;
    private int prix; 

    // Constructeur
    public Machine(String nom, int taille,int prix, Map map, Tuile Tuile) {
        this.nom = nom;
        this.inventaire = new Inventaire(this, taille);
        this.map = map; 
        this.Tuile = Tuile;
        this.prix = prix ;
        this.Collecteur = map.getJoueur();
        this.timer = new Timer(0, null);
    }

    // Action à effectuer lors d'un transfert de la map vers un inventaire
    public void transfertInventaire() {timer.stop();}

    // Action à effectuer lors d'un transfert d'un inventaire vers la map
    public void transfertMap() {
        this.Collecteur = map.getJoueur();
        this.map = Collecteur.getMap();
    }

    

    // GETTERS
    public String getNom() {return this.nom;}
    public int getStack() {return this.stack;}
    public ImageIcon getImage() {return getMap().getAssets().getImagesMachines().get(nom);}
    public Tuile getTuile() {return this.Tuile;}
    public Inventaire getInventaire() {return this.inventaire;}
    public Collecteur getCollecteur() {return this.Collecteur;}
    public Map getMap() {return this.map;}
    public int getX() {return this.Tuile.getX();}
    public int getY() {return this.Tuile.getY();}
    public Timer getTimer() {return this.timer;}
    public int getPrix() {return this.prix;}
    public int getStackMax() {return 1;}

    // SETTERS
    public void setStack(int stack) {this.stack = stack;}
    public void setTuile(Tuile Tuile) {this.Tuile = Tuile;}
    public void setCollecteur(Collecteur Collecteur) {this.Collecteur = Collecteur;}
    public void setMap(Map map) {this.map = map;}
    public void setTimer(Timer timer) {this.timer = timer;}
    
}
