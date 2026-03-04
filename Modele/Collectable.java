package Modele;

import javax.swing.ImageIcon;

public interface Collectable {

    // Action à effectuer lors d'un transfert de la map vers un inventaire
    default void transfertInventaire() {return;}
    // Action à effectuer lors d'un transfert d'un inventaire vers la map
    default void transfertMap() {return;}
    
    // Méthode nécessaire afin d'éviter la duplication en cas de récolte périodique
    default Collectable cloner() {return null;}
    // Retirer le Collecteur (propriétaire) de l'objet
    default void retireCollecteur() {setCollecteur(null);}
    
    // GETTERS
    public abstract String getNom();
    public abstract int getStack();
    public abstract int getStackMax();
    public abstract ImageIcon getImage();
    public abstract Tuile getTuile();
    
    // SETTERS
    public abstract void setStack(int stack);
    public abstract void setTuile(Tuile Tuile);
    public abstract void setCollecteur(Collecteur Collecteur);
}
