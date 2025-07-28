package GameScenes.Scenes;

import Card.Card;
import GameScenes.Chat;
import GameScenes.Scene;
import Player.Player;
/**
 * Represents the main game room scene.
 * This class holds game state information like players, trump card, chat, and the current trick.
 */
public class RoomScene implements Scene {
    private Player[] players;
    private Card trump;
    private Chat chat;
    private Card[] currentTrick;
    private Player currentPlayer;
    /**
     * Sets up the room with empty player slots and default state.
     * The chat log is initialized, and there’s no trump card or current player yet.
     */
    public RoomScene() {
        players = new Player[3];
        trump = null;
        chat = new Chat();
        currentTrick = new Card[3];
        currentPlayer = null;
    }
    /**
     * Triggered when a player decides to leave the game room.
     * (This method isn't implemented yet.)
     */
    public void leave() {

    }
    /**
     * Switches the view to the leaderboard or ranking display.
     * (This method isn't implemented yet.)
     */
    public void leaderboard() {

    }
    /**
     * Refreshes this scene with updated information from the server.
     */
    public void retrieveData() {

    }

    public javafx.scene.Scene getFxScene() {
        return null;
    }
}
