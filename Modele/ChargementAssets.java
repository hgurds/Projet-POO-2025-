package Modele;

import Vue.*;
import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.util.*;
import javax.imageio.*;
import javax.swing.*;

public class ChargementAssets implements Serializable {

    public class ListeRessource implements Serializable {
        private Integer tempsDeCroissance, phaseDeCroissanceMax, pointsDeFaim, pointsHydratation, efficacite, degats, durabilite, phaseDeCasse;
        private String drop, dropCasse;
        private ArrayList<ImageIcon> images;
        private String type;
        private ArrayList<String> biomes;
        private String rarete;


        public ListeRessource(ArrayList<ImageIcon> images, String type) {
            this.images = images;
            this.type = type;
        }
        public ListeRessource(ArrayList<ImageIcon> images, String type, String rarete) {
            this(images, type); 
            this.rarete = rarete; 
        }
        
        public ListeRessource(ArrayList<ImageIcon> images, String type, Integer tempsDeCroissance, Integer phaseDeCroissanceMax, String drop, Integer phaseDeCasse, String dropCasse) {
            this(images, type);
            this.tempsDeCroissance = tempsDeCroissance;
            this.phaseDeCroissanceMax = phaseDeCroissanceMax;
            this.drop = drop;
            this.phaseDeCasse = phaseDeCasse;
            this.dropCasse = dropCasse;
        }

        public ListeRessource(ArrayList<ImageIcon> images, String type, Integer pointsDeFaim, Integer pointsHydratation) {
            this(images, type);
            this.pointsDeFaim = pointsDeFaim;
            this.pointsHydratation = pointsHydratation;
            
        }
        public ListeRessource(ArrayList<ImageIcon> images, String type, int efficacite, int degats, int durabilite) {
            this(images, type);
            this.efficacite = efficacite;
            this.degats = degats; 
            this.durabilite = durabilite;
        }

        public Integer getTempsDeCroissance() {return tempsDeCroissance;}
        public Integer getPhaseDeCroissanceMax() {return phaseDeCroissanceMax;}
        public Integer getPhaseDeCasse() {return phaseDeCasse;}
        public ArrayList<ImageIcon> getImages() {return images;}
        public String getDrop() {return drop;}
        public Integer getPointsDeFaim() {return pointsDeFaim;}
        public Integer getPointsHydratation() {return pointsHydratation;}
        public String getRarete() {return rarete;}
        public String getType() {return type;}
        public int getDegats() {return degats;}
        public int getDurabilite() {return durabilite;}
        public int getEfficacite() {return efficacite;}
        public String getdropCasse() {return dropCasse;}
    }
    
    public class ListeBiome implements Serializable {
        private ArrayList<String> Tuiles;
        private ArrayList<String> transitions;
        private HashMap<String, int[]> ressources;
        private HashMap<String, int[]> mobs;

        public ListeBiome(ArrayList<String> transitions, ArrayList<String> Tuiles, HashMap<String, int[]> ressources, HashMap<String, int[]> mobs) {
            this.transitions = transitions;
            this.Tuiles = Tuiles;
            this.ressources = ressources;
            this.mobs = mobs;
        }

        public ArrayList<String> getTuiles() {return Tuiles;}
        public ArrayList<String> getTransitions() {return transitions;}
        public HashMap<String, int[]> getRessources() {return ressources;}
        public HashMap<String, int[]> getMobs() {return mobs;}
    }

    public class ListeRecettes implements Serializable {
        private HashMap<String, Integer> ingredients;
        private String resultat;
        private int temps;

        public ListeRecettes(HashMap<String, Integer> ingredients, int temps, String resultat) {
            this.ingredients = ingredients;
            this.temps = temps;
            this.resultat = resultat;
        }

        public HashMap<String, Integer> getIngredients() {return ingredients;}
        public int getTemps() {return temps;}
        public String getNom() {return resultat;}
    }

    public class ListeMob implements Serializable {
        private ArrayList<ImageIcon> skins = new ArrayList<ImageIcon>();
        private int pointsvie, vitesse, degats, distance;
        private String drop;
        private String typeattaque;
        private boolean nocturne, peureux, estHostile;

