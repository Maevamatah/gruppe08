package Game;

import Game.Card.Trick;
import Game.Players.Bot;
import Game.Players.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Room {
    private String name;
    private Player[] players; // This will contain both human players and bots
    private Trick currentTrick;
    private Chat chat;
    private List<String> deck;
    private String trumpSuit;
    private int currentPlayerIndex;
    private int[] scores;
    private String gameState;
    private int tricksPlayed;

    public Room(String name) {
        this.name = name;
        this.players = new Player[3];
        this.currentTrick = new Trick();
        this.chat = new Chat();
        this.deck = new ArrayList<>();
        this.trumpSuit = null;
        this.currentPlayerIndex = 0;
        this.scores = new int[3];
        this.gameState = "waiting";
        this.tricksPlayed = 0;
    }

    public synchronized boolean startGame() {
        if (getPlayerAmount() < 3) return false;

        // Initialize deck
        deck = new ArrayList<>();
        String[] ranks = {"6", "7", "8", "9", "10", "Banner", "Under", "Ober", "König"};
        String[] suits = {"♠", "♥", "♦", "♣"};

        for (String suit : suits) {
            for (String rank : ranks) {
                deck.add(rank + suit);
            }
        }
        Collections.shuffle(deck);

        // Deal cards to all players (including bots)
        int cardsPerPlayer = 9;
        for (int i = 0; i < players.length; i++) {
            if (players[i] != null) {
                players[i].getHand().clear();
                int start = i * cardsPerPlayer;
                int end = start + cardsPerPlayer;
                players[i].getHand().addAll(deck.subList(start, end));
            }
        }

        // Remove dealt cards from deck
        deck.subList(0, players.length * cardsPerPlayer).clear();

        gameState = "waiting_for_trump";
        currentPlayerIndex = 0;
        trumpSuit = null;
        scores = new int[3];
        currentTrick = new Trick();
        tricksPlayed = 0;

        return true;
    }

    public synchronized void playCard(int playerIndex, String card) {
        if (playerIndex < 0 || playerIndex >= players.length ||
                players[playerIndex] == null) return;

        if (!players[playerIndex].getHand().contains(card)) return;

        currentTrick.addCard(playerIndex, card);
        players[playerIndex].getHand().remove(card);

        // Move to next player
        currentPlayerIndex = (currentPlayerIndex + 1) % 3;

        // If trick is complete
        if (currentTrick.getCards().size() == 3) {
            completeTrick();
        }
    }

    // Method to handle bot moves
    public synchronized void handleBotMove() {
        if (currentPlayerIndex < 0 || currentPlayerIndex >= players.length) return;
        
        Player currentPlayer = players[currentPlayerIndex];
        if (currentPlayer instanceof Bot) {
            Bot bot = (Bot) currentPlayer;
            bot.makeMove();
        }
    }

    // Check if current player is a bot
    public synchronized boolean isCurrentPlayerBot() {
        if (currentPlayerIndex < 0 || currentPlayerIndex >= players.length) return false;
        return players[currentPlayerIndex] instanceof Bot;
    }

    private synchronized void completeTrick() {
        int winnerIndex = determineTrickWinner();
        scores[winnerIndex]++;
        currentPlayerIndex = winnerIndex;
        currentTrick = new Trick();
        tricksPlayed++;

        System.out.println("Trick completed. Tricks played: " + tricksPlayed +
                ", Player 0 hand: " + (players[0] != null ? players[0].getHand().size() : 0) +
                ", Bot 1 hand: " + (players[1] != null ? players[1].getHand().size() : 0) +
                ", Bot 2 hand: " + (players[2] != null ? players[2].getHand().size() : 0));

        if (tricksPlayed == 9) {
            gameState = "finished";
            // Game over logic
        }
    }

    public synchronized int determineTrickWinner() {
        List<String> cards = currentTrick.getCards();
        List<Integer> players = currentTrick.getPlayerIndices();
        String ledSuit = cards.get(0).substring(cards.get(0).length() - 1);

        int winner = 0;
        String winningCard = cards.get(0);

        for (int i = 1; i < cards.size(); i++) {
            if (isHigher(cards.get(i), winningCard, ledSuit, trumpSuit)) {
                winningCard = cards.get(i);
                winner = i;
            }
        }

        return players.get(winner);
    }

    private boolean isHigher(String card1, String card2, String ledSuit, String trumpSuit) {
        String suit1 = card1.substring(card1.length() - 1);
        String suit2 = card2.substring(card2.length() - 1);

        boolean isTrump1 = suit1.equals(trumpSuit);
        boolean isTrump2 = suit2.equals(trumpSuit);

        if (isTrump1 && !isTrump2) return true;
        if (!isTrump1 && isTrump2) return false;
        if (isTrump1 && isTrump2) {
            return compareCards(card1, card2) > 0;
        }
        if (suit1.equals(ledSuit) && suit2.equals(ledSuit)) {
            return compareCards(card1, card2) > 0;
        }
        return false;
    }

    private int compareCards(String card1, String card2) {
        String rank1 = card1.substring(0, card1.length() - 1);
        String rank2 = card2.substring(0, card2.length() - 1);

        String[] ranks = {"6", "7", "8", "9", "10", "Banner", "Under", "Ober", "König"};

        int index1 = -1, index2 = -1;
        for (int i = 0; i < ranks.length; i++) {
            if (ranks[i].equals(rank1)) index1 = i;
            if (ranks[i].equals(rank2)) index2 = i;
        }

        return Integer.compare(index1, index2);
    }

    // Getters and setters
    public synchronized int getPlayerAmount() {
        int amount = 0;
        for (Player player : players) {
            if (player != null) amount++;
        }
        return amount;
    }

    // Get count of human players only (excluding bots)
    public synchronized int getHumanPlayerAmount() {
        int amount = 0;
        for (Player player : players) {
            if (player != null && player.getUser() != null) {
                amount++;
            }
        }
        return amount;
    }

    public synchronized boolean removePlayer(Player player) {
        for (int i = 0; i < players.length; i++) {
            if (players[i] != null && players[i].getUser() != null && 
                players[i].getUser().getName().equals(player.getUser().getName())) {
                players[i] = null;
                return true;
            }
        }
        return false;
    }

    public synchronized boolean removePlayerByName(String name) {
        for (int i = 0; i < players.length; i++) {
            Player p = players[i];
            if (p != null) {
                if (p instanceof Bot && name.startsWith("Bot")) {
                    players[i] = null;
                    return true;
                } else if (p.getUser() != null && p.getUser().getName().equals(name)) {
                    players[i] = null;
                    return true;
                }
            }
        }
        return false;
    }

    public synchronized boolean addPlayer(Player player) {
        for (int i = 0; i < players.length; i++) {
            if (players[i] == null) {
                players[i] = player;
                
                // If game is already in progress, deal cards to the new player
                if (gameState.equals("playing") || gameState.equals("waiting_for_trump")) {
                    if (deck.size() >= 9) {
                        // Deal 9 cards to the new player
                        for (int j = 0; j < 9; j++) {
                            if (!deck.isEmpty()) {
                                player.getHand().add(deck.remove(0));
                            }
                        }
                        System.out.println("Dealt " + player.getHand().size() + " cards to new player " + player.getUser().getName());
                    }
                }
                
                return true;
            }
        }
        return false;
    }

    // Method to add bot with difficulty
    public synchronized boolean addBot(int difficulty) {
        for (int i = 0; i < players.length; i++) {
            if (players[i] == null) {
                Bot bot = new Bot(this, difficulty);
                players[i] = bot;
                return true;
            }
        }
        return false;
    }

    // Get player names including bots
    public synchronized String[] getPlayerNames() {
        String[] names = new String[players.length];
        for (int i = 0; i < players.length; i++) {
            if (players[i] == null) {
                names[i] = null;
            } else if (players[i] instanceof Bot) {
                names[i] = "Bot " + (i + 1);
            } else {
                names[i] = players[i].getUser().getName();
            }
        }
        return names;
    }

    // Standard getters and setters for all fields...
    public synchronized String getName() { return name; }
    public synchronized void setName(String name) { this.name = name; }
    public synchronized Player[] getPlayers() { return players; }
    public synchronized void setPlayers(Player[] players) { this.players = players; }
    public synchronized Trick getCurrentTrick() { return currentTrick; }
    public synchronized void setCurrentTrick(Trick currentTrick) { this.currentTrick = currentTrick; }
    public synchronized Chat getChat() { return chat; }
    public synchronized void setChat(Chat chat) { this.chat = chat; }
    public synchronized List<String> getDeck() { return deck; }
    public synchronized void setDeck(List<String> deck) { this.deck = deck; }
    public synchronized String getTrumpSuit() { return trumpSuit; }
    public synchronized void setTrumpSuit(String trumpSuit) { this.trumpSuit = trumpSuit; }
    public synchronized int getCurrentPlayerIndex() { return currentPlayerIndex; }
    public synchronized void setCurrentPlayerIndex(int currentPlayerIndex) { this.currentPlayerIndex = currentPlayerIndex; }
    public synchronized int[] getScores() { return scores; }
    public synchronized void setScores(int[] scores) { this.scores = scores; }
    public synchronized String getGameState() { return gameState; }
    public synchronized void setGameState(String gameState) { this.gameState = gameState; }
    public synchronized int getTricksPlayed() { return tricksPlayed; }
    public synchronized void setTricksPlayed(int tricksPlayed) { this.tricksPlayed = tricksPlayed; }
}