package Vue;

import Modele.*;
import java.awt.*;
import javax.swing.*;

import java.awt.event.*;
import java.io.*;
import java.util.List;

public class MessagePanel extends JPanel {

    private Marchand marchand;
    private Joueur joueur;
    private JPanel messagePanel;
    private JScrollPane scrollPane;
    private String chatId;
    private JTextArea inputTextArea;

    // Constructeur
    public MessagePanel(Marchand marchand, Joueur joueur) {
        this.marchand = marchand;
        this.joueur = joueur;
        this.setLayout(new BorderLayout());
        this.setOpaque(false);
        this.messagePanel = new JPanel();
        messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.Y_AXIS));
        this.scrollPane = new JScrollPane(messagePanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(15);
        this.add(scrollPane, BorderLayout.CENTER);
        scrollPane.setBackground(new Color(0, 0, 0, 0));
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new BorderLayout());
        inputPanel.setOpaque(false);
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        inputTextArea = new JTextArea();
        inputTextArea.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                inputTextArea.setCaretPosition(inputTextArea.getDocument().getLength());
            }
        });
        
        inputTextArea.setFont(ChargementAssets.getMc());
        inputTextArea.setLineWrap(true);
        inputTextArea.setWrapStyleWord(true);
        inputTextArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.BLACK, 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        inputTextArea.setBackground(Color.WHITE);
        inputTextArea.setSize(new Dimension(getWidth(), 60));
        inputTextArea.setAutoscrolls(true);
        inputTextArea.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    if (e.isShiftDown()) {
                        inputTextArea.append("\n");
                    } else {
                        e.consume();
                        String message = inputTextArea.getText().trim();
                        if (!message.isEmpty()) {
                            envoyerMessage(message);
                            inputTextArea.setText("");
                        }
                    }
                }
            }
        });
        JScrollPane inputScrollPane = new JScrollPane(inputTextArea);
        inputScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        inputScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        inputScrollPane.setBorder(BorderFactory.createEmptyBorder());
        inputPanel.add(inputScrollPane, BorderLayout.CENTER);
        this.add(inputPanel, BorderLayout.SOUTH);
        this.setVisible(true);
        this.repaint();
        this.revalidate();
    }

    // Envoyer un message à l'IA
    public void envoyerMessage(String message) {
        addMessage(messagePanel, message, "./Assets/Defaut/Interaction/" + joueur.getNom() +".png", true);
        marchand.getListeEnvoyeur().add(joueur);
        marchand.getListeMessages().add(message);
        addMessage(messagePanel, ". . .", "./Assets/Defaut/Interaction/Marchand.png", false);
        SwingUtilities.invokeLater(() -> {
            scrollPane.getVerticalScrollBar().setValue(scrollPane.getVerticalScrollBar().getMaximum());
        });
        inputTextArea.setEditable(false);
        inputTextArea.setFocusable(false);
        inputTextArea.setBackground(Color.GRAY);
        SwingWorker<Void, String> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                ProcessBuilder processBuilder;
                if (chatId == null) {
                    processBuilder = new ProcessBuilder("./Modele/ConversationIAMarchand", message);
                } else {
                    processBuilder = new ProcessBuilder("./Modele/ConversationIAMarchand", message, chatId);
                }
                Process process = processBuilder.start();
                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                String line = reader.readLine();
                publish(line);
                String newChatId = reader.readLine();
                if (chatId == null) {
                    chatId = newChatId;
                }
                return null;
            }
            @Override
            protected void process(List<String> chunks) {
                messagePanel.remove(messagePanel.getComponent(messagePanel.getComponentCount() - 1));
                addMessage(messagePanel, chunks.get(0), "./Assets/Defaut/Interaction/Marchand.png", false);
                marchand.getListeEnvoyeur().add(marchand);
                marchand.getListeMessages().add(chunks.get(0));
                messagePanel.repaint();
                messagePanel.revalidate();
                SwingUtilities.invokeLater(() -> {
                    scrollPane.getVerticalScrollBar().setValue(scrollPane.getVerticalScrollBar().getMaximum());
                });
            }
            @Override
            protected void done() {
                inputTextArea.setEditable(true);
                inputTextArea.setFocusable(true);
                inputTextArea.requestFocus();
                inputTextArea.setBackground(Color.WHITE);
            }
        };
        worker.execute();
    }
    

    // Ajouter et afficher un message au panel de chat
    private void addMessage(JPanel panel, String text, String iconPath, boolean isSelf) {
        JPanel messagePanel = new JPanel();
        messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.X_AXIS)); // Disposition horizontale
        messagePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        messagePanel.setOpaque(false);
    
        JLabel iconLabel = new JLabel();
        ImageIcon icon = new ImageIcon(iconPath);
        icon = new ImageIcon(icon.getImage().getScaledInstance(getWidth()/10, getWidth()/10, Image.SCALE_DEFAULT));
        iconLabel.setIcon(icon);
        iconLabel.setOpaque(false);
    
        JTextArea textArea = new JTextArea(text);
        textArea.setFont(ChargementAssets.getMc());
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setEditable(false);
        textArea.setCaretColor(new Color(0,0,0,0));
        textArea.setBackground(isSelf ? new Color(173, 216, 230) : new Color(240, 240, 240));
        textArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.BLACK, 1), // Bordure noire
            BorderFactory.createEmptyBorder(5, 5, 5, 5) // Padding interne
        ));
        textArea.setSize(getWidth() - 100, Short.MAX_VALUE);
        textArea.setPreferredSize(null);
        textArea.setMaximumSize(new Dimension(getWidth() - getWidth()/10 - 10, textArea.getPreferredSize().height));
        if (isSelf) {
            messagePanel.add(Box.createHorizontalGlue());
            messagePanel.add(textArea);
            messagePanel.add(Box.createRigidArea(new Dimension(10, 0)));
            messagePanel.add(iconLabel);
        } else {
            messagePanel.add(iconLabel);
            messagePanel.add(Box.createRigidArea(new Dimension(10, 0)));
            messagePanel.add(textArea);
            messagePanel.add(Box.createHorizontalGlue());
        }
        panel.add(messagePanel);
        panel.revalidate();
        panel.repaint();
    }

    // Recuperer l'historique des messages d'un marchand
    public void recupererMessage() {
        for(int index = 0; index < marchand.getListeMessages().size(); index++) {
            if(marchand.getListeEnvoyeur().get(index) instanceof Joueur) addMessage(messagePanel, marchand.getListeMessages().get(index), "./Assets/Defaut/Interaction/"+ joueur.getNom() + ".png", true);
            else addMessage(messagePanel, marchand.getListeMessages().get(index), "./Assets/Defaut/Interaction/Marchand.png", false);
        }
    }

}
