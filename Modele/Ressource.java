package Modele;

import java.io.*;
import javax.swing.ImageIcon;

public class Ressource implements Serializable, Collectable {
    
    private final String nom;
    private Tuile Tuile;
    private Map map;
    private int stack = 1;
    private Collecteur Collecteur;
    private boolean farmable ; 

    // Constructeur
    public Ressource(String nom, Map map,Tuile Tuile, boolean farmable) {
        this.nom = nom;
        this.map = map;
        this.Tuile = Tuile;
        this.farmable = farmable;
    }

    // Méthode nécessaire pour éviter la duplication en cas de recolte périodique
    public Ressource cloner() {return new Ressource(nom, map, Tuile, farmable);}








    
    // GETTERS
    public String getNom() {return this.nom;}
    public Tuile getTuile() {return this.Tuile;}
    public ImageIcon getImage() {return getMap().getAssets().getInfosRessources().get(nom).getImages().get(0);}
    public int getStack() {return this.stack;}
    public int getStackMax() {return 64;}
    public Map getMap() {return map;}
    public Collecteur getCollecteur() {return Collecteur;}
    public boolean estFarmable() {return this.farmable;}

    // SETTERS
    public void setTuile(Tuile Tuile) {this.Tuile = Tuile;}
    public void setStack(int stack) {this.stack = stack;}
    public void setCollecteur(Collecteur Collecteur) {this.Collecteur = Collecteur;}
    public void setFarmable(boolean farmable) {this.farmable = farmable;}

}
