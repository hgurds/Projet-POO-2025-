package Vue;

import Modele.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.io.*;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MenuMondePanel extends JLayeredPane {

    private String mode;
    private Fenetre fenetre;
    
    // Constructeur
    public MenuMondePanel(Fenetre fenetre, boolean creerMonde, String mode) {
        this.fenetre = fenetre;
        this.mode = mode;
        JPanel background = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(ChargementAssets.getMenuMondeBackground(), 0, 0, Fenetre.getLONGUEUR(), Fenetre.getHAUTEUR(), null);
            }
        };
        background.setBounds(0, 0, Fenetre.getLONGUEUR(), Fenetre.getHAUTEUR());
        this.add(background, DEFAULT_LAYER);
        if(creerMonde) panelCreerMonde();
        else panelChargerMonde();
    }

    // Panel de CREATION de monde ou de configuration
    public void panelCreerMonde() {
        JPanel info = new JPanel(new GridBagLayout());
        info.setOpaque(false);
        info.setBounds(0, Fenetre.getHAUTEUR()/16, Fenetre.getLONGUEUR(), Fenetre.getHAUTEUR());
        GridBagConstraints gbcInfo = new GridBagConstraints();
        gbcInfo.insets = new Insets(0, 0, 0, 0);
        gbcInfo.anchor = GridBagConstraints.CENTER;
        gbcInfo.gridx = 0;
        gbcInfo.gridy = 0;
        JLabel text = new JLabel("");
        text.setFont(ChargementAssets.getMc());
        text.setForeground(Color.RED);
        info.add(text, gbcInfo);
        JPanel menu = new JPanel(new GridBagLayout());
        menu.setOpaque(false);
        menu.setBounds(0, 0, Fenetre.getLONGUEUR(), Fenetre.getHAUTEUR());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 10, 0, 10);
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel label;
        if(mode.equals("Monde")) label = new JLabel("Creer un monde : ");
        else label = new JLabel("Creer une version : ");
        label.setFont(ChargementAssets.getMc());
        label.setForeground(Color.WHITE);
        menu.add(label, gbc);
        JTextField textField = new JTextField(15);
        textField.setDocument(new javax.swing.text.PlainDocument() {
            @Override
            public void insertString(int offs, String str, javax.swing.text.AttributeSet a) throws javax.swing.text.BadLocationException {
                if(offs == 0 && str.matches("[0-9 ]*")) return;
                if ((str.matches("[a-zA-Z0-9 ]*") && (getLength() + str.length()) <= 15)) super.insertString(offs, str, a);
            }
        });
        textField.setFont(ChargementAssets.getMc());
        textField.setForeground(Color.WHITE);
        textField.setCaretColor(Color.WHITE);
        textField.setBackground(Color.BLACK);
        textField.setBorder(BorderFactory.createCompoundBorder(textField.getBorder(), BorderFactory.createEmptyBorder(5, 3, 5, 3)));
        gbc.gridx++;
        menu.add(textField, gbc);
        JButton buttonValider = new JButton("Valider");
        buttonValider.setFont(ChargementAssets.getMc());
        buttonValider.setFocusPainted(false);
        buttonValider.setBorderPainted(false);
        buttonValider.setForeground(Color.GREEN);
        buttonValider.setBackground(new Color(110,110,110,255));
        buttonValider.addActionListener(e -> 
            SwingUtilities.invokeLater(() -> {
                if(textField.getText().length() == 0) {
                    text.setText("Veuillez entrer un nom valide ! (Alphanumérique)");
                    info.repaint();
                    return;
                }
                if(mode.equals("Monde")) {
                    File file = new File("./Sauvegardes/" + textField.getText() + ".save");
                    if(file.exists()) {
                        text.setText("Un monde avec ce nom existe deja !");
                        info.repaint();
                        return;
                    }
                    fenetre.lancerJeu(textField.getText(), null);
                }
                else {
                    if(new File("./Assets/Custom/" + textField.getText()).exists()) {
                        text.setText("Une version avec ce nom existe deja !");
                        info.repaint();
                        return;
                    }
                    Path sourceDir = Paths.get("./Assets/Defaut");
                    Path destinationDir = Paths.get("./Assets/Custom/" + textField.getText());
                    try {
                        Files.walk(sourceDir)
                        .forEach(sourcePath -> {
                            try {
                               
                                Path targetPath = destinationDir.resolve(sourceDir.relativize(sourcePath));
                                if (Files.isDirectory(sourcePath)) Files.createDirectories(targetPath);
                                else Files.copy(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);
                                fenetre.setContentPane(new MenuMondePanel(fenetre, false, "Version"));
                                fenetre.revalidate();
                            } catch (IOException ex) {}
                        });
                    } catch (IOException ez) {}
                }
            })
        );
        gbc.gridx++;
        menu.add(buttonValider, gbc);
        JButton buttonAnnuler = new JButton("Annuler");
        buttonAnnuler.setFont(ChargementAssets.getMc());
        buttonAnnuler.setFocusPainted(false);
        buttonAnnuler.setBorderPainted(false);
        buttonAnnuler.setForeground(Color.RED);
        buttonAnnuler.setBackground(new Color(110,110,110,255));
        buttonAnnuler.addActionListener(e -> {
            SwingUtilities.invokeLater(() -> {
                fenetre.setContentPane(fenetre.getMenuPanel());
                fenetre.revalidate();
            });
        });
        gbc.gridx++;
        menu.add(buttonAnnuler, gbc);
        this.add(menu, PALETTE_LAYER);
        this.add(info, MODAL_LAYER);
    }



    // Panel de CHARGEMENT de monde ou de configuration
    public void panelChargerMonde() {
        JPanel menu = new JPanel(new GridBagLayout());
        menu.setOpaque(false);
        menu.setBounds(0, 0, Fenetre.getLONGUEUR(), Fenetre.getHAUTEUR());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel label;
        if(mode.equals("Monde")) label = new JLabel("Charger un monde : ");
        else label = new JLabel("Charger une version : ");
        label.setFont(ChargementAssets.getMc());
        label.setForeground(Color.WHITE);
        menu.add(label, gbc);
        gbc.gridy++;
        JPanel mondesPanel = new JPanel(new GridBagLayout());
        mondesPanel.setOpaque(false);
        DefaultListModel<String> listModel = new DefaultListModel<>();
        if(mode.equals("Monde")) {
            File[] files = new File("./Sauvegardes/").listFiles();
            Arrays.sort(files, new Comparator<File>() {
                    @Override
                    public int compare(File f1, File f2) {
                        return Long.compare(f2.lastModified(), f1.lastModified());
                    }
                });
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            if (files != null) {
                for (File file : files) {
                    String nomFichier = file.getName().substring(0, file.getName().length() - 5) + " - " + sdf.format(file.lastModified());
                    listModel.addElement(nomFichier);
                }
            }
        }
        else {
            File[] files = new File[new File("./Assets/Custom/").listFiles().length +1];
            files[0] = new File("./Assets/Defaut");
            File[] files2 = new File("./Assets/Custom/").listFiles();
            Arrays.sort(files2, new Comparator<File>() {
                @Override
                public int compare(File f1, File f2) {
                    if (f1 == null) return 1;
                    if (f2 == null) return -1;
                    return Long.compare(f2.lastModified(), f1.lastModified());
                }
            });
            for(int i = 0; i<files2.length; i++) {
                files[i+1] = files2[i];
            }
            if (files != null) {
                for (File file : files) {
                    String nomFichier = file.getName();
                    listModel.addElement(nomFichier);
                }
            }
        }
        JList<String> mondeList = new JList<>(listModel);
        mondeList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return label;
            }
        });
        mondeList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        mondeList.setFont(ChargementAssets.getMc());
        mondeList.setForeground(Color.WHITE);
        mondeList.setBackground(Color.BLACK);
        mondeList.setFixedCellWidth(400);
        mondeList.setFixedCellHeight(100);
        mondeList.setVisibleRowCount(listModel.getSize());
        final String[] mondeSelectionne = {null};
        mondeList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                SwingUtilities.invokeLater(() -> {
                    if(e.getButton() == MouseEvent.BUTTON1) {
                        if(e.getY() > mondeList.getVisibleRowCount() * mondeList.getFixedCellHeight()) {mondeList.setSelectedValue(null, false); mondeSelectionne[0] = null; return;}
                        if(mondeSelectionne[0] != null && mondeSelectionne[0].equals(mondeList.getSelectedValue())) {
                            if(mode.equals("Monde")) fenetre.continuerJeu(mondeSelectionne[0].substring(0, mondeSelectionne[0].indexOf(" - ")));
                            else {
                                ChargementAssets.setCheminMenu(mondeSelectionne[0].equals("Defaut") ? "Defaut" : "Custom/" + mondeSelectionne[0]);
                                fenetre.rechargerVersion();
                            }
                            mondeList.removeMouseListener(this);
                        }
                        else mondeSelectionne[0] = mondeList.getSelectedValue();
                    }
                });
            }
        });
        JScrollPane scrollPane = new JScrollPane(mondeList);
        scrollPane.setPreferredSize(new Dimension(Fenetre.getLONGUEUR()/2, Fenetre.getHAUTEUR()/2));
        scrollPane.setBackground(Color.BLACK);
        scrollPane.setBorder(null);
        scrollPane.setFocusable(false);
        scrollPane.setWheelScrollingEnabled(true);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        mondesPanel.add(scrollPane);
        menu.add(mondesPanel, gbc);
        gbc.gridy++;
        if(!mode.equals("Monde")) {
            JButton buttonCreer = new JButton("Creer");
            buttonCreer.setFont(ChargementAssets.getMc());
            buttonCreer.setFocusPainted(false);
            buttonCreer.setBorderPainted(false);
            buttonCreer.setForeground(Color.GREEN);
            buttonCreer.setBackground(new Color(110, 110, 110, 255));
            buttonCreer.setPreferredSize(new Dimension(140, 35));
            buttonCreer.addActionListener(e -> {
                SwingUtilities.invokeLater(()-> {
                    fenetre.setContentPane(new MenuMondePanel(fenetre, true, "Version"));
                    fenetre.revalidate();
                });
            });
            menu.add(buttonCreer, gbc);
            gbc.gridy++;
            JButton buttonCharger = new JButton("Editer");
            buttonCharger.setFont(ChargementAssets.getMc());
            buttonCharger.setFocusPainted(false);
            buttonCharger.setBorderPainted(false);
            buttonCharger.setForeground(Color.BLUE);
            buttonCharger.setBackground(new Color(110, 110, 110, 255));
            buttonCharger.setPreferredSize(new Dimension(140, 35));
            menu.add(buttonCharger, gbc);
            gbc.gridy++;
        }
        JButton buttonSupprimer = new JButton("Supprimer");
        buttonSupprimer.setFont(ChargementAssets.getMc());
        buttonSupprimer.setFocusPainted(false);
        buttonSupprimer.setBorderPainted(false);
        buttonSupprimer.setForeground(Color.ORANGE);
        buttonSupprimer.setBackground(new Color(110, 110, 110, 255));
        buttonSupprimer.addActionListener(e -> {
            SwingUtilities.invokeLater(() -> {
                if(mondeSelectionne[0] == null) return;
            if(mode.equals("Monde")) {
                new File("./Sauvegardes/" + mondeSelectionne[0].substring(0, mondeSelectionne[0].indexOf(" - ")) + ".save").delete();
            }
            else {
                if(mondeSelectionne[0].equals("Defaut")) return;
                supprimerConfigurationRec(new File("./Assets/Custom/" + mondeSelectionne[0]));
                ChargementAssets.setCheminMenu("Defaut");
            }
            fenetre.setContentPane(new MenuMondePanel(fenetre, false, mode));
            fenetre.revalidate();
            });
        });
        buttonSupprimer.setPreferredSize(new Dimension(140, 35));
        menu.add(buttonSupprimer, gbc);
        gbc.gridy++;
        JButton buttonAnnuler = new JButton("Annuler");
        buttonAnnuler.setFont(ChargementAssets.getMc());
        buttonAnnuler.setFocusPainted(false);
        buttonAnnuler.setBorderPainted(false);
        buttonAnnuler.setForeground(Color.RED);
        buttonAnnuler.setBackground(new Color(110, 110, 110, 255));
        buttonAnnuler.setPreferredSize(new Dimension(140, 35));
        buttonAnnuler.addActionListener(e -> {
            SwingUtilities.invokeLater(() -> fenetre.rechargerVersion());
        });
        menu.add(buttonAnnuler, gbc);
        this.add(menu, PALETTE_LAYER);
        this.revalidate();
    }

    // Suppression récursive d'une configuration
    public static boolean supprimerConfigurationRec(File configuration) {
        if (configuration.isDirectory()) {
            File[] fichiers = configuration.listFiles();
            if (fichiers != null) {
                for (File fichier : fichiers) {
                    supprimerConfigurationRec(fichier);
                }
            }
        }
        return configuration.delete();
    }
    
}