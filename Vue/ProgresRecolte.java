package Vue;
import java.awt.Color;

import javax.swing.JProgressBar;

public class ProgresRecolte extends JProgressBar {
    
    // Constructeur
    public ProgresRecolte(int min, int max) {
        this.setBounds(0, 0, Fenetre.getLONGUEUR(), Fenetre.getHAUTEUR());
        this.setMinimum(min);
        this.setMaximum(max);
        this.setVisible(false);
    }

    public void initialiser(int x, int y) {
        int tuileX = x * (Fenetre.getLONGUEUR() / 16);
        int tuileY = y * (Fenetre.getHAUTEUR() / 16);
        int progressBarWidth = 65; 
        int progressBarHeight = 5; 
        this.setBounds(tuileX + (Fenetre.getLONGUEUR() / 32) - (progressBarWidth / 2), tuileY + (Fenetre.getHAUTEUR() / 32) - (progressBarHeight / 2), progressBarWidth, progressBarHeight);
        this.setForeground(Color.BLUE);
        this.setValue(0);
        this.setVisible(true);
    }
}