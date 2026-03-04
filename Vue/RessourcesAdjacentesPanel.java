package Vue;

import Modele.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class RessourcesAdjacentesPanel extends JPanel {

    private Recolteuse recolteuse;
    private Tuile selection;
    private boolean dejaConfiguree = false;
    
    public RessourcesAdjacentesPanel(Interaction interaction, Recolteuse recolteuse) {
        this.recolteuse = recolteuse;
        this.setLayout(new GridLayout(3, 3));
        if(recolteuse.getTuileCible() != null) selection = recolteuse.getTuileCible();
        raffraichir();
    }

    // Afficher le panel selon les ressources adjacentes à la récolteuse
    public void raffraichir() {
        this.removeAll();
        for(int y = -1; y <= 1; y++) {
            for(int x = -1; x<=1; x++) {
                final int indexX = x;
                final int indexY = y;
                JPanel slot = new JPanel(new BorderLayout()) {
                    @Override
                    public void paint(Graphics g) {
                        super.paint(g);
                        g.setColor(Color.GRAY);
                        if(recolteuse.getX() + indexX >= 0 && recolteuse.getX() + indexX < 16 && recolteuse.getY() + indexY >= 0 && recolteuse.getY() + indexY < 16) {
                            g.drawImage(recolteuse.getMap().getAssets().getInfosTuiles().get(recolteuse.getMap().getTuiles()[recolteuse.getX() + indexX][recolteuse.getY() + indexY].getNom()).getImage().getImage(), 0, 0, getWidth(), getHeight(), null);
                            if(recolteuse.getMap().getTuiles()[recolteuse.getX() + indexX][recolteuse.getY() + indexY].getCollectable()!=null) {
                                g.drawImage(recolteuse.getMap().getTuiles()[recolteuse.getX() + indexX][recolteuse.getY() + indexY].getCollectable().getImage().getImage(), 0, 0, getWidth(), getHeight(), null);
                                if(recolteuse.getMap().getTuiles()[recolteuse.getX() + indexX][recolteuse.getY() + indexY].getCollectable() == recolteuse) {
                                    if(recolteuse.estAllumee()) g.drawImage(recolteuse.getMap().getAssets().getOnIcon().getImage(), getWidth()/4, getHeight()/4, getWidth()/2, getHeight()/2, null);
                                    else g.drawImage(recolteuse.getMap().getAssets().getOffIcon().getImage(), getWidth()/4, getHeight()/4, getWidth()/2, getHeight()/2, null);
                                }
                            }
                            if(recolteuse.getMap().getTuiles()[recolteuse.getX() + indexX][recolteuse.getY() + indexY] == selection) {
                                Graphics2D g2d = (Graphics2D) g;
                                g2d.setColor(Color.GREEN);
                                g2d.setStroke(new BasicStroke(3));
                                g2d.drawRect(1, 1, getWidth() - 2, getHeight() - 2);
                            }
                        }
                        else g.fillRect(0, 0, getWidth(), getHeight());
                    }
                };
                if(recolteuse.getX() + indexX >= 0 && recolteuse.getX() + indexX < 16 && recolteuse.getY() + indexY >= 0 && recolteuse.getY() + indexY < 16) {
                    slot.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            super.mouseClicked(e);
                            SwingUtilities.invokeLater(() -> {
                                if(indexX == 0 && indexY == 0) {
                                    if(recolteuse.estAllumee()) recolteuse.eteindre();
                                    else recolteuse.allumer();
                                }
                                else {
                                    if(!recolteuse.estPolyvalente() && dejaConfiguree) {
                                        // Si la machine n'est pas polyvalente et déjà configurée, afficher un message d'erreur
                                        JOptionPane.showMessageDialog(null, "La machine ne peut être configurée qu'une seule fois.", "Erreur", JOptionPane.ERROR_MESSAGE);
                                        return;
                                    }
                                    if(selection == recolteuse.getMap().getTuiles()[recolteuse.getX() + indexX][recolteuse.getY() + indexY]) {
                                        selection = null;
                                        recolteuse.setTuileCible(null);
                                    }
                                    else {
                                        selection = recolteuse.getMap().getTuiles()[recolteuse.getX() + indexX][recolteuse.getY() + indexY];
                                        recolteuse.setTuileCible(selection);
                                        dejaConfiguree = true; // Marquer comme configurée
                                    }
                                }
                                raffraichir();
                            });
                        }
                    });
                }
                this.add(slot);
            }
        }
        revalidate();
        repaint();
    }
}