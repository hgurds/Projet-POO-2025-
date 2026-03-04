import Vue.Fenetre;
import java.io.File;

public class Jeu {

    public static void main(String[] args) {
        // Creer le repertoire Custom dans Assets car git empêche le commit de dossiers vides
        if(!(new File("./Assets/Custom").exists())) new File("./Assets/Defaut/").mkdirs();
        // Lancer le jeu
        new Fenetre();
    }
}
