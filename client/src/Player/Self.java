package Player;

import Card.Card;

public class Self extends Player {
    private Card[] hand;
    private Card pushedCard;

    public Self(String name) {
        super(name);
        this.hand = new Card[12];
        this.pushedCard = null;
    }

    public Card[] getHand() {
        return hand;
    }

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
