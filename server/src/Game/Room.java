package Game;

import Game.Card.Card;
import Game.Card.Trick;
import Game.Players.Bot;
import Game.Players.Player;

public class Room {
    private String name;
    private Player[] players;
    private Trick currentTrick;
    private Bot[] bots;
    private Chat chat;
    private Card trump;

    public Room(String name) {
        this.name = name;
        this.players = new Player[3];
        this.currentTrick = new Trick();
        this.bots = new Bot[2];
        this.chat = new Chat();
        this.trump = null;
    }

    public int getPlayerAmount() {
        int amount = 0;
        for (Player player : players) {
            if (player != null) {
                amount++;
            }
        }
        return amount;
    }

    public boolean removePlayer(Player player) {
        for(int i = 0; i < players.length; i++) {
            if(players[i].getUser().getName().equals(player.getUser().getName())) {
                players[i] = null;
                return true;
            }
        }
        return false;
    }

    public boolean addPlayer(Player player) {
        for(int i = 0; i < players.length; i++) {
            if(players[i] == null) {
                players[i] = player;
                return true;
            }
        }
        return false;
    }

    public boolean addBot(Bot bot) {
        for(int i = 0; i < bots.length; i++) {
            if(bots[i] == null) {
                bots[i] = bot;
                return true;
            }
        }
        return false;
    }

    public boolean startGame() {
        //TODO implement game
        return false;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Player[] getPlayers() {
        return players;
    }

    public void setPlayers(Player[] players) {
        this.players = players;
    }

    public Trick getCurrentTrick() {
        return currentTrick;
    }

    public void setCurrentTrick(Trick currentTrick) {
        this.currentTrick = currentTrick;
    }

    public Bot[] getBots() {
        return bots;
    }

    public void setBots(Bot[] bots) {
        this.bots = bots;
    }

    public Chat getChat() {
        return chat;
    }

    public void setChat(Chat chat) {
        this.chat = chat;
    }

    public Card getTrump() {
        return trump;
    }

    public void setTrump(Card trump) {
        this.trump = trump;
    }
}
