package Game;
import Administration.User;
import Game.Players.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;




import static org.junit.jupiter.api.Assertions.*;

class LobbyTest {
    private Lobby lobby;

    @BeforeEach
    void setUp() {
        lobby = new Lobby();
    }

    @Test
    void testCreateRoom() {
        Room room = new Room("TestRoom");
        lobby.createRoom(room);
        assertTrue(lobby.getRooms().contains(room), "Room should be added to lobby");
    }

    @Test
    void testDeleteRoom() {
        Room room = new Room("RoomToDelete");
        lobby.createRoom(room);
        boolean deleted = lobby.deleteRoom(room);
        assertTrue(deleted, "Room should be deleted");
        assertFalse(lobby.getRooms().contains(room), "Room should not exist in lobby anymore");
    }

    @Test
    void testGetRoomOfUserFound() {
        User user = new User("Alice", "password", 0);
        Player player = new Player(user);
        Room room = new Room("MyRoom");
        room.addPlayer(player);
        lobby.createRoom(room);

        Room result = lobby.getRoomOfUser(user);
        assertEquals(room, result, "Room containing the user should be returned");
    }

    @Test
    void testGetRoomOfUserNotFound() {
        User user = new User("Bob", "password", 0);
        Room result = lobby.getRoomOfUser(user);
        assertNull(result, "Should return null if user is not in any room");
    }

    @Test
    void testSetRooms() {
        Room room1 = new Room("Room1");
        Room room2 = new Room("Room2");
        List<Room> newRooms = new ArrayList<>();
        newRooms.add(room1);
        newRooms.add(room2);

        lobby.setRooms(newRooms);
        assertEquals(2, lobby.getRooms().size(), "Lobby should contain 2 rooms");
        assertTrue(lobby.getRooms().contains(room2), "Room2 should be in lobby");
    }

    @Test
    void testGetAndSetChat() {
        Chat originalChat = lobby.getChat();
        Chat newChat = new Chat();
        newChat.addMessage("System", "Welcome to the game");
        lobby.setChat(newChat);

        assertNotSame(originalChat, lobby.getChat(), "Chat should be replaced");
        assertEquals("[System] Welcome to the game", lobby.getChat().getChatLog().get(0), "Chat log should contain welcome message");
    }



}