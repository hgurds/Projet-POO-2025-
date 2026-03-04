package Vue;

import Modele.*;
import java.awt.*;
import javax.swing.*;

public class MapPanel extends JPanel {
    
    private Map map;

    // Constructeur
    public MapPanel(Map map) {
        this.map = map;
        this.setLayout(new GridLayout(16, 16));
        this.setBounds(new Rectangle(0, 0, Fenetre.getLONGUEUR(), Fenetre.getHAUTEUR()));
    }

    // Dessiner la map sur le panel
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        for (int x = 0; x < 16; x++) {
            for (int y = 0; y < 16; y++) {
                Tuile Tuile = map.getTuiles()[x][y];
                g.drawImage(Tuile.getTuileImage().getImage(), x * Fenetre.getLONGUEUR()/16, y * Fenetre.getHAUTEUR()/16, Fenetre.getLONGUEUR()/16, Fenetre.getHAUTEUR()/16, null);
            }
        }
    }










    // GETTERS
    public Map getMap() {return this.map;}

    // SETTERS
    public void setMap(Map map) {this.map = map;}

}
