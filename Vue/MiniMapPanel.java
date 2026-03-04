package Vue;

import Modele.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.ArrayList;

public class MiniMapPanel extends JPanel {

    private Map map;
    private ArrayList<ArrayList<Map>> maps;

    private double facteurZoom = 1.0;
    private int decalageX = 0, decalageY = 0;
    private int largeurCartePrecedente = 1, hauteurCartePrecedente = 1;

    private int tailleMap = 0;
    private JPanel mapsPanel;
    private Point dernierPointDrag = null;

    public MiniMapPanel(Map map) {
        this.map = map;
        this.maps = map.getMaps();
        setBounds(0, 0, Fenetre.getLONGUEUR(), Fenetre.getHAUTEUR());
        this.setLayout(new BorderLayout());
        this.setVisible(false);
    }

    public void initialiser() {
        JeuPanel.setPause(true);
        this.removeAll();
        if (map.getScreenshot() != null) tailleMap = map.getScreenshot().getWidth();
        mapsPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.scale(facteurZoom, facteurZoom);
                g2d.translate(decalageX / facteurZoom, decalageY / facteurZoom);
                int xJoueur = 1;
                int yJoueur = 1;
                for (int y = 1; y <= maps.size() - 2; y++) {
                    for (int x = 1; x <= maps.get(0).size() - 2; x++) {
                        if (maps.get(y).get(x) != null) {
                            if(map.getJoueur().getMap() == maps.get(y).get(x)) {xJoueur = x; yJoueur = y;}
                            Image capture = maps.get(y).get(x).getScreenshot();
                            g2d.drawImage(capture, x * tailleMap - tailleMap, y * tailleMap - tailleMap, tailleMap, tailleMap, null);
                            dessinerMachines(x, y, g2d);
                            if(maps.get(y).get(x).getMarchand() != null) dessinerMarchand(x, y, g2d); 
                            if(map.getJoueur().getMapsRessusciter().keySet().contains(maps.get(y).get(x))) dessinerPointRespawn(x, y, g2d, map);
                        } else {
                            g2d.setColor(Color.BLACK);
                            g2d.fillRect(x * tailleMap - tailleMap, y * tailleMap - tailleMap, tailleMap, tailleMap);
                        }
                    }
                }
                dessinerjoueur(xJoueur, yJoueur, g2d);
            }
        };

        mapsPanel.setPreferredSize(new Dimension((maps.size() - 2) * tailleMap, (maps.get(0).size() - 2) * tailleMap));
        mapsPanel.addMouseWheelListener(new MouseAdapter() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                Point pointSouris = e.getPoint(); 
                if (e.getPreciseWheelRotation() < 0) {
                    zoomAvant(pointSouris);
                } else {
                    zoomArriere(pointSouris);
                }
            }
        });
        mapsPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                dernierPointDrag = e.getPoint();
            }
        });
        mapsPanel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (dernierPointDrag != null) {
                    int dx = e.getX() - dernierPointDrag.x;
                    int dy = e.getY() - dernierPointDrag.y;
                    decalageX += dx;
                    decalageY += dy;
                    limiterDecalage();  
                    dernierPointDrag = e.getPoint();
                    mapsPanel.repaint();
                }
            }
        });

        if (maps.size() != hauteurCartePrecedente || maps.get(0).size() != largeurCartePrecedente) {
            int largeurActuelle = (largeurCartePrecedente * tailleMap);
            int hauteurActuelle = (hauteurCartePrecedente * tailleMap);
            int nouvelleLargeur = ((maps.get(0).size() - 2) * tailleMap);
            int nouvelleHauteur = ((maps.size() - 2) * tailleMap);
            decalageX -= (nouvelleLargeur - largeurActuelle) / 2 * facteurZoom - 1;
            decalageY -= (nouvelleHauteur - hauteurActuelle) / 2 * facteurZoom - 1;
            largeurCartePrecedente = maps.get(0).size() - 2;
            hauteurCartePrecedente = maps.size() - 2;
            limiterDecalage();
            mapsPanel.repaint();
        }

        this.add(mapsPanel, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void zoomAvant(Point pointSouris) {
        double zoomMaximum = 1.0;
        double zoomIncrement = 1.1;
        if (facteurZoom * tailleMap < tailleMap) {
            double ancienZoom = facteurZoom;
            facteurZoom *= zoomIncrement;
            if (facteurZoom * tailleMap > tailleMap) {
                facteurZoom = zoomMaximum;
            }
            ajusterDecalageZoom(pointSouris, ancienZoom);
        }
        if(facteurZoom > zoomMaximum) {
            facteurZoom = zoomMaximum;
            double ancienZoom = facteurZoom;
            ajusterDecalageZoom(pointSouris, ancienZoom);
        }
    }
    
    private void zoomArriere(Point pointSouris) {
        double zoomMinimum = 1.0 * tailleMap / ((maps.size() - 2) * tailleMap);
        if (facteurZoom >= zoomMinimum) {
            double ancienZoom = facteurZoom;
            facteurZoom /= 1.1;
            ajusterDecalageZoom(pointSouris, ancienZoom);
        }
        if(facteurZoom < zoomMinimum) {
            facteurZoom = zoomMinimum;
            double ancienZoom = facteurZoom;
            ajusterDecalageZoom(pointSouris, ancienZoom);
        }
    }

    private void ajusterDecalageZoom(Point pointSouris, double ancienZoom) {
        double positionXSourisAvantZoom = (pointSouris.x - decalageX) / ancienZoom;
        double positionYSourisAvantZoom = (pointSouris.y - decalageY) / ancienZoom;
        decalageX = (int) (pointSouris.x - positionXSourisAvantZoom * facteurZoom);
        decalageY = (int) (pointSouris.y - positionYSourisAvantZoom * facteurZoom);
        limiterDecalage();
        mapsPanel.revalidate();
        mapsPanel.repaint();
    }

    private void limiterDecalage() {
        int maxDecalageX = Math.max(0, (int) ((maps.size() - 2) * tailleMap * facteurZoom - getWidth()));
        int maxDecalageY = Math.max(0, (int) ((maps.get(0).size() - 2) * tailleMap * facteurZoom - getHeight()));

        if (facteurZoom <= 1.01 * tailleMap / ((maps.size() - 2) * tailleMap)) {
            decalageX = 0;
            decalageY = 0;
        } else {
            decalageX = Math.max(-maxDecalageX, Math.min(0, decalageX));
            decalageY = Math.max(-maxDecalageY, Math.min(0, decalageY));
        }
    }

    public void dessinerjoueur(int x, int y, Graphics2D g2d) {
        int joueurPosX = (x * tailleMap - tailleMap) + (tailleMap / 2);
        int joueurPosY = (y * tailleMap - tailleMap) + (tailleMap / 2);
        int tailleIconeJoueur = (int) (tailleMap * 0.15 / facteurZoom);
        g2d.drawImage(new ImageIcon("./Assets/Defaut/Interaction/" + map.getJoueur().getNom() + ".png").getImage(), joueurPosX - tailleIconeJoueur / 2, joueurPosY - tailleIconeJoueur / 2, tailleIconeJoueur, tailleIconeJoueur, null);
    }

    public void dessinerMachines(int x, int y, Graphics2D g2d) {
        Recolteuse recolteuse = new Recolteuse("Récolteuse", 0, false, 0, false, map, null, 0);
        recolteuse.setStack(0);
        Usine usine = new Usine("Usine", map, null);
        usine.setStack(0);
        for (Machine machine : maps.get(y).get(x).getMachines()) {
            if (machine instanceof Recolteuse) recolteuse.setStack(recolteuse.getStack() + 1);
            else usine.setStack(usine.getStack() + 1);
        }

        if (recolteuse.getStack() > 0) {
            int tailleIconeRecolteuse = Math.min((int) (tailleMap * 0.1 / facteurZoom), tailleMap);
            if(tailleIconeRecolteuse > tailleMap / 2) tailleIconeRecolteuse = tailleMap / 2;
            int recolteusePosX = x * tailleMap - tailleMap + 10;
            int recolteusePosY = y * tailleMap - tailleMap + 10;
            // Ajuster la taille de l'icône pour ne pas dépasser la taille de la carte
            g2d.drawImage(recolteuse.getImage().getImage(), recolteusePosX, recolteusePosY, tailleIconeRecolteuse, tailleIconeRecolteuse, null);
            g2d.setColor(Color.WHITE);
            g2d.setFont(ChargementAssets.getMc().deriveFont((float) (20 / facteurZoom)));
            String texteRecolteuse = String.valueOf(recolteuse.getStack());
            dessinerNombre(texteRecolteuse, recolteusePosX, recolteusePosY, tailleIconeRecolteuse, g2d);
        }

        if (usine.getStack() > 0) {
            int tailleIconeUsine = Math.min((int) (tailleMap * 0.1 / facteurZoom), tailleMap);
            if (tailleIconeUsine > tailleMap / 2) tailleIconeUsine = tailleMap / 2;
            int usinePosX = x * tailleMap - tailleMap + tailleMap - tailleIconeUsine - 10;
            int usinePosY = y * tailleMap - tailleMap + 10;
            g2d.drawImage(usine.getImage().getImage(), usinePosX, usinePosY, tailleIconeUsine, tailleIconeUsine, null);
            g2d.setColor(Color.WHITE);
            g2d.setFont(ChargementAssets.getMc().deriveFont((float) (20 / facteurZoom)));
            String texteUsine = String.valueOf(usine.getStack());
            dessinerNombre(texteUsine, usinePosX, usinePosY, tailleIconeUsine, g2d);
        }
    }

    public void dessinerPointRespawn(int x, int y, Graphics2D g2d, Map map) {
        ArrayList<Map> maps = new ArrayList<>(map.getJoueur().getMapsRessusciter().keySet());
        String index = "" + maps.indexOf(map);
        int tailleIconeLit = Math.min((int) (tailleMap * 0.1 / facteurZoom), tailleMap);
        if (tailleIconeLit > tailleMap) tailleIconeLit = tailleMap;
        int litPosX = x * tailleMap - tailleMap + 10;
        int litPosY = y * tailleMap - tailleIconeLit - 10;
        g2d.drawImage(new ImageIcon("./Assets/Defaut/Ressources/Lit.png").getImage(), litPosX, litPosY, tailleIconeLit, tailleIconeLit, null);
        dessinerNombre(index, litPosX, litPosY, tailleIconeLit, g2d);
    }
    

    public void dessinerMarchand(int x, int y, Graphics2D g2d) {
        int tailleIconeMarchand = Math.min((int) (tailleMap * 0.1 / facteurZoom), tailleMap);
        if (tailleIconeMarchand > tailleMap/2) tailleIconeMarchand = tailleMap/2;
        int marchandPosX = x * tailleMap - tailleMap + tailleMap - tailleIconeMarchand - 10;
        int marchandPosY = y * tailleMap - tailleIconeMarchand - 10;
        g2d.drawImage(new ImageIcon("./Assets/Defaut/Interaction/Marchand.png").getImage(), marchandPosX, marchandPosY, tailleIconeMarchand, tailleIconeMarchand, null);
    }

    public void dessinerNombre(String mot, int x, int y, int tailleIcone,Graphics2D g2d) {
        g2d.setColor(Color.WHITE); // Couleur du texte
        g2d.setFont(ChargementAssets.getMc().deriveFont((float) (20 / facteurZoom)));
        FontMetrics metrics = g2d.getFontMetrics();
        int textWidth = metrics.stringWidth(mot);
        int textHeight = metrics.getHeight();
        int textX = x + (tailleIcone - textWidth) / 2;
        int textY = y + (tailleIcone + textHeight) / 2;
        g2d.drawString(mot, textX, textY);
    }

}
