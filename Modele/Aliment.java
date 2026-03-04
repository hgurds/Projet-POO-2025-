package Modele;

public class Aliment extends Ressource {
    
    private final int valeurNutritive;
    private final int valeurHydratation ; 
    
    // Constructeur
    public Aliment(String nom, Map map, Tuile Tuile, int valeurNutritive, int valeurHydratation) {
        super(nom, map, Tuile, true);
        this.valeurNutritive = valeurNutritive;
        this.valeurHydratation = valeurHydratation ;
    }

    // Utiliser (manger) un aliment
    public void utiliser(Joueur joueur) {
        if (joueur != null) {
            int pointsDeVieGagnes = valeurNutritive / 4;
            for(int i = 0; i < pointsDeVieGagnes; i++) {
                if(joueur.getPointsVie() + 1 > getMap().getAssets().getInfosJoueur().getPointsVie()) break;
                else joueur.setPointsvie(joueur.getPointsVie() + 1);
            }
            joueur.setFaim(joueur.getFaim() + valeurNutritive);
            if(joueur.getFaim() > 200) {
                joueur.setPointsvie(-1);
                joueur.estMort("Vous êtes mort d'obésité !", true);
            }
            joueur.setHydratation(joueur.getHydratation() + valeurHydratation);
            if(joueur.getHydratation() > 200) {
                joueur.setPointsvie(-1);
                joueur.estMort("Vous êtes mort de surhydratation !", true);
            }
        }
    }

    // Méthode nécessaire afin d'éviter la duplication en cas de récolte périodique
    public Aliment cloner() {return new Aliment(getNom(), getMap(), getTuile(), valeurNutritive, valeurHydratation);}
    
    // GETTERS
    public int getValeurNutritive() {return this.valeurNutritive;}
    public int getValeurHydratation() {return this.valeurHydratation;}
    
}
