package Player;

/**
 * Represents a general player in the client side, their name,
 * the number of their tricks, and their win points.
 */

public class Player {
    private String name;
    private int amountTricks;
    private int winPoints;

    /**
     * Constructor
     * @param name player's name (can not be null)
     */
    public Player(String name) {
        this.name = name;
        this.amountTricks = 0;
        this.winPoints = 0;
    }

    public int getTricks() {
        return this.amountTricks;
    }
    /**
     * increments the number of tricks won by player
     */
    public void addTrick() {
        amountTricks++;
    }
    /**
     *resets the trick count to zero
     */
    public void emptyTricks() {
        this.amountTricks = 0;
    }

    public int getWinPoints() {
        return this.winPoints;
    }

    /**
     * adds the given number of points to the player's total win points.
     * @param winPoints points to add
     */
    public void addWinPoints(int winPoints) {
        this.winPoints += winPoints;
    }

    public String getName() {
        return this.name;
    }
}
