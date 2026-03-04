package Modele;

import java.util.ArrayList;

public class GestionMatriceMaps {
    
    // Générer une matrice de maps (monde global)
    public static void genererMatriceMaps(Map map) {
        ArrayList<ArrayList<Map>> maps = new ArrayList<ArrayList<Map>>();
        ArrayList<Map> bordureHaut = new ArrayList<Map>();
        for(int i = 0; i < 3; i++) {
            bordureHaut.add(null);
        }
        ArrayList<Map> arrayListInitiale = new ArrayList<Map>();
        arrayListInitiale.add(null);
        arrayListInitiale.add(map);
        arrayListInitiale.add(null);
        ArrayList<Map>bordureBas = new ArrayList<Map>();
        for(int i = 0; i < 3; i++) {
            bordureBas.add(null);
        }
        maps.add(bordureHaut);
        maps.add(arrayListInitiale);
        maps.add(bordureBas);
        map.setMaps(maps);
    }

    // Trouver les coordonnées d'une map dans la matrice du monde global
    public static Integer[] trouverMap(Map map) {
        Integer[] coordonnees = new Integer[2];
        for(ArrayList<Map> maps : map.getMaps()) {
            if(maps.contains(map)) {
                coordonnees[0] = map.getMaps().indexOf(maps);
                coordonnees[1] = maps.indexOf(map);
                return coordonnees;
            }
        }
        return coordonnees;
    }

    // Génerer un voisin selon l'orientation donnée
    public static Map genererVoisin(Map map, String orientation) {
        Integer[] coordonnees = trouverMap(map);
        Map nouvelleMap = null;
        int bordure = (orientation.equals("gauche") || orientation.equals("droite")) ? coordonnees[1].intValue() : coordonnees[0].intValue();
        int commune = (orientation.equals("gauche") || orientation.equals("droite")) ? coordonnees[0].intValue() : coordonnees[1].intValue();
        
        // Si je suis sur une bordure
        if(((orientation.equals("gauche") || orientation.equals("haut")) && bordure == 1) || ((orientation.equals("droite") || orientation.equals("bas")) && bordure == map.getMaps().get(0).size()-2)) {
            if (orientation.equals("gauche") || orientation.equals("droite")) genererEnX(map, commune, orientation, nouvelleMap = new Map(map.getAssets(), map.getJoueur(), map.getMaps(), map.getLumierePanel()));
            else genererEnY(map, bordure, commune, orientation, nouvelleMap = new Map(map.getAssets(), map.getJoueur(), map.getMaps(), map.getLumierePanel()));
        }
        else {
            int nouvellePosition = (orientation.equals("gauche") || orientation.equals("haut")) ? -1 : 1;
            bordure += nouvellePosition;
            if(orientation.equals("haut") || orientation.equals("bas")) {
                if(map.getMaps().get(bordure).get(commune) != null) return map.getMaps().get(bordure).get(commune);
                else map.getMaps().get(bordure).set(commune, nouvelleMap = new Map(map.getAssets(), map.getJoueur(), map.getMaps(), map.getLumierePanel()));
            }
            else  {
                if(map.getMaps().get(commune).get(bordure) != null) return map.getMaps().get(commune).get(bordure);
                else map.getMaps().get(commune).set(bordure, nouvelleMap = new Map(map.getAssets(), map.getJoueur(), map.getMaps(), map.getLumierePanel()));
            }
            
        }
        return nouvelleMap;
    }

    // Génerer une map sur l'axe X de la matrice
    public static void genererEnX(Map map, int bordure, String orientation, Map nouvelleMap) {
        ajouterBordureX(map);
        if(orientation.equals("gauche")) map.getMaps().get(bordure).set(1, nouvelleMap);
        else map.getMaps().get(bordure).set(map.getMaps().get(0).size()-2, nouvelleMap);
        ajouterBordureY(map);
    }

    // Génerer une map sur l'axe Y de la matrice
    public static void genererEnY(Map map, int bordure, int commune, String orientation, Map nouvelleMap) {
        ajouterBordureY(map);
        if(orientation.equals("haut")) map.getMaps().get(1).set(commune, nouvelleMap);
        else map.getMaps().get(map.getMaps().size()-2).set(commune, nouvelleMap);
        ajouterBordureX(map);
    }

    // Ajouter les bordures supérieures et inférieures à la matrice
    public static void ajouterBordureY(Map map) {
        ArrayList<Map> bordureHaut = new ArrayList<Map>();
        for (int i = 0; i < map.getMaps().get(0).size(); i++) bordureHaut.add(null);
        ArrayList<Map> bordureBas = new ArrayList<Map>();
        for (int i = 0; i < map.getMaps().get(0).size(); i++) bordureBas.add(null);
        map.getMaps().add(0, bordureHaut);
        map.getMaps().add(bordureBas);
    }

    // Ajouter les bordures gauches et droites à la matrice
    public static void ajouterBordureX(Map map) {
        for(ArrayList<Map> maps : map.getMaps()) {
            maps.add(1, null);
            maps.add(null);
        }
    }
}
