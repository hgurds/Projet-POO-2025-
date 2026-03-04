package Controlleur;

import Modele.*;
import Vue.*;

import java.awt.Point;
import java.awt.event.*;
import java.io.*;
import javax.swing.SwingUtilities;

public class ClavierSouris implements KeyListener, MouseListener, Serializable {

    private JeuPanel jeuPanel;
    
    // Constructeur
    public ClavierSouris(JeuPanel jeuPanel) {
        this.jeuPanel = jeuPanel;
    }

    // Gestion des input lorsque lors d'une partie en éxécution
    @Override
    public void keyPressed(KeyEvent e) {
        SwingUtilities.invokeLater(() -> {
            if(e.getKeyCode() == KeyEvent.VK_P) {
                if(jeuPanel.getPausePanel().getMode().equals("pause")) jeuPanel.pauser(false, false);
            }
            else if(e.getKeyCode() == KeyEvent.VK_M && !jeuPanel.getPausePanel().isVisible()) jeuPanel.afficherMiniMap();
            else if(e.getKeyCode() == KeyEvent.VK_I && jeuPanel.getInteraction().getMode().equals("joueur") && jeuPanel.getInteraction().isVisible()) jeuPanel.getInteraction().fermer();
            else {
                if(JeuPanel.enPause()) return;
                switch(e.getKeyCode()) {
                    case KeyEvent.VK_UP: jeuPanel.getMap().getJoueur().bouger(0, -1); break;
                    case KeyEvent.VK_DOWN: jeuPanel.getMap().getJoueur().bouger(0, 1); break;
                    case KeyEvent.VK_LEFT: jeuPanel.getMap().getJoueur().bouger(-1, 0); break;
                    case KeyEvent.VK_RIGHT: jeuPanel.getMap().getJoueur().bouger(1, 0); break;
                    case KeyEvent.VK_S: jeuPanel.getMap().getJoueur().setNom(jeuPanel.getMap().getJoueur().getNom().equals("0") ? "1" : "0"); break;
                    case KeyEvent.VK_E: jeuPanel.getMap().getJoueur().mangerAliment(); break;
                    case KeyEvent.VK_I: jeuPanel.getInteraction().afficher(jeuPanel.getMap().getJoueur()); break;
                    default : return;
                }
            }
            jeuPanel.repaint();
        });
    }
    
    // Gestion des clics de souris lorsque le jeu tourne
    @Override
    public void mouseClicked(MouseEvent e) {
        SwingUtilities.invokeLater(() -> {
            if (JeuPanel.enPause()) return;
            Point point = SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), jeuPanel);
            int x = point.x / (Fenetre.getLONGUEUR() / 16);
            int y = point.y / (Fenetre.getHAUTEUR() / 16);
            if(y < 0) return;
            Tuile tuile = jeuPanel.getMap().getTuiles()[x][y];
            if(!jeuPanel.getMap().getJoueur().proximiteTuile(tuile)) return;
            switch(e.getButton()) {
                case MouseEvent.BUTTON1:
                    if(!tuile.estLibre()) {
                        if(tuile.getCollectable() != null && !(tuile.getCollectable() instanceof Minerais)) {
                            if (tuile.getCollectable() instanceof Plante) jeuPanel.getMap().getJoueur().recolterPlante(tuile);
                            else jeuPanel.getMap().getJoueur().recolteParJoueur(tuile.getCollectable(), false, jeuPanel.getMap(), tuile);
                        } 
                        if(tuile.getEntitee() != null){
                            if (!(tuile.getEntitee() instanceof Joueur) ) jeuPanel.getMap().getJoueur().attaquer(tuile.getEntitee());
                        }
                    }
                    break;
                case MouseEvent.BUTTON3:
                    if(tuile.estLibre()) {
                        if(jeuPanel.getMap().getJoueur().getEnMain() != null) jeuPanel.getMap().getJoueur().poserRessource(tuile);
                    }
                    else {
                        if(tuile.getCollectable() != null) {
                            if(tuile.getCollectable() instanceof Plante) ((Plante)tuile.getCollectable()).recolter(jeuPanel.getMap().getJoueur());
                            if(tuile.getCollectable() instanceof Machine) jeuPanel.getInteraction().afficher(tuile.getCollectable());
                        }
                        if(tuile.getEntitee() != null) if(tuile.getEntitee() instanceof Marchand) jeuPanel.getInteraction().afficher(tuile.getEntitee());
                        if(tuile.getEntitee() instanceof Joueur) jeuPanel.getInteraction().afficher((Joueur)tuile.getEntitee());
                    }
                break;
            }
            jeuPanel.repaint();
        });
    }









    
    @Override
    public void keyReleased(KeyEvent e) {}
    public void keyTyped(KeyEvent e) {}
    public void mousePressed(MouseEvent e) {}
    public void mouseReleased(MouseEvent e) {}
    public void mouseEntered(MouseEvent e) {}
    public void mouseExited(MouseEvent e) {}

}
