package Vue;

import Modele.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class AchatPanel extends JPanel {

    private Joueur joueur;
    private Map map;
    private JLabel argentLabel;
    private JPanel confirmationPanel;   
    private Interaction interaction;
    

    public AchatPanel(Joueur joueur, Map map , Interaction interaction) {
        this.joueur = joueur;
        this.map = map;
        this.interaction = interaction;
        this.setLayout(new BorderLayout());
        this.setBackground(Color.BLUE);

        JPanel argentPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        argentPanel.setBackground(Color.BLUE);
        argentLabel = new JLabel("Argent: " + joueur.getArgent());
        argentLabel.setHorizontalAlignment(SwingConstants.LEFT);
        argentLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        argentLabel.setForeground(Color.WHITE);
        JLabel coinLabel = new JLabel(map.getAssets().getCoinIcon());
        argentPanel.add(coinLabel);
        argentPanel.add(argentLabel);
        
        this.add(argentPanel, BorderLayout.NORTH);

        JPanel optionsPanel = new JPanel(new GridLayout(0, 1, 10, 10));
        optionsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        optionsPanel.setBackground(Color.BLUE);
        afficherOptionsVente(optionsPanel);

        confirmationPanel = new JPanel(new GridBagLayout());
        confirmationPanel.setBackground(Color.CYAN);
        confirmationPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        confirmationPanel.setVisible(false);
        this.add(confirmationPanel, BorderLayout.SOUTH);

        JScrollPane scrollPane = new JScrollPane(optionsPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        this.add(scrollPane, BorderLayout.CENTER);
    }
    
    private void afficherOptionsVente(JPanel optionsPanel) {
        for (String ressource : map.getAssets().getInfosRessources().keySet()) {
            JPanel panel = new JPanel(new BorderLayout(10, 10));
            panel.setBorder(BorderFactory.createLineBorder(Color.BLACK));
            panel.setBackground(Color.GREEN);

            ImageIcon originalIcon = map.getAssets().getInfosRessources().get(ressource).getImages().get(0);
            if (originalIcon != null) {
                Image originalImage = originalIcon.getImage();
                Image scaledImage = originalImage.getScaledInstance(50, 50, Image.SCALE_SMOOTH);
                JLabel imageLabel = new JLabel(new ImageIcon(scaledImage));
                panel.add(imageLabel, BorderLayout.WEST);
            } else {
                JLabel imageLabel = new JLabel("No Image");
                imageLabel.setPreferredSize(new Dimension(50, 50));
                panel.add(imageLabel, BorderLayout.WEST);
            }

            int prixRessource = 10 + new Random().nextInt(101);
            JButton boutonRessource = new JButton("Acheter " + ressource + " - " + prixRessource + " pièces");
            boutonRessource.setBackground(Color.LIGHT_GRAY);
            boutonRessource.setForeground(Color.BLACK);
            boutonRessource.setFocusPainted(false);
            boutonRessource.setBorder(BorderFactory.createLineBorder(Color.BLACK));
            boutonRessource.setPreferredSize(new Dimension(200, 40));
            boutonRessource.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (SwingUtilities.isRightMouseButton(e)) {
                        afficherSaisieQuantite(ressource, prixRessource, "ressource");
                    } else if (SwingUtilities.isLeftMouseButton(e)) {
                        afficherConfirmationAchat(ressource, prixRessource, "ressource", 1);
                    }
                }
            });

            panel.add(boutonRessource, BorderLayout.CENTER);
            
            optionsPanel.add(panel);
        }

        ajouterOptionAchat(optionsPanel, "Usine", new Usine("Usine", map, null));
        ajouterOptionAchat(optionsPanel, "Recolteuse Rapide", new Recolteuse("Récolteuse Rapide", 9, false, 200, false, map, null, 700));
        ajouterOptionAchat(optionsPanel, "Recolteuse XL", new Recolteuse("Récolteuse XL", 36, false, 100, false, map, null, 1000));
        ajouterOptionAchat(optionsPanel, "Recolteuse Polyvalente", new Recolteuse("Récolteuse Polyvalente", 15, false, 250, true, map, null, 1000));
        ajouterOptionAchat(optionsPanel, "Recolteuse Fragile", new Recolteuse("Récolteuse Fragile", 9, true, 30, false, map, null, 1000));
    }

    private void ajouterOptionAchat(JPanel optionsPanel, String typeMachine, Machine machine) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        panel.setBackground(Color.RED);

        ImageIcon originalIcon = machine.getImage();
        if (originalIcon != null) {
            Image originalImage = originalIcon.getImage();
            Image scaledImage = originalImage.getScaledInstance(50, 50, Image.SCALE_SMOOTH);
            JLabel imageLabel = new JLabel(new ImageIcon(scaledImage));
            panel.add(imageLabel, BorderLayout.WEST);
        } else {
            JLabel imageLabel = new JLabel("No Image");
            imageLabel.setPreferredSize(new Dimension(50, 50));
            panel.add(imageLabel, BorderLayout.WEST);
        }

        int prixMachine = machine.getPrix();
        JButton boutonAchat = new JButton("Acheter " + typeMachine + " - " + prixMachine + " pièces");
        boutonAchat.setBackground(Color.LIGHT_GRAY);
        boutonAchat.setForeground(Color.BLACK);
        boutonAchat.setFocusPainted(false);
        boutonAchat.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        boutonAchat.setPreferredSize(new Dimension(200, 40));
        boutonAchat.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    afficherSaisieQuantite(typeMachine, prixMachine, "machine");
                } else if (SwingUtilities.isLeftMouseButton(e)) {
                    afficherConfirmationAchat(typeMachine, prixMachine, "machine", 1);
                }
            }
        });

        panel.add(boutonAchat, BorderLayout.CENTER);
        optionsPanel.add(panel);
    }

    private void afficherSaisieQuantite(String item, int prix, String type) {
        confirmationPanel.removeAll();

        JTextField quantiteField = new JTextField(5);
        JLabel prixLabel = new JLabel("Prix total: 0 pièces");
        quantiteField.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) {updatePrix();}
            public void removeUpdate(DocumentEvent e) {updatePrix();}
            public void insertUpdate(DocumentEvent e) {updatePrix();}
            public void updatePrix() {
                try {
                    int quantite = Integer.parseInt(quantiteField.getText());
                    int prixTotal = quantite * prix;
                    prixLabel.setText("Prix total: " + prixTotal + " pièces");
                } catch (NumberFormatException ex) {
                    prixLabel.setText("Prix total: 0 pièces");
                }
            }
        });

        JButton confirmerButton = new JButton("Confirmer");
        confirmerButton.addActionListener(e -> {
            try {
                int quantite = Integer.parseInt(quantiteField.getText());
                afficherConfirmationAchat(item, prix, type, quantite);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Quantité invalide.");
            }
        });

        JButton annulerButton = new JButton("Annuler");
        annulerButton.addActionListener(e -> confirmationPanel.setVisible(false));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0;
        gbc.gridy = 0;
        confirmationPanel.add(new JLabel("Quantité:"), gbc);
        gbc.gridx = 1;
        confirmationPanel.add(quantiteField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 1;
        confirmationPanel.add(new JLabel("Prix total:"), gbc);
        gbc.gridx = 1;
        confirmationPanel.add(prixLabel, gbc);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        confirmationPanel.add(confirmerButton, gbc);
        gbc.gridy = 3;
        confirmationPanel.add(annulerButton, gbc);

        confirmationPanel.setVisible(true);
        this.revalidate();
        this.repaint();
    }

    private void afficherConfirmationAchat(String item, int prix, String type, int quantite) {
        confirmationPanel.removeAll();

        JLabel confirmationLabel = new JLabel("Confirmer l'achat de " + quantite + " " + item + "(s) pour " + (prix * quantite) + " pièces ?");
        JButton confirmerButton = new JButton("Confirmer");
        confirmerButton.addActionListener(e -> {
            if (type.equals("ressource")) {
                acheterRessource(item, prix, quantite);
            } else {
                acheterMachine(item, quantite);
            }
            confirmationPanel.setVisible(false);
        });

        JButton annulerButton = new JButton("Annuler");
        annulerButton.addActionListener(e -> confirmationPanel.setVisible(false));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        confirmationPanel.add(confirmationLabel, gbc);
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.CENTER;
        confirmationPanel.add(confirmerButton, gbc);
        gbc.gridx = 1;
        confirmationPanel.add(annulerButton, gbc);

        confirmationPanel.setVisible(true);
        this.revalidate();
        this.repaint();
    }

    private void acheterMachine(String typeMachine, int quantite) {
        Machine nouvelleMachine = null;
        switch (typeMachine) {
            case "Usine":
                nouvelleMachine = new Usine("Usine", map, null);
                break;
            case "Recolteuse Rapide":
                nouvelleMachine = new Recolteuse("Récolteuse Rapide", 6, false, 250, false, map, null, 700);
                break;
            case "Recolteuse XL":
                nouvelleMachine = new Recolteuse("Récolteuse XL", 36, false, 400, false, map, null, 1000);
                break;
            case "Recolteuse Polyvalente":
                nouvelleMachine = new Recolteuse("Récolteuse Polyvalente", 16, false, 600, true, map, null, 1000);
                break;
            case "Recolteuse Fragile":
                nouvelleMachine = new Recolteuse("Récolteuse Fragile", 16, true, 30, false, map, null, 1000);
                break;
        }

        if (nouvelleMachine != null) {
            int prix = nouvelleMachine.getPrix() * quantite;
            if (joueur.getArgent() >= prix) {
                joueur.setArgent(joueur.getArgent() - prix);
                for (int i = 0; i < quantite; i++) {
                    joueur.recolter(nouvelleMachine, false);
                }
                argentLabel.setText("Argent: " + joueur.getArgent());
                interaction.getVentePanel().rafraichirPanneauVente(); 

                // Suppression du message de confirmation d'achat
            } else {
                JOptionPane.showMessageDialog(this, "Vous n'avez pas assez d'argent pour acheter " + quantite + " " + typeMachine + "(s).");
            }
        }
    }

    public  JLabel getArgentLabel() {
        return argentLabel;
    }
    private void acheterRessource(String ressource, int prix, int quantite) {
        int prixTotal = prix * quantite;
        if (joueur.getArgent() >= prixTotal) {
            joueur.setArgent(joueur.getArgent() - prixTotal);
            Ressource nouvelleRessource = new Ressource(ressource, map, null, false); 
            for (int i = 0; i < quantite; i++) {
                switch (map.getAssets().getInfosRessources().get(ressource).getType()) {
                    case "Aliment" :
                        nouvelleRessource = new Aliment(ressource, map, null, map.getAssets().getInfosRessources().get(ressource).getPointsDeFaim(), map.getAssets().getInfosRessources().get(ressource).getPointsHydratation());
                        break;
                    case "Plante" :
                        nouvelleRessource = new Plante(ressource, map, null, false);
                        nouvelleRessource.transfertInventaire();
                        break;
                    case "Minerais" :
                        nouvelleRessource = new Minerais(ressource, map, null, map.getAssets().getInfosRessources().get(ressource).getRarete());
                        nouvelleRessource.setFarmable(false);
                        break;
                    case "Outil" :
                        nouvelleRessource = new Outil(ressource, map, null);
                        break;
                
                }
                joueur.recolter(nouvelleRessource, true);
            }
            argentLabel.setText("Argent: " + joueur.getArgent());
            interaction.getVentePanel().rafraichirPanneauVente();

            // Suppression du message de confirmation d'achat
        } else {
            JOptionPane.showMessageDialog(this, "Vous n'avez pas assez d'argent pour acheter " + quantite + " " + ressource + "(s).");
        }
    }
}