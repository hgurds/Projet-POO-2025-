package Vue;

import Modele.*;
import java.awt.*;
import javax.swing.*;

public class JoueurPanel extends JPanel {
    
    private Joueur joueur;

    // Constructeur
    public JoueurPanel(Joueur joueur) {
        this.joueur = joueur;
        this.setBounds(0, 0, Fenetre.getLONGUEUR(), Fenetre.getHAUTEUR());
        this.setOpaque(false);
    }

    // Dessiner le joueur sur le panel
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.RED);
        g.setFont(new Font("Arial", Font.PLAIN, Fenetre.getHAUTEUR()/53));
        g.drawString(joueur.getPointsVie() + " ♥︎", joueur.getX() * Fenetre.getLONGUEUR()/16 + 5, joueur.getY() * Fenetre.getHAUTEUR()/16 + Fenetre.getHAUTEUR()/52);
        g.drawImage(joueur.getImage().getImage(), joueur.getX() * Fenetre.getLONGUEUR()/16 - (joueur.getFaim() > 100 ? joueur.getFaim()/10 + 5 : 0), joueur.getY() * Fenetre.getHAUTEUR()/16, Fenetre.getLONGUEUR()/16 + (joueur.getFaim() > 100 ? joueur.getFaim()/10 + 5 : 0), Fenetre.getHAUTEUR()/16, null);
        if(joueur.getRessourceEnMain() != null) {
            g.drawImage(joueur.getRessourceEnMain().getImage().getImage(), joueur.getX() * Fenetre.getLONGUEUR()/16 + Fenetre.getLONGUEUR()/16/5, joueur.getY() * Fenetre.getHAUTEUR()/16 + Fenetre.getHAUTEUR()/16/2+5, Fenetre.getLONGUEUR()/53, Fenetre.getHAUTEUR()/53, null);
        }
    }










    // GETTERS
    public Joueur getJoueur() {return this.joueur;}
    
}
