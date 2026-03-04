package Modele;

public class Outil extends Ressource {

    private int durabilite = getMap().getAssets().getInfosRessources().get(getNom()).getDurabilite();

    public Outil(String nom, Map map , Tuile tuile) {
        super(nom, map, tuile, false);
    }

    public Outil cloner() {return new Outil(getNom(), getMap(), getTuile());}

    // GETTERS
    public boolean estCasse() {return durabilite <= 0;}
    public int getDegats() {return getMap().getAssets().getInfosRessources().get(getNom()).getDegats();}
    public int getEfficacite() {return getMap().getAssets().getInfosRessources().get(getNom()).getEfficacite();}
    public int getDurabilite() {return durabilite;}

    // SETTERS
    public void setDurabilite(int durabilite) {this.durabilite = durabilite;}
}