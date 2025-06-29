package GameScenes.Scenes;

import GameScenes.Scene;

public class RatingScene implements Scene {
    private String[] players;
    private int[] points;
    private int[] winpoints;

    public void RatingScene() {
        players = new String[3];
        points = new int[3];
        winpoints = new int[3];
    }

    public void nextRound() {

    }

    public void retrieveData() {

    }
}
