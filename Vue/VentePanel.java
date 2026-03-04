package Vue;

import Modele.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class VentePanel extends JPanel {

    private Joueur joueur;
    private JLabel argentLabel;
    private JPanel confirmationPanel;
    private JPanel optionsPanel;

    public VentePanel(Joueur joueur, Map map, JLabel argentLabel) {
        this.joueur = joueur;
        this.argentLabel = argentLabel;
        this.setLayout(new BorderLayout());
        this.setBackground(Color.BLUE);

        optionsPanel = new JPanel(new GridLayout(0, 1, 10, 10));
        optionsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        optionsPanel.setBackground(Color.BLUE);
        afficherOptionsVente();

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

    private void afficherOptionsVente() {
        optionsPanel.removeAll();

        boolean hasItemsToSell = false;

        // Ajouter des boutons pour vendre des ressources
        for (Collectable item : joueur.getInventaire().getRessources()) {
            if (item != null) {
                hasItemsToSell = true;
                ajouterOptionVente(item);
            }
        }

        if (!hasItemsToSell) {
            JLabel noItemsLabel = new JLabel("Vous n'avez rien à vendre.");
            noItemsLabel.setForeground(Color.WHITE);
            noItemsLabel.setHorizontalAlignment(SwingConstants.CENTER);
            optionsPanel.add(noItemsLabel);
        }

        this.revalidate();
        this.repaint();
    }

    private void ajouterOptionVente(Collectable item) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        panel.setBackground(Color.GRAY); // Définir le fond gris pour les items
        if (item instanceof Machine) {panel.setBackground(Color.RED);;} else {panel.setBackground(Color.GREEN);}
        panel.setPreferredSize(new Dimension(200, 100));
        ImageIcon originalIcon = item.getImage();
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
        int prixVente;
        if (item instanceof Machine) {
            prixVente = ((Machine) item).getPrix() / 2;
        } else {
            prixVente = 5; 
        }
        
        JButton boutonVente = new JButton("Vendre " + item.getNom() + " - " + prixVente + " pièces");
        
        boutonVente.setBackground(Color.LIGHT_GRAY);
        boutonVente.setForeground(Color.BLACK);
        boutonVente.setFocusPainted(false);
        boutonVente.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        boutonVente.setPreferredSize(new Dimension(200, 40));
        boutonVente.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    afficherSaisieQuantite(item, prixVente);
                } else if (SwingUtilities.isLeftMouseButton(e)) {
                    afficherConfirmationVente(item, prixVente, 1);
                }
            }
        });

        panel.add(boutonVente, BorderLayout.CENTER);
        
        optionsPanel.add(panel);
    }

    private void afficherSaisieQuantite(Collectable item, int prix) {
        confirmationPanel.removeAll();

        JTextField quantiteField = new JTextField(5);
        JLabel prixLabel = new JLabel("Prix total: 0 pièces");
        quantiteField.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) {
                updatePrix();
            }
            public void removeUpdate(DocumentEvent e) {
                updatePrix();
            }
            public void insertUpdate(DocumentEvent e) {
                updatePrix();
            }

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
                afficherConfirmationVente(item, prix, quantite);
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

    private void afficherConfirmationVente(Collectable item, int prix, int quantite) {
        confirmationPanel.removeAll();

        JLabel confirmationLabel = new JLabel("Confirmer la vente de " + quantite + " " + item.getNom() + "(s) pour " + (prix * quantite) + " pièces ?");
        JButton confirmerButton = new JButton("Confirmer");
        confirmerButton.addActionListener(e -> {
            vendreItem(item, quantite);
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

    private void vendreItem(Collectable item, int quantite) {
        int prixVente = 5 * quantite;
        joueur.setArgent(joueur.getArgent() + prixVente);
        for (int i = 0; i < quantite; i++) {
            joueur.getInventaire().retirerCollectable(item, 1);
        }
        argentLabel.setText("Argent: " + joueur.getArgent());
        rafraichirPanneauVente();
    }

    public void rafraichirPanneauVente() {
        afficherOptionsVente();
    }
}