package Modele;

public class Minerais extends Ressource {
    private final String rarete ; 
    
    public Minerais(String nom, Map map, Tuile Tuile, String rarete) {
        super(nom, map, Tuile, true);
        this.rarete = rarete;
    }

    // Méthode nécessaire pour éviter la duplication en cas de recolte périodique
    public Minerais cloner() {return new Minerais(getNom(), getMap(), getTuile(), rarete);}

    // GETTERS
    public String getRarete() {return rarete;}

}
