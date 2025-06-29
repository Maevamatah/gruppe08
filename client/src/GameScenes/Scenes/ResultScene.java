package GameScenes.Scenes;

import GameScenes.Scene;

public class ResultScene implements Scene {
    private String[] players;
    private int[] winpoints;

    public ResultScene() {
        this.players = new String[3];
        this.winpoints = new int[3];
    }

    public void returnToLobby() {

    }

    public void retrieveData() {

    }
}
