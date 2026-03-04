package Modele;

import Vue.*;

import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Comparator;

import javax.swing.*;

public class Map implements Serializable {
    
    private static final long serialVersionUID = 1L; // Nécessaire pour la sérialisation
    private transient static JeuPanel jeuPanel;
    private static boolean lancement = true;
    private boolean premieremap = false;

    private String biome;
    private Tuile [][] tuiles = new Tuile [16][16];
    private Joueur joueur;
    private ArrayList<ArrayList<Map>> maps;
    private transient BufferedImage screenshot;
    private ArrayList<Ressource> ressources = new ArrayList<Ressource>();
    private ArrayList<Mob> mobs = new ArrayList<Mob>();
    private ArrayList<Machine> machines = new ArrayList<Machine>();
    private Marchand marchand;
    private ChargementAssets assets;
    private LumierePanel lumierePanel;
    
    // Constructeur
    public Map(ChargementAssets assets, Joueur joueur, ArrayList<ArrayList<Map>> maps, LumierePanel lumierePanel) {
        this.assets = assets;
        this.joueur = joueur;
        this.maps = maps;
        this.lumierePanel = lumierePanel;
        if(lancement) {
            this.premieremap = true;
            this.assets = new ChargementAssets();
            this.assets.chargerRessourcesJeu(this);
            this.joueur = new Joueur(this);
            GestionMatriceMaps.genererMatriceMaps(this);
        }
        GenerationMap.generation(this);
        if(lancement) {
            lancement = false;
            this.joueur.getMapsRessusciter().put(this, tuiles[0][0]);
            this.lumierePanel = new LumierePanel(this);
            boucle :
            for(int y = 15; y >= 0; y--) {
                for(int x = 15; x >= 0; x--) {
                    if(tuiles[x][y].estLibre()) {
                        Marchand marchand = new Marchand(x, y, this);
                        tuiles[x][y].ajouteEntitee(marchand);
                        this.marchand = marchand;
                        break boucle;
                    }
                }
            }
        }
        SwingUtilities.invokeLater(() -> screenshot());
    }

    public void ajouterRessource(Tuile Tuile, Collectable ressource) {
        if(Tuile.estLibre()) {
            tuiles[Tuile.getX()][Tuile.getY()].ajouteCollectable(ressource);
            ressource.setTuile(tuiles[Tuile.getX()][Tuile.getY()]);
            ressource.transfertMap();
            if(ressource instanceof Ressource) ressources.add((Ressource)ressource);
            else machines.add((Machine)ressource);
            ressources.sort(Comparator.comparingInt(r -> ((Ressource)r).getTuile().getY()).thenComparingInt(r -> ((Ressource)r).getTuile().getX()));
            machines.sort(Comparator.comparingInt(r -> ((Machine)r).getTuile().getY()).thenComparingInt(r -> ((Machine)r).getTuile().getX()));
        }
    }

    // Deplacer le joueur vers une autre map
    public void changeMap(Map map, int x, int y) {
        if(lumierePanel.getHeure().equals("N") && !map.getPremiereMap()) GenerationMap.genererMobs(map, true);
        else if(!map.getPremiereMap()) GenerationMap.genererMobs(map, false);
        screenshot();
        stopMobsTimer();
        tuiles[joueur.getX()][joueur.getY()].retireEntitee();
        joueur.setX(x);
        joueur.setY(y);
        map.getTuiles()[x][y].ajouteEntitee(joueur);
        joueur.setMap(map);
        map.startMobsTimer();
        lumierePanel.setMap(map);
        jeuPanel.getMapPanel().setMap(map);
        jeuPanel.getRessourcePanel().setMap(map);
        jeuPanel.getMobPanel().setMap(map);
        jeuPanel.repaint();
        jeuPanel.revalidate();
        SwingUtilities.invokeLater(() -> map.screenshot());
    }

