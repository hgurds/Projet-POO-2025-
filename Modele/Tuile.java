package Modele;

import java.io.*;
import javax.swing.ImageIcon;

public class Tuile implements Serializable{

    private int x, y;
    private String nom;
    private boolean libre;
    private Collectable collectable;
    private Entitee entitee;
    private Map map;

    // Constructeur
    public Tuile(int x, int y, String nom, boolean libre, Map map) {
        this.x = x;
        this.y = y;
        this.nom = nom;
        this.libre = libre;
        this.map = map;
    }








    
    // GETTERS
    public String getNom() {return this.nom;}
    public boolean estLibre() {return this.libre;}
    public ImageIcon getTuileImage() {return map.getAssets().getInfosTuiles().get(nom).getImage();}
    public int getX() {return this.x;}
    public int getY() {return this.y;}
    public Collectable getCollectable() {return this.collectable;}
    public Entitee getEntitee() {return this.entitee;}

    // SETTERS
    public void ajouteEntitee(Entitee entitee) {this.entitee = entitee; libre=false;}
    public void ajouteCollectable(Collectable collectable) {this.collectable = collectable ; this.libre = false;}
    public void retireCollectable() {this.collectable = null; libre=true;}
    public void retireEntitee() {this.entitee = null; libre=true;}
    
}
