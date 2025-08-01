
import Game.Players.Player;
import Game.Players.Bot;
import Administration.User;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;import Game.Card.Card;
import Game.Chat;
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
    @Test
    public void testAddPlayer() {
        Room room = new Room("test");
        Player player = new Player(new User("player1","pw1",0));
        assertTrue(room.addPlayer(player));
    }

    @Test
    public void testRemovePlayer() {
        Room room = new Room("test");
        Player player = new Player(new User("player1","pw1",0));
        room.addPlayer(player);
        assertTrue(room.removePlayer(player));
    }

    @Test
    public void testRemovePlayerByName() {
        Room room = new Room("test");
        Player player = new Player(new User("player1","pw1",0));
        room.addPlayer(player);
        assertTrue(room.removePlayerByName("Bob"));
    }

    @Test
    public void testAddBot() {
        Room room = new Room("test");
        assertTrue(room.addBot(0));
    }

    @Test
    public void testStartGame() {
        Room room = new Room("test");
        room.addPlayer(new Player(new User("player1","pw1",0)));
        room.addPlayer(new Player(new User("player2","pw2",0)));
        room.addBot(1);
        assertTrue(room.startGame());
    }

    @Test
    public void testGetPlayerAmount() {
        Room room = new Room("test");
        room.addPlayer(new Player(new User("player1","pw1",0)));
        assertEquals(1, room.getPlayerAmount());
    }

    @Test
    public void testGetHumanPlayerAmount() {
        Room room = new Room("test");
        room.addPlayer(new Player(new User("player1","pw1",0)));
        room.addBot(0);
        assertEquals(1, room.getHumanPlayerAmount());
    }

    @Test
    public void testGetPlayerNames() {
        Room room = new Room("test");
        room.addPlayer(new Player(new User("player1","pw1",0)));
        room.addBot(1);
        String[] names = room.getPlayerNames();
        assertEquals("A", names[0]);
        assertTrue(names[1].startsWith("Bot"));
    }

    @Test
    public void testIsCurrentPlayerBot() {
        Room room = new Room("test");
        room.addPlayer(new Player(new User("player1","pw1",0)));
        room.addPlayer(new Player(new User("player2","pw2",0)));
        room.addBot(1);
        room.setCurrentPlayerIndex(2);
        assertTrue(room.isCurrentPlayerBot());
    }

    @Test
    public void testSetAndGetTrumpSuit() {
        Room room = new Room("test");
        room.setTrumpSuit("♠");
        assertEquals("♠", room.getTrumpSuit());
    }

    @Test
    public void testSetAndGetGameState() {
        Room room = new Room("test");
        room.setGameState("playing");
        assertEquals("playing", room.getGameState());
    }

    @Test
    public void testSetAndGetCurrentPlayerIndex() {
        Room room = new Room("test");
        room.setCurrentPlayerIndex(2);
        assertEquals(2, room.getCurrentPlayerIndex());
    }

    @Test
    public void testSetAndGetTricksPlayed() {
        Room room = new Room("test");
        room.setTricksPlayed(5);
        assertEquals(5, room.getTricksPlayed());
    }

    @Test
    public void testSetAndGetDeck() {
        Room room = new Room("test");
        room.setDeck(List.of("10♠", "9♣"));
        assertEquals(2, room.getDeck().size());
    }

    @Test
    public void testSetAndGetScores() {
        Room room = new Room("test");
        room.setScores(new int[]{1, 2, 3});
        assertArrayEquals(new int[]{1, 2, 3}, room.getScores());
    }

    @Test
    public void testSetAndGetPlayers() {
        Room room = new Room("test");
        Player[] players = new Player[3];
        room.setPlayers(players);
        assertEquals(3, room.getPlayers().length);
    }

    @Test
    public void testSetAndGetCurrentTrick() {
        Room room = new Room("test");
        Trick trick = new Trick();
        room.setCurrentTrick(trick);
        assertEquals(trick, room.getCurrentTrick());
    }

    @Test
    public void testSetAndGetName() {
        Room room = new Room("test");
        room.setName("newName");
        assertEquals("newName", room.getName());
    }

    @Test
    public void testSetAndGetChat() {
        Room room = new Room("test");
        Chat chat = new Chat();
        room.setChat(chat);
        assertEquals(chat, room.getChat());
    }

}