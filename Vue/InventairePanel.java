package Vue;

import Modele.*;
import java.awt.*;
import javax.swing.*;
import java.awt.event.*;

public class InventairePanel extends JPanel {
    
    Interaction interaction;
    Inventaire inventaire;
    Integer selection;
    
    public InventairePanel(Interaction interaction, Inventaire inventaire) {
        this.interaction = interaction;
        this.inventaire = inventaire;
        int dimensionx = (int) Math.sqrt(inventaire.getRessources().length);
        int dimensiony = (int) Math.sqrt(inventaire.getRessources().length);
        if(Math.sqrt(inventaire.getRessources().length) - dimensionx > 0) {
            while(dimensionx * dimensiony < inventaire.getRessources().length) {
                dimensionx++;
                dimensiony++;
            }
        }
        this.setLayout(new GridLayout(dimensionx, dimensiony));
        raffraichir();
        this.setVisible(true);
    }

    public void raffraichir() {
        this.removeAll();
        for (int i = 0; i < inventaire.getRessources().length; i++) {
            final Integer index = i;
            JPanel slot = new JPanel(new BorderLayout()) {
                @Override
                public void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setStroke(new BasicStroke(2f));
                    g2d.drawRect(0, 0, getWidth()-1, getHeight()-1);
                        if(inventaire.getCollecteur() instanceof Joueur) {
                            if(interaction.getMode().equals("joueur")) {
                                if(((Joueur)inventaire.getCollecteur()).getEnMain() != null && ((Joueur)inventaire.getCollecteur()).getEnMain() == index) {
                                    g.setColor(Color.GREEN);
                                    g2d.drawRect(1, 1, getWidth()-3, getHeight()-3);
                                }
                            }
                            else if(interaction.getMode().equals("machine")) {
                                if(selection == index) {
                                    g.setColor(Color.GREEN);
                                    g2d.drawRect(1, 1, getWidth()-3, getHeight()-3);
                                }
                            }
                        }
                        if(inventaire.getCollecteur() instanceof Machine) {
                            if(selection == index) {
                                g.setColor(Color.GREEN);
                                g2d.drawRect(1, 1, getWidth()-3, getHeight()-3);
                            }
                        }
                        if(inventaire.getRessources()[index] != null) g.drawImage(inventaire.getRessources()[index].getImage().getImage(), getWidth()/4, getHeight()/4, getWidth()/2, getHeight()/2, null);
                        if(inventaire.getRessources()[index] != null && inventaire.getRessources()[index].getStack() > 1) {
                            g.setFont(ChargementAssets.getMc().deriveFont(ChargementAssets.getMc().getSize() * 0.8f));
                            g.setColor(Color.WHITE);
                            g.drawString(String.valueOf(inventaire.getRessources()[index].getStack()), getWidth() - getWidth()/3 + 3, getHeight() - getHeight()/5);
                        }
                }
            };
            if(inventaire.getCollecteur() instanceof Joueur) slot.setBackground(Color.GRAY);
            else slot.setBackground(Color.ORANGE);
                if(slot.getMouseListeners().length == 1) {
                    slot.removeMouseListener(slot.getMouseListeners()[0]);
                }
                
                slot.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if(JeuPanel.enPause() && (Map.getJeuPanel().getPausePanel().isVisible() || Map.getJeuPanel().getMinimapPanel().isVisible())) return;
                        if (SwingUtilities.isLeftMouseButton(e)) {
                            if(interaction.getMode().equals("joueur")) {
                                if(((Joueur)inventaire.getCollecteur()).getEnMain() == index) ((Joueur)inventaire.getCollecteur()).setEnMain(null);
                                else ((Joueur) inventaire.getCollecteur()).setEnMain(index);
                            }
                            else if(interaction.getMode().equals("machine")) {
                                if(selection == null) selection = index;
                                if(inventaire.getCollecteur() instanceof Joueur) {
                                    if(interaction.getInventairePanelMachine().getSelection() != null) {
                                        inventaire.echanger(index, interaction.getInventairePanelMachine().getSelection(), interaction.getInventairePanelMachine().getInventaire());
                                        interaction.reset();
                                    }
                                }
                                else {
                                    if(interaction.getInventairePanelJoueur().getSelection() != null) {
                                        inventaire.echanger(index, interaction.getInventairePanelJoueur().getSelection(), interaction.getInventairePanelJoueur().getInventaire());
                                        interaction.reset();
                                    }
                                }
                            }
                            raffraichir();
                            if(interaction.getCraftPanel() != null) interaction.getCraftPanel().raffraichir();
                        }
                    }
                });
            this.add(slot);
        }
        this.revalidate();
        this.repaint();
    }

    // GETTERS
    public Integer getSelection() {return selection;}
    public Inventaire getInventaire() {return inventaire;}

    // SETTERS
    public void setSelection(Integer selection) {this.selection = selection;}

}
