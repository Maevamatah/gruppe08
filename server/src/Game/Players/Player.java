package Game.Players;

import Administration.User;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents an active player in the game.
 */
public class Player {
    private User user;
    private List<String> hand;

    /**
     * Constructs a new Player for the given user.
     * Initializes an empty hand.
     *
     * @param user the user who is playing
     */
    public Player(User user) {
        this.user = user;
        this.hand = new ArrayList<>();
    }

    /**
     * Gets the user associated with this player.
     *
     * @return the user object
     */
    public User getUser() {
        return user;
    }

    /**
     * Gets the current contents of the player's hand.
     *
     * @return list of hand items.
     */
    public List<String> getHand() {
        return hand;
    }
}