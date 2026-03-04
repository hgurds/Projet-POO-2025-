package Modele;

import java.util.*;
import javax.swing.Timer;

public class Mob extends Entitee {

    int explosionTiming = 4;
    int panique = 0;
    int multiplicateurPanique = 1;
    int distanceFuite;

    // Constructeur
    public Mob(int x, int y, String nom, Map map) {
        super(x, y, nom, map);
        distanceFuite = 4;
        if(getMap().getAssets().getInfosMobs().get(nom).estHostile()) mouvementHostile();
        else if(getMap().getAssets().getInfosMobs().get(nom).estPeureux()) {
            distanceFuite = map.getTuiles().length;
            mouvementFuite();
        }
        else mouvementAleatoire();
    }

    // Mouvement aléatoire -> 50% de chance de bouger dans une direction toutes les 3 secondes
    public void mouvementAleatoire() {
        Timer timer = new Timer(getMap().getAssets().getInfosMobs().get(getNom()).getVitesse(), e -> {
            if(this.getMap().getJoueur().getMap() != this.getMap()) ((Timer)e.getSource()).stop();
            Random random = new Random();
            switch(random.nextInt(4)) {
                case 0 : 
                    if(random.nextInt(2) == 0 && getX() != 0) bouger(-1, 0);
                    else if(getX() != 15) bouger(1, 0);
                    else bouger(-1, 0);
                    break;
                case 1 :
                    if(random.nextInt(2) == 0 && getY() != 0) bouger(0, -1);
                    else if(getY() != 15) bouger(0, 1);
                    else bouger(0, -1);
                    break;
                default : break;
            }
        });
        getTimers().put("Mouvement", timer);
        timer.setRepeats(true);
        timer.start();
    }

    // Mouvement hostile -> se rapprocher du joueur lorsqu'il est à 4 blocks ou moins de distance
    public void mouvementHostile() {
        Timer timer = new Timer(getMap().getAssets().getInfosMobs().get(getNom()).getVitesse(), e -> {
            if(this.getMap() != getMap().getJoueur().getMap() || getPointsVie() <= 0) {
                ((Timer)e.getSource()).stop();
                return;
            }
            int joueurX = getMap().getJoueur().getX();
            int joueurY = getMap().getJoueur().getY();
            int distX = Math.abs(getX() - joueurX);
            int distY = Math.abs(getY() - joueurY);
            if (distX <= getMap().getAssets().getInfosMobs().get(getNom()).getDistance() && distY <= getMap().getAssets().getInfosMobs().get(getNom()).getDistance()) {
                if(distX == 1 && distY == 0 || distX == 0 && distY == 1 || distX == 1 && distY == 1) {
                    attaquer(getMap().getJoueur());
                    return;
                }
                int[][] directions = {{1, 0},{-1, 0},{0, 1},{0, -1}};
                Arrays.sort(directions, new Comparator<int[]>() {
                    @Override
                    public int compare(int[] dir1, int[] dir2) {
                        int newX1 = getX() + dir1[0];
                        int newY1 = getY() + dir1[1];
                        int newX2 = getX() + dir2[0];
                        int newY2 = getY() + dir2[1];

                        int dist1 = Math.abs(newX1 - joueurX) + Math.abs(newY1 - joueurY);
                        int dist2 = Math.abs(newX2 - joueurX) + Math.abs(newY2 - joueurY);
                        return Integer.compare(dist1, dist2);
                    }
                });
                for (int[] dir : directions) {
                    if(dir[0] + this.getX() < 0 || dir[0] + this.getX() > 15 || dir[1] + this.getY() < 0 || dir[1] + this.getY() > 15) continue;
                    if (bouger(dir[0], dir[1])) {
                        return;
                    }
                }
            }
        });
        getTimers().put("Mouvement", timer);
        timer.setRepeats(true);
        timer.start();
    }

    public void mouvementFuite() {
        panique = 10;
        if (getTimers().size() > 0) getTimers().get("Mouvement").stop();
        Timer timer = new Timer(getMap().getAssets().getInfosMobs().get(getNom()).getVitesse() / 4, e -> {
            if (this.getMap() != getMap().getJoueur().getMap() || getPointsVie() <= 0 || (!(getMap().getAssets().getInfosMobs().get(getNom()).estPeureux()) && panique < 0)) {
                ((Timer) e.getSource()).stop();
                multiplicateurPanique = 1;
                panique = 0;
                return;
            }
            int joueurX = getMap().getJoueur().getX();
            int joueurY = getMap().getJoueur().getY();
            int distX = Math.abs(getX() - joueurX);
            int distY = Math.abs(getY() - joueurY);
            if (distX <= distanceFuite && distY <= distanceFuite) {
                panique += 10;
                if(multiplicateurPanique > 1) multiplicateurPanique--;
                Random rand = new Random();
                if (rand.nextInt(100) < 70) {
                    int[][] directions = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                    Arrays.sort(directions, new Comparator<int[]>() {
                        @Override
                        public int compare(int[] dir1, int[] dir2) {
                            int newX1 = getX() + dir1[0];
                            int newY1 = getY() + dir1[1];
                            int newX2 = getX() + dir2[0];
                            int newY2 = getY() + dir2[1];
                            int dist1 = Math.abs(newX1 - joueurX) + Math.abs(newY1 - joueurY);
                            int dist2 = Math.abs(newX2 - joueurX) + Math.abs(newY2 - joueurY);
                            return Integer.compare(dist2, dist1);
                        }
                    });
                    for (int[] dir : directions) {
                        if (dir[0] + this.getX() < 0 || dir[0] + this.getX() > 15 || dir[1] + this.getY() < 0 || dir[1] + this.getY() > 15) continue;
                        if (bouger(dir[0], dir[1])) {
                            return;
                        }
                    }
                } else {
                    int[][] directions = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                    int[] randomDir = directions[rand.nextInt(directions.length)];
                    // Vérifier les limites de la carte avant de bouger
                    if (randomDir[0] + this.getX() >= 0 && randomDir[0] + this.getX() <= 15 &&
                        randomDir[1] + this.getY() >= 0 && randomDir[1] + this.getY() <= 15) {
                        bouger(randomDir[0], randomDir[1]);
                    }
                }
            } else {
                panique = panique - multiplicateurPanique;
                multiplicateurPanique += 1;
            }
        });
        getTimers().put("Mouvement", timer);
        timer.setRepeats(true);
        timer.start();
    }    

    // GETTERS
    public int getPanique() {return panique;}
    
    // SETTERS
    public void setPanique(int panique) {this.panique = panique;}

}
