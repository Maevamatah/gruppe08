package GameScenes.Scenes;

import GameScenes.Scene;

/**
 * Scene shown at the end of the game to display the final results.
 * It lists each player's total win points.
 */
public class ResultScene implements Scene {
    private String[] players;
    private int[] winpoints;


    /**
     * Initializes the result screen with space for up to three players and their win points.
     */
    public ResultScene() {
        this.players = new String[3];
        this.winpoints = new int[3];
    }


    /**
     * Called when the user decides to leave the results and return to the lobby.
     */
    public void returnToLobby() {

    }
    /**
     * Loads or refreshes the result data from the server or game state.
     */
    public void retrieveData() {

    }
}
