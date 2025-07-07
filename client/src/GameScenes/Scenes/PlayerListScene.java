package GameScenes.Scenes;

import GameScenes.Scene;

import java.util.ArrayList;
import java.util.List;

/**
 * Shows a list of players currently online or available.
 */
public class PlayerListScene implements Scene {
    private List<String> players;

    /**
     * Initializes the scene with an empty list of players.
     */
    public void PlayerListScene(){
        this.players = new ArrayList<>();
    }

    /**
     * Closes the player list view
     */
    public void close(){

    }
    /**
     * Loads or updates the list of players from the server.
     */
    public void retrieveData() {

    }
}
