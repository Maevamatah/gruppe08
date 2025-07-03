package Game.Players;

import Administration.User;
import Game.Card.Card;
import Game.Card.Trick;

public class Player {
    private Trick[] tricks;
    private Card[] hand;
    private Card pushedCard;
    private int winPoints;
    private final User user;

    public Player(User user) {
        this.tricks = new Trick[11];
        this.hand = new Card[12];
        this.pushedCard = null;
        this.winPoints = 0;
        this.user = user;
    }

    public Trick[] getTricks() {
        return tricks;
    }

    public int getTricksAmount() {
        int amount = 0;
        for(Trick trick : tricks) {
            if(trick != null) {
                amount++;
            }
        }
        return amount;
    }

    public void setTricks(Trick[] tricks) {
        this.tricks = tricks;
    }

    public void addTrick(Trick trick) {
        for(int i = 0; i < tricks.length; i++) {
            if(tricks[i] == null) {
                tricks[i] = trick;
            }
        }
    }

    public void emptyTricks() {
        this.tricks = new Trick[11];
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

    public int getWinPoints() {
        return winPoints;
    }

    public void setWinPoints(int winPoints) {
        this.winPoints = winPoints;
    }

    public void addWinPoints(int winPoints) {
        this.winPoints += winPoints;
    }

    public User getUser() {
        return user;
    }
}
