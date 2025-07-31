package Game;

import Administration.User;
import Game.Players.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the game lobby that holds active rooms, chat, and currently online players.
 */
public class Lobby {
    private List<Room> rooms;
    private Chat chat;
    private static final List<Player> players = new ArrayList<>();

    /**
     * Constructs a new Lobby instance with empty rooms and chat.
     */
    public Lobby() {
        this.rooms = new ArrayList<>();
        this.chat = new Chat();
    }

    /**
     * Adds a new room to the lobby.
     *
     * @param room the room to add
     */
    public void createRoom(Room room) {
        rooms.add(room);
    }

    /**
     * Removes a room from the lobby.
     *
     * @param room the room to remove
     * @return true if the room was removed, false if it was not found
     */
    public boolean deleteRoom(Room room) {
        return rooms.remove(room);
    }

    /**
     * Finds the room a specific user is currently in.
     *
     * @param user the user to look up
     * @return the room the user is in, or null if not found
     */
    public Room getRoomOfUser(User user) {
        if (user == null) return null;

        for(Room room : rooms) {
            Player[] players = room.getPlayers();
            for (Player player : players) {
                if (player != null && player.getUser() != null &&
                        player.getUser().getName().equals(user.getName())) {
                    return room;
                }
            }
        }
        return null;
    }

    /**
     * Finds a room by its name.
     *
     * @param name the name of the room
     * @return the room with the given name, or null if not found
     */
    public Room getRoomByName(String name) {
        for (Room room : rooms) {
            if (room.getName().equals(name)) {
                return room;
            }
        }
        return null;
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public void setRooms(List<Room> rooms) {
        this.rooms = rooms;
    }

    public Chat getChat() {
        return chat;
    }

    public void setChat(Chat chat) {
        this.chat = chat;
    }

    public List<Player> getPlayers() {
        return players;

    }

    /**
     * Removes a player from the lobby by their username.
     *
     * @param name the name of the player to remove
     */
    public void removePlayerByName(String name) {
        players.removeIf(p -> p.getUser() != null && p.getUser().getName().equals(name));
    }

    /**
     * Adds a player to the lobbys online player list.
     *
     * @param player the player to add
     */
    public void addPlayer(Player player) {
        players.add(player);
    }
}