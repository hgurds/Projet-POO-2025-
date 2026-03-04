package Modele;

import java.util.ArrayList;

public class Marchand extends Entitee {

    private String chatId;
    private String message;
    private ArrayList<String> listemessages = new ArrayList<>();
    private ArrayList<Entitee> listeEnvoyeur = new ArrayList<>();

    public Marchand(int x, int y, Map map) {
        super(x, y, "Marchand", map);
    }

    // GETTERS
    public String getChatId() {return chatId;}
    public String getMessage() {return message;}
    public ArrayList<String> getListeMessages() {return this.listemessages;}
    public ArrayList<Entitee> getListeEnvoyeur() {return this.listeEnvoyeur;}

    // SETTERS
    public void setChatId(String chatId) {this.chatId = chatId;}
    public void setMessage(String message) {this.message = message;}

}
