package Modele;

import java.io.*;
import java.util.*;

public class Inventaire implements Serializable{
    
    private Collectable[] ressources;
    private boolean [] ressourcesBool;
    private int libre;
    private Collecteur Collecteur;
    private int tempsRestantCraft;
    private ArrayList<Collectable> ingredientsCraft = new ArrayList<>();
    private Collectable ressourceEnCoursCraft;
    private boolean enCoursCraft;
    

    // Constructeur
    public Inventaire(Joueur joueur) {
        this.Collecteur = joueur;
        this.ressources = new Collectable[16];
        this.libre = ressources.length;
    }

    public Inventaire(Machine machine, int t) {
        this.Collecteur = machine;
        this.ressources = new Collectable[t];
        this.ressourcesBool = new boolean[t];
        for (int i = 0; i < this.ressourcesBool.length; i++) {
            this.ressourcesBool[i] = true;
        }
        this.libre = ressources.length;
    }

    // Echanger un stack d'item d'un inventaire à un autre
    public void echanger(Integer transfert, Integer recu, Inventaire inventaire) {
        Collectable temp = ressources[transfert];
        ressources[transfert] = inventaire.getRessources()[recu];
        inventaire.getRessources()[recu] = temp;
        if(ressources[transfert] == null) libre++;
        if(inventaire.getRessources()[recu] == null) inventaire.setLibre(inventaire.getLibre() + 1);
    }
    
    public void ajouterRessourceUsine(Collectable ressource) {
        Collectable nouvelleRessource = ressource.cloner();
        int indice = 0  ; 
        boolean trouve = false; 
        if (this.libre == 0) return ;         
        for (int i = 0; i < ressources.length; i++) {
            if (ressources[i] == null && !(trouve)) {
                indice = i ; 
                trouve = true;
                ressources[indice] = nouvelleRessource;
                this.libre--;
                return ;  
            }
        }
    }

    public void retirerCollectable(Collectable ressource, int quantite) {
        for (int i = 0; i < ressources.length; i++) {
            if (ressources[i] != null && ressources[i].getNom().equals(ressource.getNom())) {
                ressources[i].setStack(ressources[i].getStack() - quantite);
                if (ressources[i].getStack() <= 0) {
                    ressources[i] = null;
                    libre++;
                }
                return;
            }
        }
    }

    public ArrayList<Machine> getMachines() {
        ArrayList<Machine> machines = new ArrayList<>();
        for (Collectable collectable : ressources) {
            if (collectable instanceof Machine) {
                machines.add((Machine) collectable);
            }
        }
        return machines;
    }
    // GETTERS
    public Collecteur getCollecteur() {return this.Collecteur;}
    public Collectable[] getRessources() {return this.ressources;}
    public int getLibre () {return this.libre;}
    public ArrayList<Collectable> getIngredientsCraft() {return ingredientsCraft;}
    public Collectable getRessourceEnCoursCraft() {return ressourceEnCoursCraft;}
    public int getTempsRestantCraft() {return tempsRestantCraft;}
    public boolean getEnCoursCraft() {return enCoursCraft;}
    public boolean[] getRessourcesBool() {return ressourcesBool;}

    // SETTERS
    public void setLibre(int libre) {this.libre = libre;}
    public void setEnCoursCraft(boolean enCoursCraft) {this.enCoursCraft = enCoursCraft;}
    public void setRessourceEnCoursCraft(Collectable ressourceEnCoursCraft) {this.ressourceEnCoursCraft = ressourceEnCoursCraft;}
    public void setTempsRestantCraft(int tempsRestantCraft) {this.tempsRestantCraft = tempsRestantCraft;}
    public void resetRessources() {this.ressources = new Collectable[16];}

}
