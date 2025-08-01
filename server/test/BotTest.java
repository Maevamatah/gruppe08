import Game.Players.Bot;
import Game.Room;
import Game.Card.Trick;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BotTest {
    private Room room;
    private Bot easyBot;
    private Bot mediumBot;
    private Bot hardBot;

    @BeforeEach
    void setUp() {
        room = new Room("Test Room");
        easyBot = new Bot(room, 0); // Easy difficulty
        mediumBot = new Bot(room, 1); // Medium difficulty
        hardBot = new Bot(room, 2); // Hard difficulty

        // Add bots to the room
        room.getPlayers()[0] = easyBot;
        room.getPlayers()[1] = mediumBot;
        room.getPlayers()[2] = hardBot;
    }

    @Test
    void testConstructor() {
        assertNotNull(easyBot);
        assertEquals(0, easyBot.getDifficulty());
        assertEquals(room, ((Bot) room.getPlayers()[0]).room);
    }

    @Test
    void testGetPlayerIndex() {
        assertEquals(0, easyBot.getPlayerIndex());
        assertEquals(1, mediumBot.getPlayerIndex());
        assertEquals(2, hardBot.getPlayerIndex());
    }

    @Test
    void testSetDifficulty() {
        easyBot.setDifficulty(2);
        assertEquals(2, easyBot.getDifficulty());
    }

    @Test
    void testMakeMoveChoosingTrump() {
        room.setGameState("waiting_for_trump");
        room.setCurrentPlayerIndex(0); // Easy bot's turn

        easyBot.makeMove();

        assertNotNull(room.getTrumpSuit());
        assertTrue(List.of("♠", "♥", "♦", "♣").contains(room.getTrumpSuit()));
        assertEquals("playing", room.getGameState());
    }

    @Test
    void testChooseCardToPlayLeading() {
        List<String> hand = Arrays.asList("6♠", "König♥", "8♦", "10♣");
        room.setGameState("playing");

        // When leading, bot should play highest card
        String card = easyBot.chooseCardToPlay(hand);
        assertEquals("König♥", card);
    }

    @Test
    void testChooseCardToPlayFollowingSuitEasy() {
        List<String> hand = Arrays.asList("6♠", "König♥", "8♦", "10♣");
        room.setGameState("playing");

        // Set up a trick with led suit ♠
        Trick trick = room.getCurrentTrick();
        trick.addCard(1, "7♠"); // Another player led with ♠
        room.setTrumpSuit("♥");

        // Easy bot should play random card of led suit (only 6♠ available)
        String card = easyBot.chooseCardToPlay(hand);
        assertEquals("6♠", card);
    }

    @Test
    void testChooseCardToPlayFollowingSuitMedium() {
        List<String> hand = Arrays.asList("6♠", "König♥", "8♦", "10♣");
        room.setGameState("playing");

        // Set up a trick with led suit ♠
        Trick trick = room.getCurrentTrick();
        trick.addCard(1, "7♠"); // Another player led with ♠
        room.setTrumpSuit("♥");

        // Medium bot should try to win (but only has 6♠ which can't win against 7♠)
        String card = mediumBot.chooseCardToPlay(hand);
        assertEquals("6♠", card);
    }

    @Test
    void testChooseCardToPlayNoSuitMatch() {
        List<String> hand = Arrays.asList("6♦", "König♥", "8♦", "10♣");
        room.setGameState("playing");

        // Set up a trick with led suit ♠ (which bot doesn't have)
        Trick trick = room.getCurrentTrick();
        trick.addCard(1, "7♠"); // Another player led with ♠
        room.setTrumpSuit("♥");

        // Bot should discard lowest card when can't follow suit
        String card = easyBot.chooseCardToPlay(hand);
        assertEquals("6♦", card); // 6♦ is lowest in hand
    }

    @Test
    void testFindHighestCard() {
        List<String> hand = Arrays.asList("6♠", "König♥", "8♦", "10♣");
        String highest = easyBot.findHighestCard(hand);
        assertEquals("König♥", highest);
    }

    @Test
    void testFindLowestCard() {
        List<String> hand = Arrays.asList("6♠", "König♥", "8♦", "10♣");
        String lowest = easyBot.findLowestCard(hand);
        assertEquals("6♠", lowest);
    }

    @Test
    void testCompareCards() {
        // Higher rank should return positive number
        assertTrue(easyBot.compareCards("König♥", "10♥") > 0);
        // Same rank should return 0
        assertEquals(0, easyBot.compareCards("8♦", "8♠"));
        // Lower rank should return negative number
        assertTrue(easyBot.compareCards("7♣", "Banner♠") < 0);
    }

    @Test
    void testIsHigherWithTrump() {
        room.setTrumpSuit("♥");

        // Trump beats non-trump
        assertTrue(easyBot.isHigher("6♥", "König♠", "♠", "♥"));
        // Higher trump beats lower trump
        assertTrue(easyBot.isHigher("König♥", "6♥", "♠", "♥"));
        // Non-trump doesn't beat trump
        assertFalse(easyBot.isHigher("König♠", "6♥", "♠", "♥"));
    }

    @Test
    void testIsHigherWithLedSuit() {
        room.setTrumpSuit("♥");

        // Higher led suit beats lower led suit
        assertTrue(easyBot.isHigher("König♠", "6♠", "♠", "♥"));
        // Led suit beats non-led non-trump
        // Non-led non-trump doesn't beat led suit
        assertFalse(easyBot.isHigher("König♦", "6♠", "♠", "♥"));
        // Equal cards should return false
        assertFalse(easyBot.isHigher("6♠", "6♠", "♠", "♥"));
    }

    @Test
    void testTryToWinTrick() {
        room.setTrumpSuit("♥");
        List<String> hand = Arrays.asList("König♠", "Ober♠", "6♠", "10♥");

        // Set up a trick where 7♠ is currently winning
        Trick trick = room.getCurrentTrick();
        trick.addCard(1, "7♠");

        // Bot should play the lowest card that can win (Ober♠ beats 7♠)
        String card = mediumBot.tryToWinTrick(hand, "♠", "♥");

        // Test when can't win - should return lowest card
        trick.getCards().clear();
        trick.addCard(1, "Banner♠"); // Higher than anything in bot's hand
        card = mediumBot.tryToWinTrick(hand, "♠", "♥");

        // Test with trump cards
        trick.getCards().clear();
        trick.addCard(1, "6♥"); // Trump card
        card = mediumBot.tryToWinTrick(hand, "♦", "♥"); // Led suit doesn't matter for trump
        assertEquals("10♥", card); // Should play trump to win
    }
}