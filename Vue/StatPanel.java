package Vue;

import Modele.Joueur;
import java.awt.*;
import javax.swing.*;

public class StatPanel extends JPanel {
    
    private JProgressBar barreVie;
    private JProgressBar barreFaim;
    private JProgressBar barreHydratation;
    private Joueur joueur;
    private Timer timer;

    public StatPanel(Joueur joueur) {
        this.joueur = joueur;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(150, 100));
        setBounds(10, Fenetre.getHAUTEUR() - 110, 150, 100);
        setOpaque(false);
        barreVie = createProgressBar("vie");
        add(createIconLabel(joueur.getMap().getAssets().getHeartIcon(), barreVie));
        barreFaim = createProgressBar("faim");
        add(createIconLabel(joueur.getMap().getAssets().getMeatIcon(), barreFaim));
        barreHydratation = createProgressBar("soif");
        add(createIconLabel(joueur.getMap().getAssets().getWaterIcon(), barreHydratation));
        this.timer = new Timer(60, e -> updateStats());
        timer.start();
    }

    private JPanel createIconLabel(ImageIcon icon, JProgressBar progressBar) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.setOpaque(false);
        JLabel label = new JLabel(icon);
        label.setAlignmentY(Component.CENTER_ALIGNMENT);
        progressBar.setAlignmentY(Component.CENTER_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createRigidArea(new Dimension(5, 0)));
        panel.add(progressBar);
        return panel;
    }

    private JProgressBar createProgressBar(String mode) {
        Color couleur = null;
        JProgressBar progressBar = null;
        switch(mode) {
            case "vie" : couleur = Color.RED; progressBar = new JProgressBar(0, joueur.getPointsVie()); break;
            case "faim" : couleur = Color.ORANGE; progressBar = new JProgressBar(0, 100); break;
            case "soif" : couleur = Color.BLUE; progressBar = new JProgressBar(0, 100); break;
        }
        progressBar.setStringPainted(false);
        progressBar.setForeground(couleur);
        progressBar.setPreferredSize(new Dimension(100, 5));
        progressBar.setMaximumSize(new Dimension(100, 5));
        progressBar.setMinimumSize(new Dimension(100, 5));
        progressBar.setBorder(BorderFactory.createEmptyBorder());
        return progressBar;
    }

    private void updateStats() {
        barreVie.setValue(joueur.getPointsVie());
        barreFaim.setValue(joueur.getFaim());
        barreHydratation.setValue(joueur.getHydratation());
        
    }

    // GETTERS
    public Timer getTimer() {return timer;}
}