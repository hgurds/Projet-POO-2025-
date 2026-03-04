package Modele;

import java.util.HashMap;
import java.util.Iterator;
import javax.swing.*;

public interface Crafteur {

    // Lance la fabrication de la ressource
    default void lancerFabrication(String resultat, boolean repeter) {
        if (this.getInventaire().getEnCoursCraft()) return;
        if(!repeter == true) {
            if (possedeIngredients(resultat, false)) {
                switch(getInventaire().getCollecteur().getMap().getAssets().getInfosRessources().get(resultat).getType()) {
                    case "Aliment" : getInventaire().setRessourceEnCoursCraft(new Aliment(resultat, getMap(), getMap().getTuiles()[getX()][getY()], getMap().getAssets().getInfosRessources().get(resultat).getPointsDeFaim(), getMap().getAssets().getInfosRessources().get(resultat).getPointsHydratation())); break;
                    default : getInventaire().setRessourceEnCoursCraft(new Ressource(resultat, getMap(), getMap().getTuiles()[getX()][getY()], false)); break;
                }
                getInventaire().setTempsRestantCraft(getMap().getAssets().getRecettes().get(resultat).getTemps() / 1000);
                getInventaire().setEnCoursCraft(true);

                Timer timer = new Timer(1000, e -> fabriquerRecette(resultat));
                setTimerCraft(timer);
                timer.start();
                timer.setRepeats(true);
                return;
            }
        } 
        getInventaire().getIngredientsCraft().clear();
        getInventaire().setRessourceEnCoursCraft(null);
        if(Map.getJeuPanel().getInteraction().getCraftPanel() != null) Map.getJeuPanel().getInteraction().getCraftPanel().raffraichir();
    }

    // Fabrique la recette et relance la fabrication si c'est une machine
    default void fabriquerRecette(String resultat) {
        if(Map.getJeuPanel().getInteraction().getCraftPanel() != null) Map.getJeuPanel().getInteraction().getCraftPanel().raffraichir();
        getInventaire().setTempsRestantCraft(getInventaire().getTempsRestantCraft() - 1);
        if (getInventaire().getTempsRestantCraft() == -1) {
            getInventaire().setEnCoursCraft(false);
            getTimerCraft().stop();
            ajoutRecetteInventaire(resultat);
            Iterator<Collectable> iterator = getInventaire().getIngredientsCraft().iterator();
            while (iterator.hasNext()) {
                Collectable ingredient = iterator.next();
                int quantitéUtilisée = getMap().getAssets().getRecettes().get(resultat).getIngredients().get(ingredient.getNom());
                ingredient.setStack(ingredient.getStack() - quantitéUtilisée);
                if (ingredient.getStack() <= 0) {
                    for (int i = 0; i < getInventaire().getRessources().length; i++) {
                        if (getInventaire().getRessources()[i] != null && getInventaire().getRessources()[i].getNom().equals(ingredient.getNom())) {
                            getInventaire().getRessources()[i] = null;
                            break;
                        }
                    }
                    iterator.remove();
                }
            }
            if(getInventaire().getCollecteur() instanceof Usine) lancerFabrication(resultat, false);
            else lancerFabrication(resultat, true);
        }
    }

    // Ajouter le résultat du craft a l'inventaire du Collecteur
    default void ajoutRecetteInventaire(String resultat) {
        getInventaire().getCollecteur().recolter(getInventaire().getRessourceEnCoursCraft(), false);
    }

    // Vérifie que le Collecteur possède les ingredients nécessaires au craft
    default boolean possedeIngredients(String resultat, boolean test) {
        HashMap<String, Integer> ingredients = getMap().getAssets().getRecettes().get(resultat).getIngredients();
        for (String ingredient : ingredients.keySet()) {
            boolean possede = false;
            if(getInventaire().getRessources() == null) return false;
            for (Collectable ressource : getInventaire().getRessources()) {
                if (ressource != null && ressource.getNom().equals(ingredient) && ressource.getStack() >= ingredients.get(ingredient)) {
                    possede = true;
                    if(!test) {
                        if(!getInventaire().getIngredientsCraft().contains(ressource)) {
                            getInventaire().getIngredientsCraft().add(ressource);
                        }
                    }
                    break;
                }
            }
            if (!possede) return false;
        }
        return true;
    }

    // GETTERS
    public Inventaire getInventaire();
    public Map getMap();
    public int getX();
    public int getY();

    // SETTERS
    public void setTimerCraft(Timer timer);
    public Timer getTimerCraft();
    
}
