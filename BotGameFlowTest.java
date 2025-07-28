import Game.Room;
import Game.Players.Bot;
import Game.Players.Player;
import Administration.User;

public class BotGameFlowTest {
    public static void main(String[] args) {
        System.out.println("=== Testing Bot Game Flow Fix ===");
        
        // Create a room with 1 human + 2 bots
        Room room = new Room("TestRoom");
        
        // Add human player
        User humanUser = new User("testuser", "password");
        Player humanPlayer = new Player(humanUser);
        room.addPlayer(humanPlayer);
        
        // Add 2 bots
        room.addBot(1); // Medium difficulty
        room.addBot(1); // Medium difficulty
        
        System.out.println("Room created with " + room.getPlayerAmount() + " players");
        System.out.println("Human players: " + room.getHumanPlayerAmount());
        
        // Start the game
        boolean gameStarted = room.startGame();
        System.out.println("Game started: " + gameStarted);
        System.out.println("Initial game state: " + room.getGameState());
        System.out.println("Current player: " + room.getCurrentPlayerIndex());
        
        // Simulate a few rounds to test bot chaining
        System.out.println("\n=== Simulating Game Rounds ===");
        
        for (int round = 1; round <= 3; round++) {
            System.out.println("\n--- Round " + round + " ---");
            System.out.println("Current player: " + room.getCurrentPlayerIndex() + 
                             " (is bot: " + room.isCurrentPlayerBot() + ")");
            System.out.println("Game state: " + room.getGameState());
            System.out.println("Tricks played: " + room.getTricksPlayed());
            
            // Simulate bot moves
            if (room.isCurrentPlayerBot()) {
                System.out.println("Processing bot moves...");
                room.handleBotMove();
                
                System.out.println("After bot move:");
                System.out.println("  Current player: " + room.getCurrentPlayerIndex());
                System.out.println("  Game state: " + room.getGameState());
                System.out.println("  Tricks played: " + room.getTricksPlayed());
            }
            
            // Check if game is finished
            if (room.getGameState().equals("finished")) {
                System.out.println("Game finished after " + room.getTricksPlayed() + " tricks!");
                break;
            }
        }
        
        System.out.println("\n=== Test Completed ===");
        System.out.println("Final game state: " + room.getGameState());
        System.out.println("Final tricks played: " + room.getTricksPlayed());
        System.out.println("Final scores: [" + room.getScores()[0] + ", " + room.getScores()[1] + ", " + room.getScores()[2] + "]");
    }
} 