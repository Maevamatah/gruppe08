import Administration.User;
import Game.Card.Trick;
import Game.Players.Player;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {
    @Test
    public void testConstructorAndGetUser() {
        User user = new User("playertest","pwtest",0); // Suppose que tu as un constructeur dans User
        Player player = new Player(user);

        assertEquals(user, player.getUser());
    }

    @Test
    public void testGetHandInitiallyEmpty() {
        Player player = new Player(null);

        List<String> hand = player.getHand();
        assertNotNull(hand);
        assertTrue(hand.isEmpty());
    }

    @Test
    public void testSetAndGetHand() {
        Player player = new Player(null);
        List<String> cards = Arrays.asList("10♠", "König♦", "Under♣");

        player.setHand(cards);

        List<String> resultHand = player.getHand();
        assertEquals(3, resultHand.size());
        assertEquals("10♠", resultHand.get(0));
        assertEquals("König♦", resultHand.get(1));
        assertEquals("Under♣", resultHand.get(2));
    }
}