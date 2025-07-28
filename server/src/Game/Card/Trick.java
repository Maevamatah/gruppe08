package Game.Card;

import java.util.ArrayList;
import java.util.List;

public class Trick {
    private List<Integer> playerIndices;
    private List<String> cards;

    public Trick() {
        this.playerIndices = new ArrayList<>();
        this.cards = new ArrayList<>();
    }

    public void addCard(int playerIndex, String card) {
        playerIndices.add(playerIndex);
        cards.add(card);
    }

    public List<String> getCards() {
        return cards;
    }

    public List<Integer> getPlayerIndices() {
        return playerIndices;
    }
}