        public ListeMob(ArrayList<ImageIcon> skins, int pointsvie, int vitesse, String drop, boolean estNocturne, boolean estPeureux, boolean estHostile, int distance, int degats,  String typeattaque) {
            this.skins = skins;
            this.pointsvie = pointsvie;
            this.vitesse = vitesse;
            this.drop = drop;
            this.estHostile = estHostile;
            this.degats = degats;
            this.distance = distance;
            this.typeattaque = typeattaque;
            this.nocturne = estNocturne;
            this.peureux = estPeureux;
        }

        public ArrayList<ImageIcon> getSkins() {return skins;}
        public int getPointsVie() {return pointsvie;}
        public int getVitesse() {return vitesse;}
        public int getDegats() {return degats;}
        public int getDistance() {return distance;}
        public String getDrop() {return drop;}
        public boolean estHostile() {return this.estHostile;}
        public String getTypeattaque() {return typeattaque;}
        public boolean estNocturne() {return nocturne;}
        public boolean estPeureux() {return peureux;}
    }

    public class ListeJoueur implements Serializable {
        private HashMap<String, ArrayList<ImageIcon>> skins;
        private int pointsVie, degats, distance, argent;
        private String typeattaque;

        public ListeJoueur(HashMap<String, ArrayList<ImageIcon>> skins, int pointsVie, int degats, String typeattaque, int distance, int argent) {
            this.skins = skins;
            this.pointsVie = pointsVie;
            this.degats = degats;
            this.distance = distance;
            this.argent = argent;
            this.typeattaque = typeattaque;
        }

        public HashMap<String, ArrayList<ImageIcon>> getSkins() {return skins;}
        public int getPointsVie() {return pointsVie;}
        public int getDegats() {return degats;}
        public int getDistance() {return distance;}
        public int getArgent() {return argent;}
        public String getTypeattaque() {return typeattaque;}
    }
    
    public class ListeTuiles implements Serializable {
        private ImageIcon image;
        private boolean estLibre;
        private boolean genereeAleatoirement;

        public ListeTuiles(ImageIcon image, boolean estLibre, boolean genereeAleatoirement) {
            this.image = image;
            this.estLibre = estLibre;
            this.genereeAleatoirement = genereeAleatoirement;
        }

        public ImageIcon getImage() {return image;}
        public boolean estLibre() {return estLibre;}
        public boolean genereeAleatoirement() {return genereeAleatoirement;}

    }

    private static String cheminMenu = "Defaut";
    private String cheminressources;
    private HashMap<String, ListeBiome> biomes = new HashMap<String, ListeBiome>();
    private HashMap<String, ListeTuiles> infosTuiles = new HashMap<String, ListeTuiles>();
    private HashMap<String, ImageIcon> imagesMachines = new HashMap<String, ImageIcon>();
    private HashMap<String, ListeRessource> infosRessources = new HashMap<String, ListeRessource>();
    private HashMap<String, ListeRecettes> recettes = new HashMap<String, ListeRecettes>();
    private HashMap<String, ListeMob> infosMobs = new HashMap<String, ListeMob>();
    
    private ListeJoueur infosJoueur;
    private static Font mc;
    private transient static BufferedImage backgroundImage, menuMondeBackground;
    private static ImageIcon logo;
    private ImageIcon onIcon;
    private ImageIcon offIcon;
    private ImageIcon coinIcon;
    private ImageIcon CoeurIcon;
    private ImageIcon ViandeIcon;
    private ImageIcon EauIcon;
    private static ImageIcon textureManquante;
    
    
    public ChargementAssets() {
        cheminressources = cheminMenu;
        if(!new File("./Assets/" + cheminressources + "/Ressources").exists()) new File("./Assets/" + cheminressources + "/Ressources").mkdirs();
    }

