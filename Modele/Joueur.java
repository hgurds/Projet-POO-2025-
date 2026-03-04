package Modele;

import java.util.HashMap;
import javax.swing.*;

import Vue.JeuPanel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Joueur extends Entitee implements Collecteur, Crafteur {
    
    private Integer enmain;
    private Inventaire inventaire = new Inventaire(this);
    private Collectable[] armure = new Collectable[4];
    private int argent;
    private HashMap<Map,Tuile> mapsRessusciter = new HashMap<Map, Tuile>();
    private int faim = 100;
    private int hydratation = 100;
    private int tempsRecolte = 5;


    // Constructeur
    public Joueur(Map map) {
        super(0,0, "0", map);
        this.argent = getMap().getAssets().getInfosJoueur().getArgent();
        demarrerTimers();
    }

    // Gestion du deplacement du joueur avec changement de map si nécessaire
    public boolean bouger(int dx, int dy) {
        if (dx != 0) {
            if (getX() == 0 && dx == -1) deplacerDepuisBordure("gauche", 15, getY());
            else if (getX() == 15 && dx == 1) deplacerDepuisBordure("droite", 0, getY());
            else return super.bouger(dx, dy);
        }
        else if (dy != 0) {
            if (getY() == 0 && dy == -1) deplacerDepuisBordure("haut", getX(), 15);
            else if (getY() == 15 && dy == 1) deplacerDepuisBordure("bas", getX(), 0);
            else return super.bouger(dx, dy);
        }
        return true;
    }

    // Gerer la generation et le deplacement vers une map voisine
    public void deplacerDepuisBordure(String orientation, int x, int y) {
        Map nouvelleMap = GestionMatriceMaps.genererVoisin(getMap(), orientation);
        if(nouvelleMap.getTuiles()[x][y].estLibre()) getMap().changeMap(nouvelleMap, x, y);
    }

    // Poser une ressource de la main du joueur vers la map
    public void poserRessource(Tuile Tuile) {
        if(proximiteTuile(Tuile)) {
            if(enmain != null) {
                getMap().ajouterRessource(Tuile, getRessourceEnMain());
                getRessourceEnMain().retireCollecteur();
                getMap().ajouterRessource(Tuile, getRessourceEnMain());
                inventaire.getRessources()[enmain] = null;
                enmain = null;
            }
        }
    }

    // Reinitiliaser les attributs du joueur (en cas de mort)
    public void renaitre() {
        if(Map.getJeuPanel().getInteraction().isVisible()) Map.getJeuPanel().getInteraction().fermer();
        this.argent = getMap().getAssets().getInfosJoueur().getArgent();
        this.setPointsvie(getMap().getAssets().getInfosJoueur().getPointsVie());
        this.inventaire.resetRessources();
        this.armure = new Collectable[4];
        stopTimers();
        this.enmain = null;
        this.faim = 100;
        this.hydratation = 100;
    }

    // Manger un aliment de l'inventaire
    public void mangerAliment() {
        if (enmain != null && (inventaire.getRessources()[enmain]) instanceof Aliment) {
            Aliment aliment = (Aliment) inventaire.getRessources()[enmain];
            aliment.utiliser(this);
            inventaire.retirerCollectable(aliment, 1);
        }
    }

    // Initialiser les timers de faim et d'hydratation
    public void demarrerTimers() {
        Timer timerFaim = new Timer(4000, e -> {
            faim--;
            if (faim <= 25) setPointsvie(getPointsVie() - 1);
            if (faim <= 0) setPointsvie(getPointsVie() - 1);
            if(estMort("Vous êtes mort de famine !", true)) ((Timer)e.getSource()).stop(); 
        });
        timerFaim.start();
        getTimers().put("Faim", timerFaim);
        Timer timerHydratation = new Timer(2000, e -> {
            hydratation--;
            if (getHydratation() <= 25) setPointsvie(getPointsVie() - 1);
            if (getHydratation() <= 0) setPointsvie(getPointsVie() - 1);
            if(estMort("Vous êtes mort assoiffé !", true)) ((Timer)e.getSource()).stop();
        });
        timerHydratation.start();
        getTimers().put("Hydratation", timerHydratation);
        getTimers().put("Craft", new Timer(0, null));
        getTimers().put("Recolte", new Timer(0, null));
    }

    public void recolterPlante(Tuile tuile) {
        JeuPanel.setPause(true);
        Plante plante = (Plante)tuile.getCollectable();
        if(plante.getPhaseDeCasse() == null) return;
        else if(plante.getPhaseDeCasse() <= 0) {
            recolteParJoueur(plante, false, getMap(), tuile);
            JeuPanel.setPause(false);
            return;
        }
        Map.getJeuPanel().getProgresRecolte().initialiser(tuile.getX(), tuile.getY());
        if(enmain != null && inventaire.getRessources()[enmain] instanceof Outil) {
            Outil outil = (Outil) inventaire.getRessources()[enmain];
            int efficacite = ((Outil) inventaire.getRessources()[enmain]).getEfficacite();
            tempsRecolte = tempsRecolte - efficacite;
            if(efficacite > 0) outil.setDurabilite(outil.getDurabilite() - 2);
        }
        plante.setPhaseDeCasse(plante.getPhaseDeCasse() - 1);
        Timer timerRecolte = new Timer(1000, new ActionListener() {
            int tempsRestant = tempsRecolte;
            @Override
            public void actionPerformed(ActionEvent e) {
                tempsRestant--;
                if (tuile.estLibre() || proximiteTuile(tuile) == false) {
                    ((Timer)e.getSource()).stop();
                    Map.getJeuPanel().getProgresRecolte().setVisible(false);
                    JeuPanel.setPause(false);
                    return;
                }
                Map.getJeuPanel().getProgresRecolte().setValue((tempsRecolte - tempsRestant) * 100 / tempsRecolte);
                if (tempsRestant <= 0 ) {
                    ((Timer)e.getSource()).stop();
                    Map.getJeuPanel().getProgresRecolte().setVisible(false);
                    Collectable ressource = new Ressource(getMap().getAssets().getInfosRessources().get(plante.getNom()).getdropCasse(), getMap(), null, false);
                    recolter(ressource, false) ; 
                    tempsRecolte = 5;
                    JeuPanel.setPause(false);
                }
            }
        });
        timerRecolte.start();
        getTimers().put("Recolte", timerRecolte);
    }



    // Fonctions héritées de Crafteur
    public void setTimerCraft(Timer timer) {getTimers().put("Craft", timer);}
    public Timer getTimerCraft() {return getTimers().get("Craft");}


    // GETTERS
    public Integer getEnMain() {return this.enmain;}
    public Collectable getRessourceEnMain() {if(enmain != null) return this.inventaire.getRessources()[enmain]; else return null;}
    public Inventaire getInventaire() {return this.inventaire;}
    public Tuile getTuile() {return getMap().getTuiles()[getX()][getY()];}
    public ImageIcon getImage() {return getMap().getAssets().getInfosJoueur().getSkins().get(getNom()).get(getRotation());}
    public Collectable[] getArmure() {return this.armure;}
    public int getArgent() {return this.argent;}
    public HashMap<Map, Tuile> getMapsRessusciter() {return mapsRessusciter;}
    public int getFaim() {return this.faim;}
    public int getHydratation() {return this.hydratation;}

    // SETTERS
    public void setEnMain(Integer enmain) {this.enmain = enmain;}
    public void setArmure(Collectable armure, int i) {this.armure[i] = armure;}
    public void setArgent(int argent) {this.argent = argent;}
    public void ajouterMapsRessusciter(Map map, Tuile tuile) {mapsRessusciter.put(map, tuile);}
    public void setFaim(int faim) {this.faim = faim;}
    public void setHydratation(int hydratation) {this.hydratation = hydratation;}

    
}
