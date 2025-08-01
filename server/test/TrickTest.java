
import Game.Card.Trick;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


class TrickTest {


    @Test
    public void testAddCard() {
        Trick trick = new Trick();
        trick.addCard(0, "10♠");

        assertEquals(1, trick.getCards().size());
        assertEquals(1, trick.getPlayerIndices().size());
        assertEquals("10♠", trick.getCards().get(0));
        assertEquals(0, trick.getPlayerIndices().get(0));
    }

    @Test
    public void testGetCards() {
        Trick trick = new Trick();
        trick.addCard(1, "9♦");

        List<String> cards = trick.getCards();
        assertEquals(1, cards.size());
        assertEquals("9♦", cards.get(0));
    }

    @Test
    public void testGetPlayerIndices() {
        Trick trick = new Trick();
        trick.addCard(2, "Ober♥");

        List<Integer> indices = trick.getPlayerIndices();
        assertEquals(1, indices.size());
        assertEquals(2, indices.get(0));
    }
}