    public static void creerTextureManquante() {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_RGB);
        Graphics g = image.getGraphics();
        Color violet = new Color(255, 0, 255);
        Color noir = Color.BLACK;
        Color blanc = Color.WHITE;
        g.setColor(blanc);
        g.fillRect(0, 0, 16, 16);
        g.setColor(violet);
        g.fillRect(0, 0, 8, 8);
        g.setColor(noir);
        g.fillRect(8, 0, 8, 8);
        g.setColor(noir);
        g.fillRect(0, 8, 8, 8);
        g.setColor(violet);
        g.fillRect(8, 8, 8, 8);
        g.dispose();
        textureManquante = new ImageIcon(image);
    }

    public void creerConfigVide(File chemin, String... arguments) {
        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter(chemin + "/config.txt"));
            for(String argument : arguments) {
                bw.write(argument);
                bw.newLine();
            }
            bw.close();
        } catch (IOException e) {}
    }

    // Charger toutes les images nécessaires au menus
    public static void chargerRessourcesMenu() {
        creerTextureManquante();
        try {
            mc = Font.createFont(Font.TRUETYPE_FONT, new File("./Assets/Defaut/Fonts/Minecraft.otf")).deriveFont((float)(Fenetre.getLONGUEUR()/54));
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            ge.registerFont(mc);
        } catch (IOException | FontFormatException e) {mc = new Font("Arial", Font.BOLD, Fenetre.getLONGUEUR()/54);}
        try {backgroundImage = ImageIO.read(new File("./Assets/Defaut/Menu/Background.png"));} catch (IOException e) {backgroundImage = (BufferedImage) textureManquante.getImage();}
        try {menuMondeBackground = ImageIO.read(new File("./Assets/Defaut/Menu/MenuMondeBackground.png"));} catch (IOException e) {menuMondeBackground = (BufferedImage) textureManquante.getImage();}
        try {logo = new ImageIcon(ImageIO.read(new File("./Assets/Defaut/Menu/Logo.png")));} catch (IOException e) {logo = textureManquante;}
    }
    
    // Charger toutes les images nécessaires au jeu
    public void chargerRessourcesJeu(Map map) {
        boolean tentative = false;
        try {
            loadTuiles();
            loadRessources();
            loadEntitees();
            loadBiomes();
            loadRecettes();
            for(File file : new File("./Assets/" + cheminressources + "/Machine").listFiles()) {
                if(file.isFile()) imagesMachines.put(file.getName().substring(0, file.getName().lastIndexOf(".")), new ImageIcon(ImageIO.read(file)));
            }
            chargerImagesBoutons();
       } catch (IOException e) {
            if(!tentative) {
                System.out.println("Erreur critique lors du chargement des ressources du jeu. Chargement des ressources par défaut.");
                cheminressources = "Defaut";
                chargerRessourcesJeu(map);
                tentative = true;
            }
       }
    }

    // Charger les biomes
    public void loadBiomes() {
        try {
            for(File dossier : new File("./Assets/" + cheminressources + "/Biomes/").listFiles(File :: isDirectory)) {
                ArrayList<String> transitions = new ArrayList<String>();
                ArrayList<String> Tuiles = new ArrayList<String>();
                HashMap<String, int[]> ressources = new HashMap<String, int[]>();
                HashMap<String, int[]> mobs = new HashMap<String, int[]>();
                File config = new File(dossier + "/config.txt");
                if(config.exists()) {
                    BufferedReader br = new BufferedReader(new FileReader(dossier+ "/config.txt"));
                    String ligne = br.readLine();
                    String[] biomestransitions = ligne.split(",");
                    for(String biome : biomestransitions) transitions.add(biome);
                    ligne = br.readLine();
                    for(String Tuile : ligne.split(",")) {
                        if(!infosTuiles.containsKey(Tuile)) {
                            System.out.println("[Info Version -]" + cheminMenu + "La tuile " + Tuile + " n'existe pas pour le biome " + dossier.getName() + ".");
                            ListeTuiles listeTuile = new ListeTuiles(textureManquante, true, false);
                            infosTuiles.put(Tuile, listeTuile);
                        }
                        Tuiles.add(Tuile);
                    }
                    ligne = br.readLine();
                    for(String ressource : ligne.split(",")) {
                        String[] ressourceinfo = ressource.split(":");
                        if(!infosRessources.containsKey(ressourceinfo[0])) {
                            System.out.println("[Info Version - " + cheminMenu + "] La ressource " + ressourceinfo[0] + " n'existe pas pour le biome " + dossier.getName() + ".");
                            ListeRessource listeRessource = new ListeRessource(new ArrayList<ImageIcon>(), "Ressource");
                            infosRessources.put(ressourceinfo[0], listeRessource);
                        }
                        ressources.put(ressourceinfo[0], new int[]{Integer.valueOf(ressourceinfo[1]), Integer.valueOf(ressourceinfo[2])});
                    }
                    ligne = br.readLine();
                    for(String mob : ligne.split(",")) {
                        String[] mobinfo = mob.split(":");
                        mobs.put(mobinfo[0], new int[]{Integer.valueOf(mobinfo[1]), Integer.valueOf(mobinfo[2])});
                    }
                    br.close();
                }
            biomes.put(dossier.getName(), new ListeBiome(transitions, Tuiles, ressources, mobs));
            }
        } catch (Exception e) {}
    }

    // Charger les images de Tuiles
    public void loadTuiles() {
        try {
            for (File dossiers : new File("./Assets/" + cheminressources + "/Tuiles/").listFiles(File :: isDirectory)) {
                BufferedReader br = new BufferedReader(new FileReader(dossiers + "/config.txt"));
                boolean libre = Boolean.parseBoolean(br.readLine().split(" ")[0]);
                boolean genereeAleatoirement = Boolean.parseBoolean(br.readLine().split(" ")[0]);
                br.close();
                ImageIcon image = null;
                if(new File(dossiers + "/" + dossiers.getName() + ".png").exists()) {
                    image = new ImageIcon(ImageIO.read(new File(dossiers + "/" + dossiers.getName() + ".png")));
                }
                else image = textureManquante;
                infosTuiles.put(dossiers.getName(), new ListeTuiles(image, libre, genereeAleatoirement));
            }
        }catch (IOException e) {}
    }

    public void loadEntitees() {
        loadJoueur();
        loadMobs();
    }

    // Charger les informations du joueur
    public void loadJoueur() {
        try {
            if(!new File("./Assets/" + cheminressources + "/Joueur/").exists()) new File("./Assets/" + cheminressources + "/Joueur/").mkdirs();
            File chemin = new File("./Assets/" + cheminressources + "/Joueur/");
            File[] dossiers = chemin.listFiles(File::isDirectory);
            if(!new File(chemin + "/config.txt").exists()) creerConfigVide(chemin, "100", "5", "melee", "1", "0");
            BufferedReader br = new BufferedReader(new FileReader(chemin + "/config.txt"));
            int pointsVie = Integer.valueOf(br.readLine().split(" ")[0]);
            int degats = Integer.valueOf(br.readLine().split(" ")[0]);
            String typeattaque = br.readLine().split(" ")[0];
            int distance = Integer.valueOf(br.readLine().split(" ")[0]);
            int argent = Integer.valueOf(br.readLine().split(" ")[0]);
            br.close();
            HashMap<String, ArrayList<ImageIcon>> skins = new HashMap<>();
            for(File dossier : dossiers) {
                if(!(dossier.getName().equals("0") || dossier.getName().equals("1"))) continue;
                ArrayList<ImageIcon> images = new ArrayList<ImageIcon>();
                File [] fichiers = dossier.listFiles();
                Arrays.sort(fichiers, (f1, f2) -> f1.getName().compareToIgnoreCase(f2.getName()));
                for(File fichier : fichiers) images.add(new ImageIcon(ImageIO.read(fichier)));
                skins.put(dossier.getName(), images);
            }
            if(skins.size() < 2) {
                ArrayList<ImageIcon> images = new ArrayList<ImageIcon>();
                images.add(textureManquante);
                images.add(textureManquante);
                if(skins.size() == 1) {
                    String nom = skins.keySet().iterator().next();
                    skins.put(nom.equals("0") ? "1" : "0", images);
                }
                else {
                    skins.put("0", images);
                    skins.put("1", images);
                }
            }
            this.infosJoueur = new ListeJoueur(skins, pointsVie, degats, typeattaque, distance, argent);
        } catch(Exception e) {e.printStackTrace();}
    }

    // Charger les informations des mobs
    private void loadMobs() {
        try {
            if(!new File("./Assets/" + cheminressources + "/Mob/").exists()) new File("./Assets/" + cheminressources + "/Mob/").mkdirs();
            File chemin = new File("./Assets/" + cheminressources + "/Mob/");
            File[] dossiers = chemin.listFiles(File::isDirectory);
            for (File dossier : dossiers) {
                BufferedReader br = new BufferedReader(new FileReader(chemin + "/" + dossier.getName() + "/config.txt"));
                int pointsVie = Integer.valueOf(br.readLine().split(" ")[0]);
                int vitesse = Integer.valueOf(br.readLine().split(" ")[0]);
                String drop = br.readLine().split(" ")[0];
                boolean estNocturne = Boolean.parseBoolean(br.readLine().split(" ")[0]);
                boolean estPeureux = Boolean.parseBoolean(br.readLine().split(" ")[0]);
                boolean estHostile = Boolean.parseBoolean(br.readLine().split(" ")[0]);
                int degats = 0, distance = 0;
                String typeattaque = null;
                String ligne;
                if((ligne = br.readLine()) != null) {
                    degats = Integer.valueOf(ligne.split(" ")[0]);
                    distance = Integer.valueOf(br.readLine().split(" ")[0]);
                    typeattaque = br.readLine().split(" ")[0];
                }
                br.close();
                ArrayList<ImageIcon> images = new ArrayList<>();
                File [] fichiers = dossier.listFiles();
                Arrays.sort(fichiers, (f1, f2) -> f1.getName().compareToIgnoreCase(f2.getName()));
                for (File fichier : fichiers) {
                    if(fichier.getName().substring(fichier.getName().lastIndexOf("."), fichier.getName().length()).equals(".png")) {
                        images.add(new ImageIcon(ImageIO.read(fichier)));
                    };
                }
                ListeMob listeMob = new ListeMob(images, pointsVie, vitesse, drop, estNocturne, estPeureux, estHostile, degats, distance, typeattaque);
                infosMobs.put(dossier.getName(), listeMob);
            }
        } catch (Exception e) {e.printStackTrace();}
    }
    
    // Charger les ressources
    public void loadRessources() {
        try {
            for(File file : new File("./Assets/" + cheminressources + "/Ressources").listFiles()) {
                ArrayList<ImageIcon> images = new ArrayList<ImageIcon>();
                if(file.isFile()) {
                    images.add(new ImageIcon(ImageIO.read(file)));
                    infosRessources.put(file.getName().substring(0, file.getName().lastIndexOf(".")), new ListeRessource(images, "Ressource"));
                }
            }
            loadInfosPlantes();
            loadInfosAliments();
            loadInfosMinerais();
            loadOutils();
        } catch (IOException e) {}
   }

    // Charger les informations des plantes
    public void loadInfosPlantes() {
        try {
            File chemin = new File("./Assets/" + cheminressources + "/Ressources/Plantes");
            File[] dossiers = chemin.listFiles(File::isDirectory);
            for (File file : dossiers) {
                BufferedReader br = new BufferedReader(new FileReader(chemin + "/" + file.getName() + "/config.txt"));
                String drop = br.readLine();
                Integer phaseDeCroissanceMax = 2;
                Integer tempsDeCroissance = Integer.valueOf(br.readLine());
                Integer phaseDeCasse = Integer.valueOf(br.readLine());
                String dropCasse = br.readLine();
                br.close();
                ArrayList<ImageIcon> images = new ArrayList<ImageIcon>();
                File[] fichiers = file.listFiles();
                Arrays.sort(fichiers, (f1, f2) -> f1.getName().compareToIgnoreCase(f2.getName()));
                for (File image : fichiers) {
                    if(image.getName().substring(image.getName().lastIndexOf("."), image.getName().length()).equals(".txt")) continue;
                    images.add(new ImageIcon(ImageIO.read(image)));
                }
                ListeRessource ressource = new ListeRessource(images, "Plante", tempsDeCroissance, phaseDeCroissanceMax, drop, phaseDeCasse, dropCasse);
                infosRessources.put(file.getName(), ressource);
            }
        } catch (Exception e) {}
    }

    // Charger les informations des aliments
    public void loadInfosAliments() {
        try {
            for (File dossier : new File("./Assets/" + cheminressources + "/Ressources/Aliments/").listFiles(File::isDirectory)) {
                if(!new File(dossier + "/config.txt").exists()) creerConfigVide(dossier, "0", "0");
                BufferedReader br = new BufferedReader(new FileReader(dossier + "/config.txt"));
                Integer pointsFaim = Integer.valueOf(br.readLine().split(" ")[0]);
                Integer pointsHydratation = Integer.valueOf(br.readLine().split(" ")[0]);
                br.close();
                ArrayList<ImageIcon> images = new ArrayList<ImageIcon>();
                if(new File(dossier.getPath() + "/" + dossier.getName() + ".png").exists()) images.add(new ImageIcon(ImageIO.read(new File(dossier.getPath() + "/" + dossier.getName() + ".png"))));
                else images.add(textureManquante);
                ListeRessource ressource = new ListeRessource(images, "Aliment", pointsFaim, pointsHydratation);
                infosRessources.put(dossier.getName(), ressource);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void loadOutils() {
        try {
            File dossierEpees = new File("./Assets/" + cheminressources + "/Ressources/Outils/Epee");
            File dossierHaches = new File("./Assets/" + cheminressources + "/Ressources/Outils/Hache");
            if(!dossierEpees.exists()) dossierEpees.mkdirs();
            if(!dossierHaches.exists()) dossierHaches.mkdirs();
            for (File dossiersEpeesHaches : new File("./Assets/" + cheminressources + "/Ressources/Outils/").listFiles(File :: isDirectory)) {
                if(!(dossiersEpeesHaches.getName().equals("Epee")) && !(dossiersEpeesHaches.getName().equals("Hache"))) continue;
                for(File dossiers : dossiersEpeesHaches.listFiles(File :: isDirectory)) {
                    int efficacite = 0;
                    int degats = 0;
                    int durabilite = 1;
                    ArrayList<ImageIcon> images = new ArrayList<ImageIcon>();
                    BufferedReader br = new BufferedReader(new FileReader(dossiers + "/config.txt"));
                    efficacite = Integer.valueOf(br.readLine().split(" ")[0]);
                    degats = Integer.valueOf(br.readLine().split(" ")[0]);
                    durabilite = Integer.valueOf(br.readLine().split(" ")[0]);
                    br.close();
                    for(File fichiers : dossiers.listFiles()) {
                        if(fichiers.getName().substring(fichiers.getName().lastIndexOf("."), fichiers.getName().length()).equals(".png")) {
                            ImageIcon image = new ImageIcon(ImageIO.read(fichiers));
                            images.add(image);
                        }
                    }
                    if(images.isEmpty()) images.add(textureManquante);
                    ListeRessource ressource = new ListeRessource(images, "Outil", efficacite, degats, durabilite);
                    infosRessources.put(dossiersEpeesHaches.getName() + " en " + dossiers.getName(), ressource);
                }
            }
        } catch (Exception e) {}
    }

    // Charger les informations des Minerais
    public void loadInfosMinerais() {
        try {
            for (File fichier : new File("./Assets/" + cheminressources + "/Ressources/Minerais/").listFiles()) {
                String rarete = fichier.getName().substring(fichier.getName().indexOf("_") + 1, fichier.getName().indexOf("."));
                ArrayList<ImageIcon> images = new ArrayList<>();
                images.add(new ImageIcon(ImageIO.read(fichier)));
                ListeRessource ressource = new ListeRessource(images, "Minerais", rarete);
                infosRessources.put(fichier.getName().substring(0, fichier.getName().indexOf("_")), ressource);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Charger les recettes
    public void loadRecettes() {
        try {
            File file = new File("./Assets/" + cheminressources + "/Recettes/config.txt");
            BufferedReader br = new BufferedReader(new FileReader(file));
            String ligne;
            while((ligne = br.readLine()) != null) {
                HashMap<String, Integer> ingredients = new HashMap<String, Integer>();
                String[] elements = ligne.split(":");
                String resultat = elements[0];
                Integer temps = Integer.valueOf(elements[1]);
                for(int i = 2; i < elements.length; i++) {
                    String[] ingredient = elements[i].split(",");
                    ingredients.put(ingredient[0], Integer.valueOf(ingredient[1]));
                }
                recettes.put(resultat, new ListeRecettes(ingredients, temps, resultat));
            }
            br.close();
        } catch (Exception e) {}
    }


    public void chargerImagesBoutons() {
        try {
            onIcon = new ImageIcon(ImageIO.read(new File("./Assets/Defaut/BouttonOnOff/On.png")));
            offIcon = new ImageIcon(ImageIO.read(new File("./Assets/Defaut/BouttonOnOff/Off.png")));
            Image coinImage = ImageIO.read(new File("./Assets/Defaut/Icons/Coin.png"));
            Image scaledCoinImage = coinImage.getScaledInstance(20, 20, Image.SCALE_SMOOTH); // Redimensionner l'image de la pièce
            coinIcon = new ImageIcon(scaledCoinImage);
            
            Image CoeurImage = ImageIO.read(new File("./Assets/Defaut/Icons/Coeur.png"));
            Image scaledHeartImage = CoeurImage.getScaledInstance(20, 20, Image.SCALE_SMOOTH);
            CoeurIcon = new ImageIcon(scaledHeartImage);

            Image ViandeImage = ImageIO.read(new File("./Assets/Defaut/Icons/Viande.png"));
            Image scaledMeatImage = ViandeImage.getScaledInstance(20, 20, Image.SCALE_SMOOTH);
            ViandeIcon = new ImageIcon(scaledMeatImage);

            Image EauImage = ImageIO.read(new File("./Assets/Defaut/Icons/Eau.png"));
            Image scaledWaterImage = EauImage.getScaledInstance(20, 20, Image.SCALE_SMOOTH);
            EauIcon = new ImageIcon(scaledWaterImage);
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    

    // GETTERS
    public HashMap<String, ListeTuiles> getInfosTuiles() {return infosTuiles;}
    public HashMap<String, ImageIcon> getImagesMachines() {return imagesMachines ;}
    public HashMap<String, ListeRessource> getInfosRessources() {return infosRessources;}
    public HashMap<String, ListeRecettes> getRecettes() {return recettes;}
    public HashMap<String, ListeMob> getInfosMobs() {return infosMobs;}
    
    public ListeJoueur getInfosJoueur() {return infosJoueur;}
    public static Font getMc() {return mc;}
    public static BufferedImage getBackgroundImage() {return backgroundImage;}
    public static BufferedImage getMenuMondeBackground() {return menuMondeBackground;}
    public static ImageIcon getLogo() {return logo;}
    public HashMap<String, ListeBiome> getBiomes() {return biomes;}
    public static String getCheminMenu() {return cheminMenu;}
    public String getCheminressources() {return cheminressources;}
    public ImageIcon getOnIcon() {return onIcon;}
    public ImageIcon getOffIcon() {return offIcon;}
    public ImageIcon getCoinIcon() { return coinIcon; }
    public ImageIcon getHeartIcon() { return CoeurIcon; }
    public ImageIcon getMeatIcon() { return ViandeIcon; }
    public ImageIcon getWaterIcon() { return EauIcon; }
    

    // SETTERS
    public static void setCheminMenu(String chemin) {cheminMenu = chemin;}
    public static void resetMc() {try {ChargementAssets.mc = Font.createFont(Font.TRUETYPE_FONT, new File("./Assets/Defaut/Fonts/Minecraft.otf")).deriveFont((float)(Fenetre.getLONGUEUR()/54));}catch(IOException | FontFormatException e) {};}
    
}