import Game.Room;
import Game.Players.Bot;
import Game.Players.Player;
import Administration.User;

public class BotIntegrationTest {
    public static void main(String[] args) {
        System.out.println("Testing Bot Integration...");
        
        // Create a room
        Room room = new Room("TestRoom");
        
        // Add a human player
        User user = new User("TestUser", "password");
        Player player = new Player(user);
        room.addPlayer(player);
        
        // Add two bots with different difficulties
        room.addBot(0); // Easy bot
        room.addBot(2); // Hard bot
        
        System.out.println("Player count: " + room.getPlayerAmount());
        
        // Test player names
        String[] names = room.getPlayerNames();
        for (int i = 0; i < names.length; i++) {
            System.out.println("Player " + i + ": " + names[i]);
        }
        
        // Test game start
        if (room.startGame()) {
            System.out.println("Game started successfully");
            System.out.println("Game state: " + room.getGameState());
            System.out.println("Current player: " + room.getCurrentPlayerIndex());
        } else {
            System.out.println("Failed to start game");
        }
        
        System.out.println("Bot Integration Test completed!");
    }
} 