package Player;
/**
 * Represents other players in the game from the player's perspective
 * This class shows their hand size and also when they have played a card
 */
public class Opponent extends Player {
    private int amountHand;
    private boolean pushedCard;
    /**
     * Constructor of opponent player with their name
     * @param name name of the player(not null)
     */
    public Opponent(String name) {
        super(name);
        this.amountHand = 0;
        this.pushedCard = false;
    }
    /**
     * return the amount of opponents' cards. in contrast to self where you could see the array of cards.
     * @return the number of apponent card
     */
    public int getAmountHand() {
        return amountHand;
    }
    /**
     * sets the amount of apponent's hand.
     * @param amountHand
     */
    public void setAmountHand(int amountHand) {
        this.amountHand = amountHand;
    }
    /**
     * Indicate if opponent has played any card.
     * @return true if opponent pushed a card, false otherwise
     */
    public boolean hasPushedCard() {
        return pushedCard;
    }
    /**
     * Sets whether the opponent has played a card or not with true or false accordingly
     * @param pushedCard
     */
    public void setPushedCard(boolean pushedCard) {
        this.pushedCard = pushedCard;
    }
}
