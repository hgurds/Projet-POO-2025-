package Vue;

import Modele.*;
import javax.swing.*;

public class JeuPanel extends JLayeredPane {
    
    private Fenetre fenetre;
    private final String nom;
    private MapPanel mapPanel;
    private JoueurPanel joueurPanel;
    private RessourcePanel ressourcePanel;
    private MobPanel mobPanel;
    private PausePanel pausePanel;
    private LumierePanel lumierePanel;
    private MiniMapPanel minimapPanel;
    private Interaction interaction;
    private static boolean enPause = false;
    private StatPanel statPanel;
    private ProgresRecolte progresRecolte;


    // Constructeur
    public JeuPanel(String nom, Fenetre fenetre, Map m) {
        this.removeAll();
        effacer();
        this.fenetre = fenetre;
        this.nom = nom;
        Map map = m;
        Map.setJeuPanel(this);
        if(map == null) map = new Map(null, null, null, null);
        mapPanel = new MapPanel(map);
        mapPanel.getMap().getJoueur().setMap(mapPanel.getMap());
        this.add(mapPanel, JLayeredPane.DEFAULT_LAYER);
        ressourcePanel = new RessourcePanel(mapPanel.getMap());
        this.add(ressourcePanel, JLayeredPane.PALETTE_LAYER);
        joueurPanel = new JoueurPanel(mapPanel.getMap().getJoueur());
        this.add(joueurPanel, JLayeredPane.PALETTE_LAYER);
        mobPanel = new MobPanel(mapPanel.getMap());
        mobPanel.demarrerTimer();
        this.add(mobPanel, JLayeredPane.PALETTE_LAYER);
        pausePanel = new PausePanel(this);
        this.add(pausePanel, JLayeredPane.POPUP_LAYER);
        statPanel = new StatPanel(mapPanel.getMap().getJoueur());
        this.add(statPanel, JLayeredPane.POPUP_LAYER);
        this.minimapPanel = new MiniMapPanel(map);
        this.add(minimapPanel, JLayeredPane.POPUP_LAYER);
        this.interaction = new Interaction(mapPanel.getMap(), this);
        this.add(interaction, JLayeredPane.POPUP_LAYER);
        if(m != null) map.reset();
        lumierePanel = mapPanel.getMap().getLumierePanel();
        this.add(lumierePanel, JLayeredPane.MODAL_LAYER);
        statPanel = new StatPanel(mapPanel.getMap().getJoueur());
        this.add(statPanel, JLayeredPane.MODAL_LAYER);
        this.progresRecolte = new ProgresRecolte(0, 100);
        progresRecolte.setVisible(false);
        this.add(progresRecolte, JLayeredPane.POPUP_LAYER);
        this.setBounds(0, 0, Fenetre.getLONGUEUR(), Fenetre.getHAUTEUR());
        revalidate();
        repaint();
    }

    // Mettre en pause le jeu et éventuellement retourner au menu
    public void pauser(boolean retourMenu, boolean sauvegarder) {
        if((interaction.isVisible() || minimapPanel.isVisible() || progresRecolte.isVisible()) && !(pausePanel.isVisible())) enPause = false;
        if (enPause) {
            enPause = false;
            if(interaction.isVisible() || minimapPanel.isVisible() || progresRecolte.isVisible()) setPause(true);
            pausePanel.setVisible(false);
            pausePanel.revalidate();
            pausePanel.repaint();
            if (retourMenu) {
                retourMenu = false;
                Map.setLancement(true);
                SwingUtilities.invokeLater(() -> fenetre.retourMenu(sauvegarder));
                return;
            }
            mapPanel.getMap().demarrerTimers();
            if(interaction.isVisible()) enPause = true;
            this.revalidate();         
            this.repaint();
        } else {
            enPause = true;
            pausePanel.setVisible(true);
            pausePanel.revalidate();
            pausePanel.repaint();
            mapPanel.getMap().stopTimers();
            this.revalidate();
            this.repaint();
        }
    }

    public void afficherMiniMap() {
        if(minimapPanel.isVisible()) {
            minimapPanel.setVisible(false);
            JeuPanel.setPause(false);
            return;
        }
        getMap().screenshot();
        SwingUtilities.invokeLater(() -> {
            minimapPanel.setVisible(true);
            minimapPanel.initialiser();
            minimapPanel.revalidate();
            minimapPanel.repaint();
            this.revalidate();
            this.repaint();
        });
    }

    public void effacer() {
        this.mapPanel = null;
        this.mapPanel = null;
        this.joueurPanel = null;
        this.ressourcePanel = null;
        this.mobPanel = null;
        this.pausePanel = null;
        this.lumierePanel = null;
        this.interaction = null;
        this.statPanel = null;
        this.minimapPanel = null;
        revalidate();
        repaint();
        System.gc();
    }





    // GETTERS
    public String getNom() {return nom;}
    public Map getMap() { return this.mapPanel.getMap();}
    public static boolean enPause() {return enPause;}
    public PausePanel getPausePanel() {return pausePanel;}
    public MobPanel getMobPanel() {return mobPanel;}
    public MapPanel getMapPanel() {return mapPanel;}
    public RessourcePanel getRessourcePanel() {return ressourcePanel;} 
    public Fenetre getFenetre() {return fenetre;}
    public Interaction getInteraction() {return interaction;}
    public StatPanel getStatPanel() {return statPanel;}
    public ProgresRecolte getProgresRecolte() {return progresRecolte;}
    public MiniMapPanel getMinimapPanel() {return minimapPanel;}

    // SETTERS
    public static void setPause(boolean enPause) {JeuPanel.enPause = enPause;}
    public void setFenetre(Fenetre fenetre) {this.fenetre = fenetre;}

}
