package Vue;

import Modele.*;
import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
import java.awt.image.*;

public class MenuPanel extends JPanel {

    private transient BufferedImage backgroundImage;
    private ImageIcon logo;
    private Font mc;
    private GridBagConstraints gbc = new GridBagConstraints();
    private Fenetre fenetre;
    
    // Constructeur
    public MenuPanel(Fenetre fenetre) {
        ChargementAssets.chargerRessourcesMenu();
        this.fenetre = fenetre;
        this.setLayout(new GridBagLayout());
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.NORTH;
        gbc.insets = new Insets(10, 0, 10, 0);

        logo = ChargementAssets.getLogo();
        backgroundImage = ChargementAssets.getBackgroundImage();
        mc = ChargementAssets.getMc();
        JLabel label = new JLabel(logo, JLabel.CENTER);
        this.add(label, gbc);

        gbc.anchor = GridBagConstraints.CENTER;

        this.add(creerBouton("Nouvelle Partie"), gbc);
        this.add(creerBouton("Continuer"), gbc);
        this.add(creerBouton("Personnalisation"), gbc);
        this.add(creerBouton("Parametres"), gbc);
        this.add(creerBouton("Quitter"), gbc);
        gbc.gridy++;
        JLabel version = new JLabel("Version : " + ChargementAssets.getCheminMenu(), JLabel.CENTER);
        version.setFont(mc);
        version.setForeground(Color.WHITE);
        version.setPreferredSize(new Dimension(300, 40));
        this.add(version, gbc);
    }

    // Créer un bouton avec un texte donné
    private JButton creerBouton(String texte) {
        gbc.gridy++;
        JButton bouton = new JButton(texte);

        // Ajouter un écouteur de souris pour gérer les différentes interactions 
        bouton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                bouton.setBackground(new Color(130,130,130,255));
                bouton.setForeground(Color.YELLOW);
            }

            public void mouseExited(MouseEvent e) {
                bouton.setBackground(new Color(110,110,110,255));
                bouton.setForeground(Color.WHITE);
            }

            public void mouseClicked(MouseEvent e) {
                switch(bouton.getText()) {
                    case "Nouvelle Partie":
                        fenetre.setContentPane(new MenuMondePanel(fenetre, true, "Monde"));
                        fenetre.revalidate();
                        break;
                    case "Continuer":
                        fenetre.setContentPane(new MenuMondePanel(fenetre, false, "Monde"));
                        fenetre.revalidate();
                        break;
                    case "Personnalisation":
                        fenetre.setContentPane(new MenuMondePanel(fenetre, false, "Version"));
                        fenetre.revalidate();
                        break;
                    case "Parametres":
                        String questionlongueur = JOptionPane.showInputDialog(fenetre, "Entrez la longueur/hauteur de la fenetre", "Parametres", JOptionPane.QUESTION_MESSAGE);
                        if(questionlongueur == null) return;
                        int longueur = Integer.parseInt(questionlongueur.split(" ")[0]);
                        Fenetre.setLONGUEUR(longueur);
                        Fenetre.setHAUTEUR(longueur + 37);
                        fenetre.setSize(Fenetre.getLONGUEUR(), Fenetre.getHAUTEUR());
                        fenetre.setLocationRelativeTo(null);
                        SwingUtilities.invokeLater(() -> {
                            ChargementAssets.resetMc();
                        });
                        fenetre.revalidate();
                        fenetre.repaint();
                        break;
                    case "Quitter":
                        System.exit(0);
                        break;
                }
                bouton.setBackground(new Color(110,110,110,255));
                bouton.setForeground(Color.WHITE);
            }
        });
        bouton.setFont(mc);
        bouton.setPreferredSize(new Dimension(300, 40));
        bouton.setBackground(new Color(110,110,110,255));
        bouton.setForeground(Color.WHITE);
        bouton.setFocusPainted(false);
        bouton.setBorderPainted(true);
        bouton.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        return bouton;
    }

    // Afficher l'image de fond du menu
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(ChargementAssets.getBackgroundImage(), 0, 0, this.getWidth(), this.getHeight(), this);
        }
    }
    
}
