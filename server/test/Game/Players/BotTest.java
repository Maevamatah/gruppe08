package Game.Players;
import Administration.User;
import Game.Room;
import Game.Card.Trick;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


import static org.junit.jupiter.api.Assertions.*;

class BotTest {
    private Room room;
    private Bot bot;

    @BeforeEach
    public void setup() {
        room = new Room("roomtest");
        room.setGameState("waiting_for_trump");
        room.setCurrentPlayerIndex(0);
        room.setCurrentTrick(new Trick());
        room.setTricksPlayed(0);
        room.setTrumpSuit(null);
        room.setScores(new int[]{0, 0, 0});

        // Players: Bot + 2 humains
        bot = new Bot(room, 0);
        Player p1 = new Player(new User("player1","pw1",0));
        Player p2 = new Player(new User("player2","pw1",0));

        Player[] players = new Player[]{bot, p1, p2};
        room.setPlayers(players);
    }

    @Test
    public void testBotChoosesTrump() {
        bot.makeMove();

        assertNotNull(room.getTrumpSuit());
        assertEquals("playing", room.getGameState());
    }

    @Test
    public void testBotPlaysRandomCardEasyMode() {
        room.setGameState("playing");
        room.setTrumpSuit("♣");
        bot.setHand(new ArrayList<>(List.of("10♠", "6♦", "Ober♣")));
        room.setCurrentPlayerIndex(0);
        room.setCurrentTrick(new Trick());

        bot.makeMove();

        assertEquals(2, bot.getHand().size());
        assertEquals(1, room.getCurrentTrick().getCards().size());
    }

    @Test
    public void testBotPlaysMediumModeAndFollowsSuit() {
        bot.setDifficulty(1);
        room.setGameState("playing");
        room.setTrumpSuit("♥");

        bot.setHand(new ArrayList<>(List.of("9♠", "10♠", "Under♦")));
        room.setCurrentPlayerIndex(0);

        Trick trick = new Trick();
        trick.addCard(1, "6♠"); // Led suit: ♠
        room.setCurrentTrick(trick);

        bot.makeMove();

        String playedCard = room.getCurrentTrick().getCards().get(1); // Bot is at index 0, plays second
        assertTrue(playedCard.endsWith("♠"));
    }

    @Test
    public void testBotHardModeTriesToWin() {
        bot.setDifficulty(2);
        room.setGameState("playing");
        room.setTrumpSuit("♠");

        bot.setHand(new ArrayList<>(List.of("Ober♠", "7♠", "9♦")));
        room.setCurrentPlayerIndex(0);

        Trick trick = new Trick();
        trick.addCard(1, "10♠"); // led suit and trump
        room.setCurrentTrick(trick);

        bot.makeMove();

        String playedCard = room.getCurrentTrick().getCards().get(1);
        assertEquals("Ober♠", playedCard); // Highest trump to beat 10♠
    }

    @Test
    public void testBotCompletesTrickAndUpdatesGameState() {
        room.setGameState("playing");
        room.setTrumpSuit("♠");
        room.setTricksPlayed(8); // final trick

        bot.setHand(new ArrayList<>(List.of("Under♠")));
        room.setCurrentPlayerIndex(0);

        Trick trick = new Trick();
        trick.addCard(1, "10♠");
        trick.addCard(2, "6♠");
        room.setCurrentTrick(trick);

        bot.makeMove();

        assertEquals(0, room.getCurrentTrick().getCards().size()); // new Trick reset
        assertEquals(9, room.getTricksPlayed());
        assertEquals("finished", room.getGameState());
    }

    @Test
    public void testBotSkipsWithEmptyHand() {
        room.setGameState("playing");
        room.setTrumpSuit("♦");
        bot.setHand(List.of()); // empty hand
        room.setCurrentPlayerIndex(0);

        bot.makeMove();

        assertEquals(0, room.getCurrentTrick().getCards().size()); // No play
    }

    @Test
    public void testGetAndSetDifficulty() {
        assertEquals(0, bot.getDifficulty());
        bot.setDifficulty(2);
        assertEquals(2, bot.getDifficulty());
    }
    

}