    // Gestion des timers de mobs de la map actuelle
    public void stopMobsTimer() {for (Mob mob : mobs) {mob.stopTimers();}}
    public void startMobsTimer() {for (Mob mob : mobs) {mob.demarrerTimers();}}

    public void stopTimers() {
        lumierePanel.getTimer().stop();
        jeuPanel.getMobPanel().getTimer().stop();
        jeuPanel.getStatPanel().getTimer().stop();
        joueur.stopTimers();
        stopMobsTimer();
        for(ArrayList<Map> maps: this.maps) {
            for(Map map : maps) {
                if(map == null) continue;
                for (Ressource ressource : map.getRessources()) {
                    if (ressource instanceof Plante) {
                        ((Plante) ressource).getTimer().stop();
                    }
                }
                for (Machine machine : map.getMachines()) {
                    machine.getTimer().stop();
                }
            }
        }
    }

    public void demarrerTimers() {
        lumierePanel.getTimer().start();
        jeuPanel.getMobPanel().getTimer().start();
        jeuPanel.getStatPanel().getTimer().start();
        for(Timer timer : joueur.getTimers().values()) timer.start();
        if(joueur.getInventaire().getRessourceEnCoursCraft()!= null) joueur.getTimerCraft().start();
        startMobsTimer();
        for(ArrayList<Map> maps : this.maps) {
            for (Map map : maps) {
                if(map == null) continue;
                for(Ressource ressource : map.getRessources()) {
                    if(ressource instanceof Plante && ((Plante)ressource).getPhaseDeCroissance() != ((Plante)ressource).getPhaseDeCroissanceMax()) ((Plante)ressource).getTimer().start();
                }
                for(Machine machine : map.getMachines()) {
                    if(machine instanceof Recolteuse && ((Recolteuse)machine).estAllumee()) machine.getTimer().start();
                    else if (machine instanceof Usine && ((Usine)machine).getInventaire().getRessourceEnCoursCraft()!= null) machine.getTimer().start();
                }
            }
        }
        
    }

    // Ressusciter le joueur à son dernier point de récupération
    public void ressusciterJoueur() {
        joueur.renaitre();
        ArrayList<Map> mapsRessuciter = new ArrayList<Map>(joueur.getMapsRessusciter().keySet());
        ArrayList<Tuile> TuileRessuciter = new ArrayList<Tuile>(joueur.getMapsRessusciter().values());
        jeuPanel.pauser(false, false);
        changeMap(mapsRessuciter.get(mapsRessuciter.size()-1), TuileRessuciter.get(TuileRessuciter.size()-1).getX(), TuileRessuciter.get(TuileRessuciter.size()-1).getY());
        jeuPanel.getPausePanel().creerPanel("pause");
    }

