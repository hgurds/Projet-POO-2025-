package Vue;

import Modele.*;
import java.awt.*;
import javax.swing.*;

public class RessourcePanel extends JPanel {
    
    private Map map;
    
    // Constructeur
    public RessourcePanel(Map map) {
        this.map = map;
        this.setLayout(new GridLayout(16, 16));
        this.setBounds(new Rectangle(0, 0, Fenetre.getLONGUEUR(), Fenetre.getHAUTEUR()));
        this.setOpaque(false);
    }

    // Dessiner les ressources sur le panel
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        for (Machine machine : map.getMachines()) {
            g.drawImage(machine.getImage().getImage(), machine.getTuile().getX() * Fenetre.getLONGUEUR()/16, machine.getTuile().getY() * Fenetre.getHAUTEUR()/16, Fenetre.getLONGUEUR()/16, Fenetre.getHAUTEUR()/16, null);
        }
        for (Ressource ressource : map.getRessources()) {
            if(ressource instanceof Plante) {
                if(!ressource.getNom().equals("Arbre")) g.drawImage(ressource.getImage().getImage(), ressource.getTuile().getX() * Fenetre.getLONGUEUR()/16, ressource.getTuile().getY() * Fenetre.getHAUTEUR()/16, Fenetre.getLONGUEUR()/16, Fenetre.getHAUTEUR()/16, null);
                else if (((Plante)ressource).getPhaseDeCroissance() > 0) g.drawImage(ressource.getImage().getImage(), ressource.getTuile().getX() * Fenetre.getLONGUEUR()/16 - Fenetre.getLONGUEUR()/16/2, ressource.getTuile().getY() * Fenetre.getHAUTEUR()/16 - Fenetre.getHAUTEUR()/16, Fenetre.getLONGUEUR()/16*2, Fenetre.getHAUTEUR()/16*2, null);
                else g.drawImage(ressource.getImage().getImage(), ressource.getTuile().getX() * Fenetre.getLONGUEUR()/16 + Fenetre.getLONGUEUR()/16/5, ressource.getTuile().getY() * Fenetre.getHAUTEUR()/16 + Fenetre.getHAUTEUR()/16/5, Fenetre.getLONGUEUR()/16/2, Fenetre.getHAUTEUR()/16/2, null);
            }
            else g.drawImage(ressource.getImage().getImage(), ressource.getTuile().getX() * Fenetre.getLONGUEUR()/16 + Fenetre.getLONGUEUR()/16/5, ressource.getTuile().getY() * Fenetre.getHAUTEUR()/16 + Fenetre.getHAUTEUR()/16/5, Fenetre.getLONGUEUR()/16/2, Fenetre.getHAUTEUR()/16/2, null);
        }
    }

    // SETTERS
    public void setMap(Map map) {this.map = map;}

}
