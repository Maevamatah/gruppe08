package GameScenes.Scenes;

import Card.Card;
import GameScenes.Chat;
import GameScenes.Scene;
import Player.Player;

public class RoomScene implements Scene {
    private Player[] players;
    private Card trump;
    private Chat chat;
    private Card[] currentTrick;
    private Player currentPlayer;

    public RoomScene() {
        players = new Player[3];
        trump = null;
        chat = new Chat();
        currentTrick = new Card[3];
        currentPlayer = null;
    }

    public void leave() {

    }

    public void leaderboard() {

    }

    public void retrieveData() {

    }
}
