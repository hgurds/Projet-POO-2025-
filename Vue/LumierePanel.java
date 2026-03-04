package Vue;

import Modele.*;
import java.awt.*;
import javax.swing.*;

public class LumierePanel extends JPanel {
    
    private Map map;
    private String heure = "J";
    private float alpha = 0.0f;
    private Color couleurPanel = new Color(0, 0, 30, 0);
    private Color couleurTexte = Color.YELLOW;
    private Timer timer = new Timer(0, null);
    private int delay;
    
    // Constructeur
    public LumierePanel(Map map) {
        this.map = map;
        this.setBounds(0, 0, Fenetre.getLONGUEUR(), Fenetre.getHAUTEUR());
        this.setOpaque(false);
        attendre();
    }

    // Passer du jour à la nuit progressivement
    public void assombrir() {
        this.timer = new Timer(30, e -> {
            if (alpha < 60.0f) {
                alpha += 0.1f;
                int alphaValue = (int)(alpha * 255 / 100);
                couleurPanel = new Color(0, 0, 30, alphaValue);
            } else {
                heure = "N";
                attendre();
            }
            repaint();
        });
        timer.setRepeats(true);
        timer.start();
    }

    // Passer de la nuit au jour progressivement
    public void eclaircir() {
        this.timer = new Timer(30, e -> {
            if (alpha > 0.0f) {
                alpha -= 0.1f;
                int alphaValue = (int)(alpha * 255 / 100);
                couleurPanel = new Color(0, 0, 30, alphaValue);
            } else {
                heure = "J";
                SwingUtilities.invokeLater(() -> attendre());
            }
            repaint();
        });
        timer.setRepeats(true);
        timer.start();
    }

    // Periode de transition pour faire durer l'état actuel de l'environnement
    public void attendre() {
        timer.stop();
        couleurTexte = Color.YELLOW;
        if(heure.equals("N") && !map.getPremiereMap()) GenerationMap.genererMobs(map.getJoueur().getMap(), true);
        else {
            map.tuerMobNocturnes();
            if(!map.getPremiereMap()) GenerationMap.genererMobs(map.getJoueur().getMap(), false);
        }
        this.timer = new Timer(1, e -> {
            if(delay == 100000) {
                SwingUtilities.invokeLater(() -> timer.stop());
                couleurTexte = Color.BLUE;
                if(heure.equals("N")) {
                    couleurTexte = Color.BLUE;
                    SwingUtilities.invokeLater(() -> eclaircir());
                }
                else {
                    couleurTexte = Color.BLUE;
                    SwingUtilities.invokeLater(() -> assombrir());
                }
                delay = 0;
            }
            else delay++;
        });
        timer.start();
    }

    // Relancer le timer au point d'arret
    public void redemarrerTimer() {
        if(delay != 0) {
            attendre();
        }
        else{
            if(heure.equals("N")) eclaircir();
            else assombrir();
        }
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        g.setColor(couleurPanel);
        g.fillRect(0, 0, Fenetre.getLONGUEUR(), Fenetre.getHAUTEUR());
        g.setFont(ChargementAssets.getMc().deriveFont(30f));
        g.setColor(couleurTexte);
        g.drawString(heure, 5, 40);
    }

    // GETTERS
    public Timer getTimer() {return timer;}
    public String getHeure() {return heure;}

    // SETTERS
    public void setMap(Map map) {this.map = map;}
}
