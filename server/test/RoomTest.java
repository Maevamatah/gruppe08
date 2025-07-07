import Game.Card.Card;
import Game.Players.Bot;
import Game.Room;
import Game.Players.Player;
import Game.Card.Color;
import Game.Card.Value;
import Game.Card.Trick;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoomTest {
    private Room room;
    private Player player1;
    private Player player2;
    private Player player3;
    private Bot bot1;
    private Bot bot2;
    Card[] hand4 = new Card[12];

    @BeforeEach
    public void setUp() {
        room = new Room("TestRoom");
        Card[] hand1 = new Card[12];
        Card[] hand2 = new Card[12];
        Card[] hand3 = new Card[12];

        player1 = new Player(null);
        player1.setHand(hand1);
        player2 = new Player(null);
        player2.setHand(hand2);
        player3 = new Player(null);
        player3.setHand(hand3);
        bot1 = new Bot(room);
        bot2 = new Bot( room);
    }

    @Test
    public void testRoomName() {
        assertEquals("TestRoom", room.getName());

    }

    @Test
    public void testAddPlayerSuccess() {
        assertTrue(room.addPlayer(player1));
        assertTrue(room.addPlayer(player2));
        assertTrue(room.addPlayer(player3));
    }

    @Test
    public void testAddPlayerFailsWhenFull() {
        room.addPlayer(player1);
        room.addPlayer(player2);
        room.addPlayer(player3);
        Player extraPlayer = new Player(null);
        extraPlayer.setHand(hand4);
        assertFalse(room.addPlayer(extraPlayer));
    }
    @Test
    public void testAddSamePlayerTwiceFails() {
        assertTrue(room.addPlayer(player1));
        assertFalse(room.addPlayer(player1), "Le même joueur ne peut pas être ajouté deux fois");
    }


    @Test
    public void testGetPlayerAmount() {
        assertEquals(0, room.getPlayerAmount());
        room.addPlayer(player1);
        assertEquals(1, room.getPlayerAmount());
    }

    @Test
    public void testRemovePlayer() {
        room.addPlayer(player1);
        assertTrue(room.removePlayer(player1));
        assertEquals(0, room.getPlayerAmount());
    }

    @Test
    public void testRemoveNonexistentPlayer() {
        assertFalse(room.removePlayer(player1));
    }

    @Test
    public void testAddBotsSuccess() {
        assertTrue(room.addBot(bot1));
        assertTrue(room.addBot(bot2));
    }

    @Test
    public void testAddBotFailsWhenFull() {
        room.addBot(bot1);
        room.addBot(bot2);
        assertFalse(room.addBot(new Bot(room)));
    }

    @Test
    public void testStartGame() {
        room.addPlayer(player1);
        room.addPlayer(player2);
        room.addPlayer(player3);
        assertTrue(room.startGame());
    }

    @Test
    public void testStartGameFailsIfNotEnoughPlayers() {
        room.addPlayer(player1);
        assertFalse(room.startGame());
    }

    @Test
    public void testTrumpSetterGetter() {
        Card trump = new Card(Value.ASS, Color.ROT);
        room.setTrump(trump);
        assertEquals(trump, room.getTrump());
    }

    @Test
    public void testCurrentTrickSetterGetter() {
        Trick trick = new Trick();
        room.setCurrentTrick(trick);
        assertEquals(trick, room.getCurrentTrick());
    }

    @Test
    public void testGetPlayersIsCopy() {
        room.addPlayer(player1);
        Player[] players = room.getPlayers();
        players[0] = null;
        assertEquals(1, room.getPlayerAmount(), "Modifying the returned array shouldn't affect the internal players");
    }

    /*@Test
    public void testGetBotsIsCopy() {
        room.addBot(bot1);
        Bot[] bots = room.getBots();
        bots[0] = null;
        // ici, tu peux vérifier que l’original est toujours intact si nécessaire
    }*/

    @Test
    public void testAddBotsWithExistingPlayers() {
        room.addPlayer(player1);
        room.addPlayer(player2);

        assertTrue(room.addBot(bot1));
        assertTrue(room.addBot(bot2));
        assertEquals(2, room.getBots().length);
    }

}