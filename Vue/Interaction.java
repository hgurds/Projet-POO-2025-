package Vue;

import Modele.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Interaction extends JPanel {

    private String mode = "joueur";
    private InventairePanel inventairePanelJoueur;
    private InventairePanel inventairePanelMachine;
    private CraftPanel craftPanel;
    private EquipementPanel equipementPanel;
    private AchatPanel achatPanel;  
    private VentePanel ventePanel;
    private JeuPanel jeuPanel;
  

    private RessourcesAdjacentesPanel ressourcesAdjacentesPanel;
    
    public Interaction(Map map, JeuPanel jeuPanel) {
        this.jeuPanel = jeuPanel;
        this.inventairePanelJoueur = new InventairePanel(this, map.getJoueur().getInventaire());
        this.equipementPanel = new EquipementPanel(this, map.getJoueur());
        this.setBounds(0, 0, Fenetre.getLONGUEUR(), Fenetre.getHAUTEUR());
        this.setLayout(new BorderLayout());
        this.setOpaque(false);
        this.setVisible(false);
    }

    public void afficher(Object interaction) {
        JeuPanel.setPause(true);
        switch(interaction.getClass().getSimpleName()) {
            case "Joueur" : mode = "joueur"; break;
            case "Marchand" : mode = "marchand"; break;
            default : mode = "machine"; break;
        }
        this.removeAll();
        JPanel grandPanel = new JPanel(new GridLayout(3, 1));
        JLabel fermer = new JLabel("x");
        fermer.setFont(ChargementAssets.getMc());
        fermer.setPreferredSize(new Dimension(20, 20));
        fermer.setForeground(Color.RED);
        fermer.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if(JeuPanel.enPause() && (jeuPanel.getPausePanel().isVisible() || jeuPanel.getMinimapPanel().isVisible())) return;
                SwingUtilities.invokeLater(() -> fermer());
            }
        });
        JPanel croix = new JPanel(new BorderLayout());
        croix.add(fermer, BorderLayout.EAST);
        croix.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        croix.setOpaque(false);
        JPanel vide = new JPanel(new BorderLayout());
        vide.add(croix, BorderLayout.SOUTH);
        vide.setOpaque(false);
        grandPanel.add(vide);
        JPanel grille = new JPanel(new GridLayout(1,3));
        switch(interaction.getClass().getSimpleName()) {
            case "Joueur" : 
                grille.add(equipementPanel);
                grille.add(inventairePanelJoueur);
                this.craftPanel = new CraftPanel(((Joueur)interaction).getInventaire());
                grille.add(craftPanel);
                break;
            case "Recolteuse" :
                this.inventairePanelMachine = new InventairePanel(this, ((Recolteuse)interaction).getInventaire());
                grille.add(inventairePanelJoueur);
                grille.add(inventairePanelMachine);
                this.ressourcesAdjacentesPanel = new RessourcesAdjacentesPanel(this, (Recolteuse)interaction);
                grille.add(ressourcesAdjacentesPanel);
                break;
            case "Usine" :
                this.inventairePanelMachine = new InventairePanel(this, ((Usine)interaction).getInventaire());
                grille.add(inventairePanelJoueur);
                grille.add(inventairePanelMachine);
                this.craftPanel = new CraftPanel(((Usine)interaction).getInventaire());
                grille.add(craftPanel);
                break;
            case "Marchand" :
                //this.messagePanel = new MessagePanel((Marchand)interaction, (Joueur)inventairePanelJoueur.getInventaire().getCollecteur());
                //grille.add(messagePanel);
                //grille.add(new MessagePanel((Marchand)interaction, (Joueur)inventairePanelJoueur.getInventaire().getCollecteur()));
                grille.add(inventairePanelJoueur);
                this.achatPanel = new AchatPanel((Joueur)inventairePanelJoueur.getInventaire().getCollecteur(), ((Joueur)inventairePanelJoueur.getInventaire().getCollecteur()).getMap(), this);
                this.ventePanel = new VentePanel((Joueur)inventairePanelJoueur.getInventaire().getCollecteur(), ((Joueur)inventairePanelJoueur.getInventaire().getCollecteur()).getMap(), achatPanel.getArgentLabel());
                grille.add(achatPanel);
                grille.add(ventePanel);
                
                break;
        }
        grandPanel.add(grille);
        JPanel vide2 = new JPanel();
        vide2.setOpaque(false);
        grandPanel.add(vide2);
        grandPanel.setOpaque(false);
        this.add(grandPanel);
        this.revalidate();
        this.repaint();
        this.setOpaque(false);
        this.setVisible(true);
        //if(mode.equals("marchand")) SwingUtilities.invokeLater(() -> messagePanel.recupererMessage());
    }

    public void fermer() {
        JeuPanel.setPause(false);
        reset();
        supprimerPanels();
        this.setVisible(false);
    }
    
    public void reset() {
        this.inventairePanelJoueur.setSelection(null);
        this.inventairePanelJoueur.raffraichir();
        if(this.inventairePanelMachine != null) {
            this.inventairePanelMachine.setSelection(null);
            this.inventairePanelMachine.raffraichir();
        }
    }

    public void supprimerPanels() {
        this.removeAll();
        this.inventairePanelMachine = null;
        this.craftPanel = null;
        this.ressourcesAdjacentesPanel = null;
    }

    // GETTERS
    public String getMode() {return this.mode;}
    public InventairePanel getInventairePanelJoueur() {return this.inventairePanelJoueur;}
    public InventairePanel getInventairePanelMachine() {return this.inventairePanelMachine;}
    public CraftPanel getCraftPanel() {return this.craftPanel;}
    public EquipementPanel getEquipementPanel() {return this.equipementPanel;}
    public VentePanel getVentePanel() {return this.ventePanel;}

    // SETTERS
    public void setInventairePanelJoueur(InventairePanel inventairePanelJoueur) {this.inventairePanelJoueur = inventairePanelJoueur;}
    public void setEquipementPanel(EquipementPanel equipementPanel) {this.equipementPanel = equipementPanel;}

}
