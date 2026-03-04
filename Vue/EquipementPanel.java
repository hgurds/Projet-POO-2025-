package Vue;

import Modele.*;
import java.awt.*;
import javax.swing.*;

public class EquipementPanel extends JPanel {

    Interaction interaction;
    Joueur joueur;
    
    public EquipementPanel(Interaction interaction, Joueur joueur) {
        this.interaction = interaction;
        this.joueur = joueur;
        this.setLayout(new GridLayout(1, 3));
        raffraichir();
    }

    public void raffraichir() {
        this.removeAll();
        JPanel hautduCorps = new JPanel(new GridLayout(2,1));
        JPanel casque = new JPanel() {
            @Override
            public void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setStroke(new BasicStroke(2f));
                g2d.drawRect(0, 0, getWidth()-1, getHeight()-1);
                if(joueur.getArmure()[0] != null) {
                    g.drawImage(joueur.getArmure()[0].getImage().getImage(), getWidth()/4, getHeight()/4, getHeight()/4, getHeight()/4, null);
                }
            }
        };
        casque.setBackground(Color.GRAY);
        hautduCorps.add(casque);
        JPanel plastron = new JPanel() {
            @Override
            public void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setStroke(new BasicStroke(2f));
                g2d.drawRect(0, 0, getWidth()-1, getHeight()-1);
            }
        };
        plastron.setBackground(Color.GRAY);
        hautduCorps.add(plastron);
        this.add(hautduCorps);
        JPanel joueurPanel = new JPanel() {
            @Override
            public void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(joueur.getImage().getImage(), getWidth()/4, getHeight()/4, getHeight()/4, getHeight()/4, null);
                if(joueur.getArmure()[0] != null) {
                    g.drawImage(joueur.getArmure()[0].getImage().getImage(), getWidth()/4, getHeight()/4, getHeight()/4, getHeight()/4, null);
                }
            }
        };
        joueurPanel.setBackground(Color.BLACK);
        this.add(joueurPanel);
        JPanel basduCorps = new JPanel(new GridLayout(2,1));
        JPanel jambiere = new JPanel() {
            @Override
            public void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setStroke(new BasicStroke(2f));
                g2d.drawRect(0, 0, getWidth()-1, getHeight()-1);
            }
        };
        jambiere.setBackground(Color.GRAY);
        basduCorps.add(jambiere);
        JPanel botte = new JPanel() {
            @Override
            public void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setStroke(new BasicStroke(2f));
                g2d.drawRect(0, 0, getWidth()-1, getHeight()-1);
            }
        };
        botte.setBackground(Color.GRAY);
        basduCorps.add(botte);
        this.add(basduCorps);
    }

}
