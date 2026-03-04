package Modele;

import java.util.*;
import javax.swing.Timer;

public class Usine extends Machine implements Crafteur {
    
    private int tempsRestantCraft;
    private ArrayList<Collectable> ingredientsCraft = new ArrayList<>();
    private Ressource recetteEnCoursCraft;
    private boolean enCoursCraft;
    
    

    public Usine(String nom, Map map, Tuile Tuile) {
        super(nom, 16,200, map, Tuile);
        this.enCoursCraft = false;
        
    }

    // SETTERS
    public void setTimerCraft(Timer timer) {super.setTimer(timer);}

    // GETTERS
    public int getTempsRestantCraft() {return this.tempsRestantCraft;}
    public Ressource getRecetteEnCoursCraft() {return this.recetteEnCoursCraft;}
    public ArrayList<Collectable> getIngredientsCraft() {return ingredientsCraft;}
    public boolean getEnCoursCraft() {return this.enCoursCraft;}
    public Timer getTimerCraft() {return super.getTimer();}
    
    

}
