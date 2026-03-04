package Modele;

import java.io.*;
import java.util.HashMap;
import javax.swing.*;

public class Entitee implements Serializable {

    private int x,y, pointsvie;
    private int rotation = 0;
    private String nom;
    private Map map;
    private transient HashMap<String, Timer> timers = new HashMap<String, Timer>();

    // Constructeur
    public Entitee(int x, int y, String nom, Map map) {
        this.x = x;
        this.y = y;
        this.nom = nom;
        this.map = map;
        if(this instanceof Joueur) this.pointsvie = map.getAssets().getInfosJoueur().getPointsVie();
        else this.pointsvie = map.getAssets().getInfosMobs().get(nom).getPointsVie();
    }

    // Déplacer l'entitée sur la map actuelle
    public boolean bouger(int x, int y) {
        switch(rotation) {
            case 0 : if(x == -1) rotation = 1; break;
            case 1 : if(x == 1) rotation = 0; break;
        }
        if(getMap().getTuiles()[getX() + x][getY() + y].estLibre()) {
            getMap().getTuiles()[getX()][getY()].retireEntitee();
            setX(getX() + x);
            setY(getY() + y);
            getMap().getTuiles()[getX()][getY()].ajouteEntitee(this);
            return true;
        }
        return false;
    }

    // Déclencher une attaque en fonction du type d'attaque de l'entitée
    public void attaquer(Entitee entitee) {
        if(this instanceof Joueur ) { 
            Joueur joueur = (Joueur)this;
            if(map.getAssets().getInfosJoueur().getTypeattaque().equals("melee")) {
                if (joueur.getEnMain() != null && (joueur.getInventaire().getRessources()[joueur.getEnMain()] instanceof Outil)) {
                    melee(entitee, map.getAssets().getInfosJoueur().getDegats() + ((Outil) joueur.getInventaire().getRessources()[joueur.getEnMain()]).getDegats());
                    ((Outil)joueur.getInventaire().getRessources()[joueur.getEnMain()]).setDurabilite(((Outil)joueur.getInventaire().getRessources()[joueur.getEnMain()]).getDurabilite() - 2);
                    if(((Outil)joueur.getInventaire().getRessources()[joueur.getEnMain()]).estCasse()) {
                        joueur.getInventaire().getRessources()[joueur.getEnMain()] = null;
                        joueur.setEnMain(null);
                    }
                }
                else {melee(entitee, map.getAssets().getInfosJoueur().getDegats());}
            }
            else explosion(map.getAssets().getInfosJoueur().getDegats());
        }
        else {
            if(map.getAssets().getInfosMobs().get(nom).getTypeattaque().equals("melee")) melee(entitee, map.getAssets().getInfosMobs().get(nom).getDegats());
            else explosion(map.getAssets().getInfosMobs().get(nom).getDegats());
        }
    }

    // Attaque au corps à corps, inflige des dégâts à l'entitée cible
    public void melee(Entitee entitee, int degats) {
        entitee.setPointsvie(entitee.getPointsVie() - degats);
        if(entitee.estMort("Un(e) " + nom + " vous a tué !", true) && entitee instanceof Joueur) stopTimers();
        else if(entitee instanceof Mob && !(map.getAssets().getInfosMobs().get(entitee.getNom()).estHostile())) ((Mob)entitee).mouvementFuite();
    }

    // Détruit les ressources et inflige des dégâts dans un rayon autour de l'entitée
    public void explosion(int degats) {
        for(int x = -1; x <=1; x++) {
            for(int y = -1; y <= 1; y++) {
                if(this.x + x < 0 || this.x + x > 15 || this.y + y < 0 || this.y + y > 15) continue;
                if(this.getMap().getTuiles()[this.x + x][this.y + y].getEntitee() != null) {
                    melee(this.getMap().getTuiles()[this.x + x][this.y + y].getEntitee(), degats);
                }
                else if(this.getMap().getTuiles()[this.x + x][this.y + y].getCollectable() != null) {
                    Collectable temp = this.getMap().getTuiles()[this.x + x][this.y + y].getCollectable();
                    this.getMap().getTuiles()[this.x + x][this.y + y].retireCollectable();
                    if(temp instanceof Ressource) this.getMap().getRessources().remove(temp);
                    else {
                        ((Machine)temp).getTimer().stop();
                        this.getMap().getMachines().remove(temp);
                        if(Map.getJeuPanel().getInteraction().isVisible() && Map.getJeuPanel().getInteraction().getMode().equals("machine") && Map.getJeuPanel().getInteraction().getInventairePanelMachine().getInventaire().getCollecteur() == temp) Map.getJeuPanel().getInteraction().fermer();
                    }
                }
            }
        }
        if(this instanceof Mob) {
            stopTimers();
            getMap().getTuiles()[this.x][this.y].retireEntitee();
            getMap().getMobs().remove(this);
        }
    }

    // Vérifie si l'entitee est morte
    public boolean estMort(String typeDeMort, boolean drop) {
        if(this.pointsvie <= 0) {
            if(this instanceof Mob) {
                this.map.getTuiles()[this.x][this.y].retireEntitee();
                Ressource ressource;
                if(!map.getAssets().getInfosMobs().get(this.nom).getDrop().equals("null") && drop) {
                    switch(map.getAssets().getInfosRessources().get(map.getAssets().getInfosMobs().get(this.nom).getDrop()).getType()) {
                        case "Aliment" : ressource = new Aliment(map.getAssets().getInfosMobs().get(this.nom).getDrop(), map, getMap().getTuiles()[this.x][this.y], map.getAssets().getInfosRessources().get(map.getAssets().getInfosMobs().get(this.nom).getDrop()).getPointsDeFaim(), map.getAssets().getInfosRessources().get(map.getAssets().getInfosMobs().get(this.nom).getDrop()).getPointsHydratation()); break;
                        default : ressource = new Ressource(map.getAssets().getInfosMobs().get(this.nom).getDrop(), map, getMap().getTuiles()[this.x][this.y], false); break;
                    }
                    ressource.setTuile(getMap().getTuiles()[this.x][this.y]);
                    getMap().ajouterRessource(getMap().getTuiles()[this.x][this.y], ressource);
                }
                stopTimers();
                getMap().getMobs().remove(this);
            }
            else if(this instanceof Joueur) {
                Map.getJeuPanel().getPausePanel().creerPanel(typeDeMort);
                Map.getJeuPanel().pauser(false, false);
                Map.getJeuPanel().getPausePanel().setVisible(true);
            }
            return true;
        }
        return false;
    }

    // Gestion des timers
    public void stopTimers() {for(Timer timer : timers.values()) timer.stop();}
    public void demarrerTimers() {for(Timer timer : timers.values()) timer.start();}

    // GETTERS
    public int getX() {return x;}
    public int getY() {return y;}
    public int getPointsVie() {return pointsvie;}
    public Map getMap() {return map;}
    public String getNom() {return this.nom;}
    public int getRotation() {return rotation;}
    public ImageIcon getImage() {return getMap().getAssets().getInfosMobs().get(nom).getSkins().get(rotation);}
    public HashMap<String, Timer> getTimers() {if (timers == null) {timers = new HashMap<String,Timer>();} return timers;}

    // SETTERS
    public void setX(int x) {this.x = x;}
    public void setY(int y) {this.y = y;}
    public void setPointsvie(int pointsvie) {this.pointsvie = pointsvie;}
    public void setMap(Map map) {this.map = map;}
    public void setNom(String nom) {this.nom = nom;}
    public void setTimers(HashMap<String, Timer> timers) {this.timers = timers;}

}