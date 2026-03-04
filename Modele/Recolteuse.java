package Modele;

import java.util.Random;
import javax.swing.*;

public class Recolteuse extends Machine {
    
    private boolean fragile ;
    private int delai;
    private boolean allumee = false;
    private Tuile TuileCible;
    private boolean polyvalente;
    
    // Constructeur
    public Recolteuse (String nom , int taille, boolean fragile , int prix , boolean polyvalente, Map map, Tuile Tuile , int delai) {
        super(nom, taille, prix, map, Tuile);
        this.fragile = fragile ;
        this.polyvalente = polyvalente ;
        this.delai = delai ;
        
    }

    // Si la machine est fragile alors elle a 10% de chance de se casser lors d'une récolte
    private boolean peutSeCasser(){return fragile ? new Random().nextInt(100) < 8 : false;}

    // Retourne les usines ajacentes à la récolteuse
    private Usine getUsineAdjacente() {
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] dir : directions) {
            int x = this.getX() + dir[0];
            int y = this.getY() + dir[1];
            if (x >= 0 && x < this.getMap().getTuiles().length && y >= 0 && y < this.getMap().getTuiles()[0].length) {
                Tuile Tuile = this.getMap().getTuiles()[x][y];
                if (Tuile.getCollectable() instanceof Usine) {
                    return (Usine) Tuile.getCollectable();
                }
            }
        }
        return null;
    }

    // Transfère la ressource recupérée à l'usine adjacente
    private void transfererRessourceAUsine(Usine usine, Ressource ressource) {
        if (usine != null && ressource != null ) {
            this.getInventaire().retirerCollectable(ressource, 1);
            usine.getInventaire().ajouterRessourceUsine(ressource);
            for (String recette : usine.getMap().getAssets().getRecettes().keySet()) {
                if (usine.possedeIngredients(recette, false)) {
                    usine.lancerFabrication(recette, false);
                    break;
                }
            }
            usine.getInventaire().retirerCollectable(ressource, 1);
        }
    }
    
    // Récolter périodiquement la ressource à la tuile ciblée
    public void recolte() {
        if(TuileCible == null) return;
        timer = new Timer(delai, e -> {
            if (peutSeCasser()) {
                ((Timer)e.getSource()).stop();
                return;
            }
            if(TuileCible == null || !(TuileCible.getCollectable() instanceof Ressource)) return;
            Ressource ressource = (Ressource) TuileCible.getCollectable();
            if (ressource == null || !(ressource.estFarmable())) {((Timer)e.getSource()).stop(); return ; }
            if(inventaire.getLibre() <= 0 && inventaire.getRessources()[inventaire.getRessources().length - 1].getStack() == 64) {((Timer)e.getSource()).stop(); return;}
            Usine usineAdjacente = getUsineAdjacente();
            transfererRessourceAUsine(usineAdjacente, ressource);
            if(Map.getJeuPanel().getInteraction().getInventairePanelMachine() != null && Map.getJeuPanel().getInteraction().getInventairePanelMachine().getInventaire() == this.getInventaire()) {
                Map.getJeuPanel().getInteraction().getInventairePanelMachine().raffraichir();
            }
            if(!(ressource instanceof Plante)) recolter(ressource, true);
            else ((Plante)ressource).recolter(this);
            if(Map.getJeuPanel().getInteraction().getInventairePanelMachine() != null && Map.getJeuPanel().getInteraction().getInventairePanelMachine().getInventaire() == this.getInventaire()) Map.getJeuPanel().getInteraction().getInventairePanelMachine().raffraichir();
        });
        timer.start();
        timer.setRepeats(true);
    }

    // Allume la récolteuse
    public void allumer() {
        allumee = true;
        recolte();
    }

    // Éteint la récolteuse
    public void eteindre() {
        allumee = false;
        timer.stop();
    }

    // GETTERS
    public boolean estAllumee() {return this.allumee;}
    public Tuile getTuileCible() {return TuileCible;}
    public boolean estPolyvalente() {return polyvalente;}

    // SETTERS
    public void setTuileCible(Tuile ressource) {this.TuileCible = ressource;}

}
