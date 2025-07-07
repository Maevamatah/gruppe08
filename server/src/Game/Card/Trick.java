package Game.Card;

public class Trick {
    private Card[] cards;

    public Trick() {
        this.cards = new Card[3];
    }

    public Card[] getCards() {
        return cards;
    }

    public void addCard(Card card) {
        for(int i = 0; i < cards.length; i++) {
            if(cards[i] == null) {
                cards[i] = card;
                break;
            }
        }
    }

    public int getCardsAmount() {
        int amount = 0;
        for (Card card : cards) {
            if (card != null) {
                amount++;
            }
        }
        return amount;
    }
}
