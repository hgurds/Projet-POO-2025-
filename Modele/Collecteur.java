package Modele;

public interface Collecteur {

    public int getX();
    public int getY();
    public Inventaire getInventaire();
    public Map getMap();

    // Verifie la proximité avec la Tuile passée en argument
    default boolean proximiteTuile(Tuile Tuile) {return (Math.abs(getX() - Tuile.getX()) <= 1 && Math.abs(getY() - Tuile.getY()) <= 1);}

    default boolean recolter(Collectable ressource, boolean copier) {
        Collectable copie = ressource;
        if(copier) copie = ressource.cloner();
        for (int i = 0; i < getInventaire().getRessources().length; i++) {
            if(getInventaire().getRessources()[i] != null) {
                if (getInventaire().getRessources()[i].getNom().equals(ressource.getNom())) {
                    if(ressource.getStack() + getInventaire().getRessources()[i].getStack() <= ressource.getStackMax()) {
                        ajouterRessource(copie, i, false);
                        return true;
                    }
                }
            }
        }
        if(getInventaire().getLibre() > 0) {
            for (int i = 0; i < getInventaire().getRessources().length; i++) {
                if (getInventaire().getRessources()[i] == null) {
                    ajouterRessource(copie, i, true);
                    return true;
                }
            }
        }
        return false;
    }

    // Recolte une ressource et la supprime de la map, transfère la collectable dans l'inventaire
    default void recolteParJoueur(Collectable ressource, boolean copier, Map map, Tuile tuile) {
            recolter(ressource, copier);
            tuile.retireCollectable();
            ressource.transfertInventaire();
            if(ressource instanceof Machine) map.getMachines().remove(ressource);
            else map.getRessources().remove(ressource);
    }

    // Ajoute une ressource à l'inventaire dans un stack existant ou crée un nouveau stack
    default void ajouterRessource(Collectable ressource, int index, boolean supprimeplace) {
        ressource.transfertInventaire();
        if(!supprimeplace)getInventaire().getRessources()[index].setStack(getInventaire().getRessources()[index].getStack() + ressource.getStack());
        else {
            Collectable copie = ressource;
            getInventaire().getRessources()[index] = copie;
            getInventaire().setLibre(getInventaire().getLibre() - 1);
        }
    }

}
