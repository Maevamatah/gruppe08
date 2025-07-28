package Game.Players;

import Game.Room;
import Game.Card.Trick;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Bot extends Player {
    private Room room;
    private int difficulty; // 0 = easy, 1 = medium, 2 = hard
    private Random random;

    public Bot(Room room, int difficulty) {
        super(null);
        this.room = room;
        this.difficulty = difficulty;
        this.random = new Random();
    }

    public void makeMove() {
        System.out.println("Bot " + getPlayerIndex() + " making move. Game state: " + room.getGameState() + ", Current player: " + room.getCurrentPlayerIndex());
        
        if (room.getGameState().equals("waiting_for_trump") &&
                room.getCurrentPlayerIndex() == getPlayerIndex()) {
            // Bot needs to choose trump
            String[] suits = {"♠", "♥", "♦", "♣"};
            String chosenSuit = suits[random.nextInt(suits.length)];
            room.setTrumpSuit(chosenSuit);
            room.setGameState("playing");
            System.out.println("Bot " + getPlayerIndex() + " chose trump: " + chosenSuit);
        }
        else if (room.getGameState().equals("playing")) {
            // Bot needs to play a card
            List<String> hand = getHand();
            if (hand.isEmpty()) {
                System.out.println("Bot " + getPlayerIndex() + " has empty hand, skipping turn");
                return;
            }

            String cardToPlay;
            if (difficulty == 0) {
                // Easy - random card
                cardToPlay = hand.get(random.nextInt(hand.size()));
            } else {
                // Medium/Hard - some strategy
                Trick currentTrick = room.getCurrentTrick();
                if (currentTrick.getCards().isEmpty()) {
                    // Lead with highest card
                    cardToPlay = findHighestCard(hand);
                } else {
                    // Follow suit or play lowest card
                    String ledSuit = currentTrick.getCards().get(0).substring(
                            currentTrick.getCards().get(0).length() - 1);
                    boolean hasLedSuit = hand.stream().anyMatch(
                            c -> c.endsWith(ledSuit));

                    if (hasLedSuit) {
                        // Follow suit
                        if (difficulty == 1) {
                            // Medium - random card of suit
                            List<String> suitedCards = hand.stream()
                                    .filter(c -> c.endsWith(ledSuit))
                                    .toList();
                            cardToPlay = suitedCards.get(
                                    random.nextInt(suitedCards.size()));
                        } else {
                            // Hard - try to win trick
                            cardToPlay = tryToWinTrick(hand, ledSuit,
                                    room.getTrumpSuit());
                        }
                    } else {
                        // No suit - discard lowest card
                        cardToPlay = findLowestCard(hand);
                    }
                }
            }

            // Play the selected card directly
            System.out.println("Bot " + getPlayerIndex() + " playing card: " + cardToPlay);
            room.getCurrentTrick().addCard(getPlayerIndex(), cardToPlay);
            hand.remove(cardToPlay);
            
            // Move to next player
            room.setCurrentPlayerIndex((room.getCurrentPlayerIndex() + 1) % 3);
            
            // Check if trick is complete
            if (room.getCurrentTrick().getCards().size() == 3) {
                // Complete the trick
                int winnerIndex = room.determineTrickWinner();
                room.getScores()[winnerIndex]++;
                room.setCurrentPlayerIndex(winnerIndex);
                room.setCurrentTrick(new Trick());
                room.setTricksPlayed(room.getTricksPlayed() + 1);
                
                System.out.println("Trick completed. Winner: " + winnerIndex + ", Tricks played: " + room.getTricksPlayed());
                System.out.println("Next player will be: " + room.getCurrentPlayerIndex() + " (is bot: " + (room.getPlayers()[room.getCurrentPlayerIndex()] instanceof Bot) + ")");
                
                if (room.getTricksPlayed() == 9) {
                    room.setGameState("finished");
                    System.out.println("Game finished!");
                }
            }
        } else {
            System.out.println("Bot " + getPlayerIndex() + " cannot make move. Game state: " + room.getGameState());
        }
    }

    // Get the bot's player index in the room
    private int getPlayerIndex() {
        Player[] players = room.getPlayers();
        for (int i = 0; i < players.length; i++) {
            if (players[i] == this) {
                return i;
            }
        }
        return -1;
    }

    private String findHighestCard(List<String> hand) {
        return hand.stream()
                .max(this::compareCards)
                .orElse(hand.get(0));
    }

    private String findLowestCard(List<String> hand) {
        return hand.stream()
                .min(this::compareCards)
                .orElse(hand.get(0));
    }

    private String tryToWinTrick(List<String> hand, String ledSuit, String trumpSuit) {
        Trick trick = room.getCurrentTrick();
        String currentWinningCard = trick.getCards().get(0);
        int currentWinner = 0;

        for (int i = 1; i < trick.getCards().size(); i++) {
            if (isHigher(trick.getCards().get(i), currentWinningCard, ledSuit, trumpSuit)) {
                currentWinningCard = trick.getCards().get(i);
                currentWinner = i;
            }
        }

        // Try to beat the current winning card
        String finalCurrentWinningCard = currentWinningCard;
        return hand.stream()
                .filter(c -> isHigher(c, finalCurrentWinningCard, ledSuit, trumpSuit))
                .findFirst()
                .orElse(findLowestCard(hand));
    }

    private boolean isHigher(String card1, String card2, String ledSuit, String trumpSuit) {
        // Similar logic as in Server.java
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

    public int getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(int difficulty) {
        this.difficulty = difficulty;
    }
}