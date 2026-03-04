package Vue;

import Modele.*;
import Modele.ChargementAssets.ListeRecettes;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

public class CraftPanel extends JPanel {

    private Inventaire inventaire;
    private JPanel ingredientsPanel;

    public CraftPanel(Inventaire inventaire) {
        this.inventaire = inventaire;
        this.setLayout(new BorderLayout());
        this.setBackground(Color.BLUE);
        raffraichir();
    }

    public void raffraichir() {
        this.removeAll();
        JPanel panelTexte = new JPanel(new BorderLayout());
        if (inventaire.getRessourceEnCoursCraft() == null) {
            panelTexte.add(new JLabel("Aucun craft en cours.", SwingConstants.CENTER));
        } else {
            panelTexte.add(new JLabel("Craft en cours : " + inventaire.getRessourceEnCoursCraft().getNom() + ", Temps Restant : " + inventaire.getTempsRestantCraft() + "s", SwingConstants.CENTER));
        }
        panelTexte.setBackground(Color.GRAY);
        this.add(panelTexte, BorderLayout.NORTH);

        JPanel crafts = new JPanel(new BorderLayout());
        JPanel listeRecettesPanel = new JPanel(new GridBagLayout());
        listeRecettesPanel.setBackground(Color.BLUE);
        GridBagConstraints gb = new GridBagConstraints();
        gb.gridx = 0;
        gb.gridy = 0;
        gb.fill = GridBagConstraints.BOTH;
        gb.insets = new Insets(0, 0, 0, 0);

        for (ListeRecettes recette : inventaire.getCollecteur().getMap().getAssets().getRecettes().values()) {
            JPanel recettePanel = new JPanel(new BorderLayout(10, 10));
            recettePanel.setBorder(BorderFactory.createLineBorder(Color.BLACK));
            recettePanel.setBackground(Color.LIGHT_GRAY);

            ChargementAssets.ListeRessource ressource = inventaire.getCollecteur().getMap().getAssets().getInfosRessources().get(recette.getNom());
            if (ressource != null && ressource.getImages() != null && !ressource.getImages().isEmpty()) {
                ImageIcon recetteIcon = ressource.getImages().get(0);
                Image originalImage = recetteIcon.getImage();
                Image scaledImage = originalImage.getScaledInstance(50, 50, Image.SCALE_SMOOTH);
                JLabel imageLabel = new JLabel(new ImageIcon(scaledImage));
                recettePanel.add(imageLabel, BorderLayout.WEST);
            } else {
                JLabel imageLabel = new JLabel("No Image");
                imageLabel.setPreferredSize(new Dimension(50, 50));
                recettePanel.add(imageLabel, BorderLayout.WEST);
            }

            StringBuilder ingredientsText = new StringBuilder();
            for (java.util.Map.Entry<String, Integer> ingredient : recette.getIngredients().entrySet()) {
                ingredientsText.append(ingredient.getKey())
                               .append(": ")
                               .append(ingredient.getValue())
                               .append(", ");
            }
            if (ingredientsText.length() > 0) {
                ingredientsText.setLength(ingredientsText.length() - 2);
            }
            JButton recetteButton = new JButton(recette.getNom() + " ->  ( "+ recette.getTemps() / 1000 + "s)");
            recetteButton.setPreferredSize(new Dimension(150, 30));
            recetteButton.setBackground(Color.BLACK);
            recetteButton.setForeground(Color.WHITE);
            recetteButton.setFocusPainted(false);
            recetteButton.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
            if (((Crafteur) inventaire.getCollecteur()).possedeIngredients(recette.getNom(), true)) {
                recetteButton.setForeground(Color.GREEN);
                recetteButton.addActionListener(e -> {
                    SwingUtilities.invokeLater(() -> ((Crafteur) inventaire.getCollecteur()).lancerFabrication(recette.getNom(), false));
                });
            } else {
                recetteButton.setForeground(Color.RED);
            }
            recettePanel.add(recetteButton, BorderLayout.CENTER);

            recetteButton.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if(JeuPanel.enPause() && (Map.getJeuPanel().getPausePanel().isVisible() || Map.getJeuPanel().getMinimapPanel().isVisible())) return;
                    recetteButton.setBackground(Color.GRAY);
                }

                @Override
                public void mouseExited(MouseEvent e) {recetteButton.setBackground(Color.BLACK);}

                @Override
                public void mouseClicked(MouseEvent e) {
                    if (SwingUtilities.isRightMouseButton(e)) {
                        if(JeuPanel.enPause() && (Map.getJeuPanel().getPausePanel().isVisible() || Map.getJeuPanel().getMinimapPanel().isVisible())) return;
                        afficherIngredients(recette);
                    }
                }
            });

            listeRecettesPanel.add(recettePanel, gb);
            gb.gridy++;
        }

        JScrollPane scrollPane = new JScrollPane(listeRecettesPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        listeRecettesPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        crafts.add(scrollPane, BorderLayout.CENTER);
        this.add(crafts, BorderLayout.CENTER);

        ingredientsPanel = new JPanel(new GridLayout(0, 1, 10, 10));
        ingredientsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        ingredientsPanel.setBackground(Color.CYAN);
        this.add(ingredientsPanel, BorderLayout.SOUTH);

        this.revalidate();
        this.repaint();
    }

    private void afficherIngredients(ListeRecettes recette) {
        ingredientsPanel.removeAll();
        for (java.util.Map.Entry<String, Integer> ingredient : recette.getIngredients().entrySet()) {
            JPanel ingredientPanel = new JPanel(new BorderLayout(5, 5));
            ingredientPanel.setBackground(Color.LIGHT_GRAY);

            ChargementAssets.ListeRessource ressource = inventaire.getCollecteur().getMap().getAssets().getInfosRessources().get(ingredient.getKey());
            if (ressource != null && ressource.getImages() != null && !ressource.getImages().isEmpty()) {
                ImageIcon ingredientIcon = ressource.getImages().get(0);
                Image originalImage = ingredientIcon.getImage();
                Image scaledImage = originalImage.getScaledInstance(20, 20, Image.SCALE_SMOOTH);
                JLabel imageLabel = new JLabel(new ImageIcon(scaledImage));
                ingredientPanel.add(imageLabel, BorderLayout.WEST);
            } else {
                JLabel imageLabel = new JLabel("No Image");
                imageLabel.setPreferredSize(new Dimension(20, 20));
                ingredientPanel.add(imageLabel, BorderLayout.WEST);
            }

            JLabel ingredientLabel = new JLabel(ingredient.getKey() + ": " + ingredient.getValue());
            ingredientPanel.add(ingredientLabel, BorderLayout.CENTER);

            ingredientsPanel.add(ingredientPanel);
        }
        ingredientsPanel.revalidate();
        ingredientsPanel.repaint();
    }
}