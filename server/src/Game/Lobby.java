package Game;

import Administration.User;
import Game.Players.Player;

import java.util.ArrayList;
import java.util.List;

public class Lobby {
    private List<Room> rooms;
    private Chat chat;
    private static final List<Player> players = new ArrayList<>();

    public Lobby() {
        this.rooms = new ArrayList<>();
        this.chat = new Chat();
    }

    public void createRoom(Room room) {
        rooms.add(room);
    }

    public boolean deleteRoom(Room room) {
        return rooms.remove(room);
    }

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

    public void removePlayerByName(String name) {
        players.removeIf(p -> p.getUser() != null && p.getUser().getName().equals(name));
    }

    public void addPlayer(Player player) {
        players.add(player);
    }
}