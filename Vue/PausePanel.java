package Vue;

import Modele.*;
import java.awt.*;
import javax.swing.*;

public class PausePanel extends JPanel {

    private JeuPanel jeuPanel;
    private String mode = "pause";
    
    // Constructeur
    public PausePanel(JeuPanel jeuPanel) {
        this.jeuPanel = jeuPanel;
        creerPanel(mode);
    }

    // Afficher le panel selon le mode (pause/mort)
    public void creerPanel(String mode) {
        this.mode = mode;
        this.removeAll();
        GridBagConstraints gbc = new GridBagConstraints();
        this.setLayout(new GridBagLayout());
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 0, 10, 0);
        this.setBounds(0, 0, Fenetre.getLONGUEUR(), Fenetre.getHAUTEUR());
        this.setOpaque(false);
        JLabel pauseLabel = new JLabel(mode.equals("pause") ? "Pause" : mode, JLabel.CENTER);
        pauseLabel.setFont(ChargementAssets.getMc());
        pauseLabel.setForeground(Color.RED);
        pauseLabel.setPreferredSize(new Dimension(300, 50));
        this.add(pauseLabel, gbc);
        gbc.gridy++;
        JButton button = new JButton(mode.equals("pause") ? "Reprendre" : "Ressusciter");
        button.addActionListener(e -> {
            SwingUtilities.invokeLater(() -> {
                if(mode.equals("pause")) jeuPanel.pauser(false, false);
                else jeuPanel.getMap().ressusciterJoueur();
            });
        });
        button.setPreferredSize(new Dimension(300, 50));
        button.setBackground(new Color(110,110,110,255));
        button.setForeground(Color.WHITE);
        button.setFont(ChargementAssets.getMc());
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        this.add(button, gbc);
        gbc.gridy++;
        button = new JButton("Menu");
        button.addActionListener(e -> SwingUtilities.invokeLater(() -> jeuPanel.pauser(true, false)));
        button.setPreferredSize(new Dimension(300, 50));
        button.setBackground(new Color(110,110,110,255));
        button.setForeground(Color.RED);
        button.setFont(ChargementAssets.getMc());
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        this.add(button, gbc);
        gbc.gridy++;
        button = new JButton("Sauver + Menu");
        button.addActionListener(e -> SwingUtilities.invokeLater(() -> jeuPanel.pauser(true, true)));
        button.setPreferredSize(new Dimension(300, 50));
        button.setBackground(new Color(110,110,110,255));
        button.setForeground(Color.WHITE);
        button.setFont(ChargementAssets.getMc());
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        this.add(button, gbc);
        this.setVisible(false);
        this.revalidate();
        this.repaint();
    }

    // Peindre l'arrière plan
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, Fenetre.getLONGUEUR(), Fenetre.getHAUTEUR());
    }

    // GETTERS
    public String getMode() {return mode;}

    // SETTERS
    public void setMode(String mode) {this.mode = mode;}

}
