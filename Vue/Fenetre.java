package Vue;

import Controlleur.*;
import Modele.*;
import java.awt.*;
import java.io.*;
import javax.swing.*;

public class Fenetre extends JFrame {

    private MenuPanel menuPanel = new MenuPanel(this);
    private JeuPanel jeuPanel;
    private ClavierSouris clavierSouris;
    private static int LONGUEUR = Toolkit.getDefaultToolkit().getScreenSize().width/2;
    private static int HAUTEUR = LONGUEUR;
    
    // Constructeur
    public Fenetre() {
        this.setTitle("UPC Mine");
        ChargementAssets.chargerRessourcesMenu();
        this.setIconImage(ChargementAssets.getLogo().getImage().getScaledInstance(64, 64, Image.SCALE_SMOOTH));
        this.setSize(LONGUEUR, HAUTEUR + 37);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setResizable(false);
        this.setContentPane(new MenuPanel(this));
        this.setFocusable(true);
        this.requestFocus();
        this.setVisible(true);
    }

    // Restaurer le panel de menu
    public void retourMenu(boolean save) {
        String nom = jeuPanel.getNom();
        Map map = jeuPanel.getMap();
        Map.setJeuPanel(null);
        jeuPanel.effacer();
        this.removeKeyListener(clavierSouris);
        this.removeMouseListener(clavierSouris);
        this.getLayeredPane().remove(jeuPanel);
        this.getRootPane().remove(jeuPanel);
        jeuPanel.removeAll();   
        this.jeuPanel.effacer();  
        jeuPanel = null;
        clavierSouris = null;             
        this.getLayeredPane().revalidate();
        this.getLayeredPane().repaint();
        this.getRootPane().revalidate();
        this.getRootPane().repaint();
        this.getContentPane().removeAll();
        this.getContentPane().revalidate();
        this.getContentPane().repaint();
        System.gc();
        this.setContentPane(menuPanel);
        menuPanel.revalidate();
        this.repaint();
        this.revalidate();
        File dossierSauvegardes = new File("./Sauvegardes");
        if(!dossierSauvegardes.exists()) dossierSauvegardes.mkdirs();
        SwingUtilities.invokeLater(() -> {
            if(save) {
                try (
                    FileOutputStream fileOut = new FileOutputStream("./Sauvegardes/" + nom+ ".save");
                    ObjectOutputStream out = new ObjectOutputStream(fileOut)) {
                    out.writeObject(map);
                }catch (Exception e) {e.printStackTrace();}
            }
        });
    }

    // Lancer une partie
    public void lancerJeu(String nom, Map map) {
        this.jeuPanel = new JeuPanel(nom, this, map);
        this.setContentPane(jeuPanel);
        this.repaint();
        clavierSouris = new ClavierSouris(jeuPanel);
        this.addKeyListener(clavierSouris);
        this.addMouseListener(clavierSouris);
    }

    // Lancer une partie preexistante à partir d'une sauvegarde
    public void continuerJeu(String s) {
        try (
            FileInputStream fileIn = new FileInputStream("./Sauvegardes/" + s + ".save");
            ObjectInputStream in = new ObjectInputStream(fileIn)) {
            Map map = (Map) in.readObject();
            Map.setLancement(false);
            lancerJeu(s, map);
        }
        catch (IOException | ClassNotFoundException e) {
        }
    }

    // 
    public void rechargerVersion() {
        menuPanel = null;
        menuPanel = new MenuPanel(this);
        this.setContentPane(menuPanel);
        this.revalidate();
        this.repaint();
    }









    
    // GETTERS
    public MenuPanel getMenuPanel() {return menuPanel;}
    public static int getHAUTEUR() {return HAUTEUR;}
    public static int getLONGUEUR() {return LONGUEUR;}

    // SETTERS
    public static void setLONGUEUR(int lONGUEUR) {LONGUEUR = lONGUEUR;}
    public static void setHAUTEUR(int hAUTEUR) {HAUTEUR = hAUTEUR;}

}
