import Game.Room;
import Game.Players.Bot;
import Game.Players.Player;
import Administration.User;

public class BotFixTest {
    public static void main(String[] args) {
        System.out.println("Testing Bot Fixes...");
        
        // Test 1: Room with 1 human + 2 bots
        System.out.println("\n=== Test 1: Room with 1 human + 2 bots ===");
        Room room1 = new Room("TestRoom1");
        
        // Add human player
        User user1 = new User("TestUser1", "password");
        Player player1 = new Player(user1);
        room1.addPlayer(player1);
        
        // Add two bots
        room1.addBot(1); // Medium bot
        room1.addBot(2); // Hard bot
        
        System.out.println("Total players: " + room1.getPlayerAmount());
        System.out.println("Human players: " + room1.getHumanPlayerAmount());
        
        String[] names1 = room1.getPlayerNames();
        for (int i = 0; i < names1.length; i++) {
            System.out.println("Player " + i + ": " + names1[i]);
        }
        
        // Test 2: Room with 1 human + 1 bot (should allow second human to join)
        System.out.println("\n=== Test 2: Room with 1 human + 1 bot ===");
        Room room2 = new Room("TestRoom2");
        
        // Add human player
        User user2 = new User("TestUser2", "password");
        Player player2 = new Player(user2);
        room2.addPlayer(player2);
        
        // Add one bot
        room2.addBot(1); // Medium bot
        
        System.out.println("Total players: " + room2.getPlayerAmount());
        System.out.println("Human players: " + room2.getHumanPlayerAmount());
        System.out.println("Can add another human: " + (room2.getPlayerAmount() < 3));
        
        // Test 3: Game start with bots
        System.out.println("\n=== Test 3: Game start with bots ===");
        if (room1.startGame()) {
            System.out.println("Game started successfully");
            System.out.println("Game state: " + room1.getGameState());
            System.out.println("Current player: " + room1.getCurrentPlayerIndex());
            System.out.println("Is current player bot: " + room1.isCurrentPlayerBot());
        } else {
            System.out.println("Failed to start game");
        }
        
        System.out.println("\nBot Fix Test completed!");
    }
} 