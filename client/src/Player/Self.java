package Player;

import Card.Card;
/**
 * Represents the local player (self), their hand and played card.
 */
public class Self extends Player {
    private Card[] hand;
    private Card pushedCard;
    /**
     * Constructor of Self player
     * @param name name of the player(not null)
     */
    public Self(String name) {
        super(name);
        this.hand = new Card[12];
        this.pushedCard = null;
    }
    /**
     * return the player's array hand of cards.
     * @return the array of hand
     */
    public Card[] getHand() {
        return hand;
    }
    /**
     * sets the player's hand.
     * @param hand array of 12 cards
     */
    public void setHand(Card[] hand) {
        this.hand = hand;
    }

    public Card getPushedCard() {
        return pushedCard;
    }

    public void setPushedCard(Card pushedCard) {
        this.pushedCard = pushedCard;
    }
}
