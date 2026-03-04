package Vue;

import Modele.*;
import java.awt.*;
import javax.swing.*;

public class MobPanel extends JPanel {
    
    private Map map;
    private Timer timer;
    
    // Constructeur
    public MobPanel(Map map) {
        this.map = map;
        this.setLayout(new GridLayout(16, 16));
        this.setBounds(new Rectangle(0, 0, Fenetre.getLONGUEUR(), Fenetre.getHAUTEUR()));
        this.setOpaque(false);
    }

    // Démarrer le timer de raffraîchissement du panel
    public void demarrerTimer() {
        this.timer = new Timer(60, e -> {
            repaint();
        });
        timer.setRepeats(true);
        timer.start();
    }


    // Dessiner les ressources sur le panel
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        for (Mob mob : map.getMobs()) {
            g.drawImage(mob.getImage().getImage(), mob.getX() * Fenetre.getLONGUEUR()/16, mob.getY() * Fenetre.getHAUTEUR()/16, Fenetre.getLONGUEUR()/16, Fenetre.getHAUTEUR()/16, null);
        }
        if(map.getMarchand() != null) {
            g.drawImage(map.getMarchand().getImage().getImage(), map.getMarchand().getX() * Fenetre.getLONGUEUR()/16, map.getMarchand().getY() * Fenetre.getHAUTEUR()/16, Fenetre.getLONGUEUR()/16, Fenetre.getHAUTEUR()/16, null);
        }
    }

    // GETTERS
    public Timer getTimer() {return timer;}

    // SETTERS
    public void setMap(Map map) {this.map = map;}
}
