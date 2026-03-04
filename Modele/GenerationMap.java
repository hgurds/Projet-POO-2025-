package Modele;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class GenerationMap {
    
    // Méthode principale pour générer une map
    public static void generation(Map map){
        genererMap(map);
        genererMinerais(map);
        genererRessources(map);
        if(!map.getPremiereMap()) {
            genererMobs(map, false);
            genererMarchand(map);
        }
    }

    // Générer une map aléatoire
    public static void genererMap(Map map) {
        ArrayList<String> biomes = new ArrayList<>(Arrays.asList(map.getAssets().getBiomes().keySet().toArray(new String[0])));
        Tuile [][] chunk = new Tuile[16][16];
        if(Map.getLancement()) biomes.remove("Mer");
        String biome = biomes.get(new Random().nextInt(biomes.size()));
        map.setBiome(biome);
        for(int x = 0; x < 16; x++) {
            for(int y = 0; y < 16; y++) {
                if(!biome.equals("Mer")) chunk[x][y] = new Tuile(x, y, map.getAssets().getBiomes().get(biome).getTuiles().get(0),true, map);
                else chunk[x][y] = new Tuile(x, y, map.getAssets().getBiomes().get(biome).getTuiles().get(0),false, map);
            }
        }
        if(map.getAssets().getBiomes().get(biome).getTuiles().size() > 1 && map.getAssets().getBiomes().get(biome).getTuiles().get(1).equals("Eau")) {
            for(int i = 0; i < new Random().nextInt(3); i++) {
                boolean posee = false;
                while(!posee) {
                    int x = new Random().nextInt(16);
                    int y = new Random().nextInt(16);
                    if(chunk[x][y].estLibre()) {
                        chunk[x][y] = new Tuile(x, y, "Eau", false, map);
                        for(int j = 0; j < new Random().nextInt(4)+1; j++) {
                            for(int x2 = x-1; x2 <= x+1; x2++) {
                                for(int y2 = y-1; y2 <= y+1; y2++) {
                                    if(x2 >= 0 && x2 < 16 && y2 >= 0 && y2 < 16 && chunk[x2][y2].estLibre()) {
                                        chunk[x2][y2] = new Tuile(x2, y2, "Eau", false, map);
                                    }
                                }
                            }
                        }
                        posee = true;
                    }
                }
            }
            
        }
        if(Map.getLancement()) chunk[0][0].ajouteEntitee(map.getJoueur());
        map.setTuiles(chunk);
    }
    
    // Générer des ressources aléatoires sur la map
    public static void genererRessources(Map map) {
        for(int i = 0; i < map.getAssets().getBiomes().get(map.getBiome()).getRessources().size(); i++) {
            ArrayList<String> ressources = new ArrayList<String>(Arrays.asList(map.getAssets().getBiomes().get(map.getBiome()).getRessources().keySet().toArray(new String[0])));
            if(map.getAssets().getBiomes().get(map.getBiome()).getRessources().get(ressources.get(i))[0] == 0 && map.getAssets().getBiomes().get(map.getBiome()).getRessources().get(ressources.get(i))[1] == 0) continue;
            for(int j = 0; j < new Random().nextInt(map.getAssets().getBiomes().get(map.getBiome()).getRessources().get(ressources.get(i))[1]) + map.getAssets().getBiomes().get(map.getBiome()).getRessources().get(ressources.get(i))[0]; j++) {
                boolean posee = false;
                while(!posee) {
                    int x = new Random().nextInt(16);
                    int y = new Random().nextInt(16);
                    if(map.getTuiles()[x][y].estLibre()) {
                        Collectable ressource = null;
                        switch(map.getAssets().getInfosRessources().get(ressources.get(i)).getType()) {
                            case "Aliment" : ressource = new Aliment(ressources.get(i), map, map.getTuiles()[x][y], map.getAssets().getInfosRessources().get(ressources.get(i)).getPointsDeFaim(), map.getAssets().getInfosRessources().get(ressources.get(i)).getPointsHydratation()); break;
                            case "Plante" : ressource = new Plante(ressources.get(i), map, map.getTuiles()[x][y], true); break;
                            default : ressource = new Ressource(ressources.get(i), map, map.getTuiles()[x][y],true); break;
                        }
                        map.getTuiles()[x][y].ajouteCollectable(ressource);
                        if(ressource instanceof Ressource) map.getRessources().add((Ressource)ressource);
                        else map.getMachines().add((Machine)ressource);
                        posee = true;
                    }
                }
            }
        }
        map.getRessources().sort(Comparator.comparingInt(r -> ((Ressource)r).getTuile().getY()).thenComparingInt(r -> ((Ressource)r).getTuile().getX()));
    }
    
    // Générer des minerais aléatoires sur la map
    public static void genererMinerais(Map map) {
        ArrayList<String> ressources = new ArrayList<>(Arrays.asList(map.getAssets().getBiomes().get(map.getBiome()).getRessources().keySet().toArray(new String[0])));
        for (String ressourceNom : ressources) {
            ChargementAssets.ListeRessource ressourceInfo = map.getAssets().getInfosRessources().get(ressourceNom);
            if (ressourceInfo == null) continue;
            if (!ressourceInfo.getType().equals("Minerais")) continue;
            String rarete = ressourceInfo.getRarete();
            int minSpawn, maxSpawn;
            switch (rarete.toLowerCase()) {
                case "rare":
                    minSpawn = 0;
                    maxSpawn = 3;
                    break;
                case "lengendaire":
                    minSpawn = 0;
                    maxSpawn = 1;
                    break;
                case "commune":
                    minSpawn = 0;
                    maxSpawn = 3;
                    break;
                default:
                    minSpawn = 1;
                    maxSpawn = 3;
                    break;
            }
    
            int spawnCount = new Random().nextInt(maxSpawn - minSpawn + 1) + minSpawn;
            for (int j = 0; j < spawnCount; j++) {
                boolean posee = false;
                while (!posee) {
                    int x = new Random().nextInt(16);
                    int y = new Random().nextInt(16);
                    if (map.getTuiles()[x][y].estLibre()) {
                        Minerais minerai = new Minerais(ressourceNom, map, map.getTuiles()[x][y], rarete);
                        map.getTuiles()[x][y].ajouteCollectable(minerai);
                        map.getRessources().add(minerai);
                        posee = true;
                    }
                }
            }
        }
    }

    // Génerer des mobs aléatoires sur la map
    public static void genererMobs(Map map, boolean nocturne) {
        List<String> nomsmobs = new ArrayList<String>(map.getAssets().getInfosMobs().keySet());
        nomsmobs.remove("Marchand");
        ArrayList<String> mobsARetirer = new ArrayList<String>();
        if (!nocturne) {
            for(String mob : nomsmobs) if(map.getAssets().getInfosMobs().get(mob).estNocturne()) mobsARetirer.add(mob);
        }
        else for(String mob2 : nomsmobs) if(!map.getAssets().getInfosMobs().get(mob2).estNocturne()) mobsARetirer.add(mob2);
        for(String nom : mobsARetirer) nomsmobs.remove(nom);
        if(nomsmobs.isEmpty()) return;
        if(map.getBiome().equals("Mer")) return;
        Random random = new Random();
        int maxMobs = nocturne ? 6 : 3;
        if(map.getMobs().size() < maxMobs) {
            for(int i = 0; i < 3; i++) {
                if(map.getMobs().size() == maxMobs) break;
                boolean posee = false;
                while(!posee) {
                    int x = random.nextInt(16);
                    int y = random.nextInt(16);
                    if(map.getTuiles()[x][y].estLibre()) {
                        if(x == 0 && y == 0 && Map.getLancement()) continue;
                        int r = random.nextInt(nomsmobs.size());
                        Mob mob = new Mob(x, y, nomsmobs.get(r), map);
                        map.getTuiles()[x][y].ajouteEntitee(mob);
                        map.getMobs().add(mob);
                        posee = true;
                    }
                }
            }
        }
    }

    // Petit pourcentage de générer un marchand aléatoire sur la map
    public static void genererMarchand(Map map) {
        if(map.getBiome().equals("Mer") || new Random().nextInt(100) > 5) return;
        Random random = new Random();
        boolean posee = false;
        while(!posee) {
            int x = random.nextInt(16);
            int y = random.nextInt(16);
            if(map.getTuiles()[x][y].estLibre()) {
                if(map.getTuiles()[x][y].estLibre()) {
                    Marchand marchand = new Marchand(x, y, map);
                    map.getTuiles()[x][y].ajouteEntitee(marchand);
                    map.setMarchand(marchand);
                    posee = true;
                }
            }
        }
    }

}
