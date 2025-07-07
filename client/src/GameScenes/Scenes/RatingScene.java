package GameScenes.Scenes;

import GameScenes.Scene;
/**
 * Scene that displays player scores after a round.
 * Shows trick points and accumulated win points.
 */
public class RatingScene implements Scene {
    private String[] players;
    private int[] points;
    private int[] winpoints;

    /**
     * Initializes arrays to hold up to three players,
     * along with their trick points and win points.
     */
    public RatingScene() {
        players = new String[3];
        points = new int[3];
        winpoints = new int[3];
    }

    /**
     * Called when the user proceeds to the next round.
     */
    public void nextRound() {
    }

    /**
     * Refreshes the scene with up to date player data.
     */
    public void retrieveData() {

    }
}