    // Stocker une representation graphique de la map pour la mini-map
    public void screenshot() {
        MapPanel mapPanel = new MapPanel(this);
        RessourcePanel ressourcePanel = new RessourcePanel(this);
        MobPanel mobPanel = new MobPanel(this);
        JPanel[] panels = {mapPanel, mobPanel, ressourcePanel};
        int width = panels[0].getWidth();
        int height = panels[0].getHeight();
        BufferedImage captureImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = captureImage.createGraphics();
        for (JPanel panel : panels) {
            BufferedImage panelImage = new BufferedImage(panel.getWidth(), panel.getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D panelGraphics = panelImage.createGraphics();
            panel.paint(panelGraphics);
            panelGraphics.dispose();
            g2d.drawImage(panelImage, panel.getX(), panel.getY(), null);
        }
        g2d.dispose();
        this.screenshot = captureImage;
    }


    // Recharger les composants non serialisables lors d'un chargement de partie
    public void reset() {
        resetTimers();
        resetScreenshot();
    }

    // Redemarrer les comportements de timer des composants lors d'un chargement de partie
    public void resetTimers() {
        lumierePanel.redemarrerTimer();
        jeuPanel.getMobPanel().demarrerTimer();
        joueur.demarrerTimers();
        if(joueur.getInventaire().getRessourceEnCoursCraft() != null) joueur.fabriquerRecette(joueur.getInventaire().getRessourceEnCoursCraft().getNom());
        for(ArrayList<Map> maps : this.maps) {
            for (Map map : maps) {
                if(map == null) continue;
                for(Mob mob : map.getMobs()) {
                    if(assets.getInfosMobs().get(mob.getNom()).estHostile()) mob.mouvementHostile();
                    else mob.mouvementAleatoire();
                }
                for(Ressource ressource : map.getRessources()) {
                    if(ressource instanceof Plante && ((Plante)ressource).getPhaseDeCroissance() != ((Plante)ressource).getPhaseDeCroissanceMax()) ((Plante)ressource).croitre();
                }
                for(Machine machine : map.getMachines()) {
                    if(machine instanceof Recolteuse && ((Recolteuse)machine).estAllumee()) ((Recolteuse)machine).recolte();
                    else if (machine instanceof Usine && ((Usine)machine).getInventaire().getRessourceEnCoursCraft()!= null) ((Usine)machine).fabriquerRecette(((Usine)machine).getInventaire().getRessourceEnCoursCraft().getNom());
                }
            }
        }
    }

    // Recharger les screenshots de toutes les maps lors d'un chargement de partie
    public void resetScreenshot() {
        for(ArrayList<Map> maps : this.maps) {
            for(Map map : maps) {
                if(map != null) map.screenshot();
            }
        }
        System.gc();
    }

    public void tuerMobNocturnes() {
        for(ArrayList<Map> maps : this.maps) {
            for (Map map : maps) {
                if(map == null) continue;
                ArrayList<Mob> mobsATuer = new ArrayList<Mob>();
                for(Mob mob : map.getMobs()) {
                    if(assets.getInfosMobs().get(mob.getNom()).estNocturne()) {
                        mobsATuer.add(mob);
                    }
                }
                for(Mob mob : mobsATuer) {
                    mob.setPointsvie(0);
                    mob.estMort("", false);
                }
            }
        }
    }

    public int getNombreUsines() {
        int count = 0;
        for (Machine machine : machines) {
            if (machine instanceof Usine) {
                count++;
            }
        }
        return count;
    }
    
    public int getNombreRecolteuses() {
        int count = 0;
        for (Machine machine : machines) {
            if (machine instanceof Recolteuse) {
                count++;
            }
        }
        return count;
    }

    // GETTERS
    public Tuile[][] getTuiles() {return tuiles;}
    public ArrayList<Ressource> getRessources() {return ressources;}
    public ArrayList<Machine> getMachines() {return this.machines;}
    public Joueur getJoueur() {return joueur;}
    public ArrayList<Mob> getMobs() {return mobs;}
    public Marchand getMarchand() {return marchand;}
    public static JeuPanel getJeuPanel() {return jeuPanel;}
    public ArrayList<ArrayList<Map>> getMaps() {return maps;}
    public static boolean getLancement() {return lancement;}
    public ChargementAssets getAssets() {return assets;}
    public LumierePanel getLumierePanel() {return lumierePanel;}
    public String getBiome() {return biome;}
    public BufferedImage getScreenshot() {return screenshot;}
    public boolean getPremiereMap() {return premieremap;}

    // SETTERS
    public void setJoueur(Joueur joueur) {this.joueur = joueur;}
    public void retirerRessource(Collectable ressource) {if(ressource instanceof Ressource) ressources.remove(ressource); else machines.remove(ressource);}
    public static void setJeuPanel(JeuPanel jPanel) {Map.jeuPanel = jPanel;}
    public static void setLancement(boolean lancer) {lancement = lancer;}
    public void setTuiles(Tuile[][] tuiles) {this.tuiles = tuiles;}
    public void setBiome(String biome) {this.biome = biome;}
    public void setMaps(ArrayList<ArrayList<Map>> maps) {this.maps = maps;}
    public void setMarchand(Marchand marchand) {this.marchand = marchand;}

}
