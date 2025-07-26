package GameScenes.Scenes;

import GameScenes.Scene;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.*;

/**
 * Full 3-player Cosmic Eidex game scene with improved table layout and images.
 */
public class CosmicEidexGameScene implements Scene {
    private final javafx.scene.Scene fxScene;
    private Label statusLabel;
    private Label deckLabel;
    private HBox handBox;
    private HBox handButtonBox;
    private VBox leftPlayerBox;  // Now represents third player
    private VBox rightPlayerBox; // Now represents second player
    private VBox centerBox;
    private HBox playedCardsBox;
    private List<String> hand;
    private List<String> playedCards;
    private List<String> playerNames;
    private Button leaveGameButton;
    private int deckSize;
    private int currentPlayerIdx;
    private int trickCount;
    private int[] playerScores;
    private String trumpSuit;
    private boolean trumpChosen;
    private Button chooseTrumpButton;
    private List<String> deck;
    private int cardsPerPlayer = 12;
    private final String[] SUITS = {"♠", "♥", "♦", "♣"};
    private final String[] RANKS = {"6", "7", "8", "9", "Banner", "Under", "Ober", "König", "10", "Ass"};

    // Image Resources
    private static final String CARD_BACK_IMAGE_PATH = "/resources/card.png";
    private Image cardBackImage;
    // Flipped cards list and UI
    private List<String> flippedCards = new ArrayList<>();
    private HBox flippedCardsBox;

    public CosmicEidexGameScene() {
        // Load card back image
        try {
            cardBackImage = new Image(getClass().getResourceAsStream(CARD_BACK_IMAGE_PATH));
            if (cardBackImage.isError()) {
                System.err.println("Warning: Could not load card back image");
                cardBackImage = null;
            }
        } catch (Exception e) {
            System.err.println("Error loading card back image: " + e.getMessage());
            cardBackImage = null;
        }

        // Game Setup
        playerNames = Arrays.asList("You", "Ben", "Clara"); // You (center), Ben (right), Clara (left)
        playerScores = new int[3];
        deck = createDeck();
        Collections.shuffle(deck);
        hand = new ArrayList<>(deck.subList(0, 9));
        List<String> hand2 = new ArrayList<>(deck.subList(9, 18));
        List<String> hand3 = new ArrayList<>(deck.subList(18, 27));
        deckSize = deck.size() - 27;
        deck = new ArrayList<>(deck.subList(27, deck.size()));
        playedCards = Arrays.asList("", "", "");
        currentPlayerIdx = 0; // You start
        trickCount = 0;
        trumpSuit = null;
        trumpChosen = false;
        List<String> flippedCards = new ArrayList<>();

        // UI Setup
        BorderPane rootPane = new BorderPane();
        rootPane.setPadding(new Insets(20));
        rootPane.setStyle("-fx-background-color: #2E8B57;");

        // Top: VBox for score table, deck info, flipped cards
        VBox topBox = new VBox(10);
        // Score Table
        HBox scoreTable = new HBox(30);
        for (int i = 0; i < playerNames.size(); i++) {
            VBox playerScoreBox = new VBox(2);
            Label nameLabel = new Label(playerNames.get(i));
            nameLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: white;");
            Label scoreLabel = new Label("Score: " + playerScores[i]);
            scoreLabel.setStyle("-fx-font-size: 13; -fx-text-fill: white;");
            playerScoreBox.getChildren().addAll(nameLabel, scoreLabel);
            scoreTable.getChildren().add(playerScoreBox);
        }
        // Deck Info
        deckLabel = new Label("Deck: " + deckSize + " cards left");
        deckLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: white;");
        // Flipped Cards List (horizontal)
        flippedCardsBox = new HBox(5);
        Label flippedLabel = new Label("Flipped Cards:");
        flippedLabel.setStyle("-fx-font-size: 13; -fx-text-fill: white;");
        flippedCardsBox.getChildren().add(flippedLabel);
        updateFlippedCardsDisplay();
        topBox.getChildren().addAll(scoreTable, deckLabel, flippedCardsBox);
        rootPane.setTop(topBox);

        // Left: HBox for player name and 9 face-down cards (horizontal)
        HBox leftBox = new HBox(10);
        leftBox.setPadding(new Insets(0, 10, 0, 10));
        Label leftPlayerLabel = new Label(playerNames.get(2));
        leftPlayerLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: white;");
        VBox leftCardsRow = new VBox(5);
        for (int i = 0; i < 9; i++) {
            ImageView cardView = createCardBackView();

            VBox.setMargin(cardView, new Insets(i == 0 ? 0 : -60, 0, 0, 0)); // adjust -60 as needed

            leftCardsRow.getChildren().add(cardView);
        }
        leftBox.getChildren().addAll(leftPlayerLabel, leftCardsRow);
        rootPane.setLeft(leftBox);

        // Right: HBox for player name and 9 face-down cards (horizontal)
        HBox rightBox = new HBox(10);
        rightBox.setPadding(new Insets(0, 10, 0, 10));
        Label rightPlayerLabel = new Label(playerNames.get(1));
        rightPlayerLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: white;");
        VBox rightCardsRow = new VBox(0); // or new VBox(1);
        for (int i = 0; i < 9; i++) {
            ImageView cardView = createCardBackView();
            // Optionally, add a negative margin for overlap:
            VBox.setMargin(cardView, new Insets(i == 0 ? 0 : -60, 0, 0, 0)); // adjust -60 as needed
            rightCardsRow.getChildren().add(cardView);
        }
        rightBox.getChildren().addAll(rightPlayerLabel, rightCardsRow);
        rootPane.setRight(rightBox);

        // Center: VBox for played cards (HBox for 3 positions)
        VBox centerVBox = new VBox(10);
        playedCardsBox = new HBox(40);
        updatePlayedCardsDisplay();
        centerVBox.getChildren().add(playedCardsBox);
        rootPane.setCenter(centerVBox);

        // Bottom: VBox for hand and action buttons
        VBox bottomVBox = new VBox(10);
        handBox = new HBox(10);
        updateHandDisplay();
        handButtonBox = new HBox(20);
        leaveGameButton = new Button("Leave Game");
        leaveGameButton.setStyle("-fx-font-size: 14; -fx-background-color: #FF6B6B; -fx-text-fill: white;");
        leaveGameButton.setOnAction(e -> leaveGame());
        chooseTrumpButton = new Button("Choose Trump Suit");
        chooseTrumpButton.setStyle("-fx-font-size: 14; -fx-background-color: #4ECDC4; -fx-text-fill: white;");
        chooseTrumpButton.setOnAction(e -> showTrumpChoiceDialog());
        chooseTrumpButton.setDisable(trumpChosen);
        handButtonBox.getChildren().addAll(chooseTrumpButton, leaveGameButton);
        bottomVBox.getChildren().addAll(handBox, handButtonBox);
        rootPane.setBottom(bottomVBox);

        // Status label (below everything)
        statusLabel = new Label();
        statusLabel.setStyle("-fx-font-size: 14; -fx-text-fill: white; -fx-font-weight: bold;");
        statusLabel.setPadding(new Insets(10, 0, 0, 0));

        VBox root = new VBox(10, rootPane, statusLabel);
        root.setStyle("-fx-background-color: #2E8B57; -fx-padding: 20;");
        fxScene = new javafx.scene.Scene(root, 1000, 700);
        updateUI();
    }

    private ImageView createCardBackView() {
        ImageView cardView = new ImageView();
        cardView.setFitWidth(60); // Smaller size for opponent cards
        cardView.setFitHeight(90);
        cardView.setPreserveRatio(true);
        if (cardBackImage != null) {
            cardView.setImage(cardBackImage);
        } else {
            // Fallback - simple rectangle with text
            cardView.setImage(null);
            cardView.setStyle("-fx-background-color: navy; -fx-border-color: black; -fx-border-width: 1;");
        }
        return cardView;
    }

    private List<String> createDeck() {
        List<String> deck = new ArrayList<>();
        for (String suit : SUITS) {
            for (String rank : RANKS) {
                deck.add(rank + suit);
            }
        }
        return deck;
    }

    private void updateHandDisplay() {
        handBox.getChildren().clear();
        for (String card : hand) {
            Button cardBtn = new Button();
            ImageView cardImageView = new ImageView();
            cardImageView.setFitWidth(80);
            cardImageView.setFitHeight(120);
            cardImageView.setPreserveRatio(true);

            Image cardImage = loadCardImage(card);
            if (cardImage != null) {
                cardImageView.setImage(cardImage);
            } else {
                cardImageView.setImage(null);
                cardBtn.setText(card);
            }

            cardBtn.setGraphic(cardImageView);
            cardBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #FFFFFF; -fx-border-width: 1;");
            cardBtn.setOnAction(e -> playCard(card));
            cardBtn.setDisable(!isMyTurn() || !trumpChosen);
            handBox.getChildren().add(cardBtn);
        }
    }

    private void updatePlayedCardsDisplay() {
        playedCardsBox.getChildren().clear();
        double cardWidth = 80;
        double cardHeight = 120;

        // Left (Clara)
        VBox left = new VBox(5);
        Label leftLabel = new Label(playerNames.get(2));
        leftLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: white;");
        left.getChildren().add(leftLabel);

        ImageView leftPlayedCardView = new ImageView();
        leftPlayedCardView.setFitWidth(cardWidth);
        leftPlayedCardView.setFitHeight(cardHeight);
        leftPlayedCardView.setPreserveRatio(true);
        String leftCard = playedCards.get(2);
        if (!leftCard.isEmpty()) {
            Image leftCardImage = loadCardImage(leftCard);
            if (leftCardImage != null) {
                leftPlayedCardView.setImage(leftCardImage);
            } else {
                leftPlayedCardView.setImage(null);
                left.getChildren().add(new Label(leftCard));
            }
        } else {
            if (cardBackImage != null && trickCount > 0) {
                leftPlayedCardView.setImage(cardBackImage);
            } else {
                leftPlayedCardView.setImage(null);
            }
        }
        left.getChildren().add(leftPlayedCardView);

        // Center (You)
        VBox center = new VBox(5);
        Label centerLabel = new Label(playerNames.get(0));
        centerLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: white;");
        center.getChildren().add(centerLabel);

        ImageView centerPlayedCardView = new ImageView();
        centerPlayedCardView.setFitWidth(cardWidth);
        centerPlayedCardView.setFitHeight(cardHeight);
        centerPlayedCardView.setPreserveRatio(true);
        String centerCard = playedCards.get(0);
        if (!centerCard.isEmpty()) {
            Image centerCardImage = loadCardImage(centerCard);
            if (centerCardImage != null) {
                centerPlayedCardView.setImage(centerCardImage);
            } else {
                centerPlayedCardView.setImage(null);
                center.getChildren().add(new Label(centerCard));
            }
        } else {
            centerPlayedCardView.setImage(null);
        }
        center.getChildren().add(centerPlayedCardView);

        // Right (Ben)
        VBox right = new VBox(5);
        Label rightLabel = new Label(playerNames.get(1));
        rightLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: white;");
        right.getChildren().add(rightLabel);

        ImageView rightPlayedCardView = new ImageView();
        rightPlayedCardView.setFitWidth(cardWidth);
        rightPlayedCardView.setFitHeight(cardHeight);
        rightPlayedCardView.setPreserveRatio(true);
        String rightCard = playedCards.get(1);
        if (!rightCard.isEmpty()) {
            Image rightCardImage = loadCardImage(rightCard);
            if (rightCardImage != null) {
                rightPlayedCardView.setImage(rightCardImage);
            } else {
                rightPlayedCardView.setImage(null);
                right.getChildren().add(new Label(rightCard));
            }
        } else {
            if (cardBackImage != null && trickCount > 0) {
                rightPlayedCardView.setImage(cardBackImage);
            } else {
                rightPlayedCardView.setImage(null);
            }
        }
        right.getChildren().add(rightPlayedCardView);

        playedCardsBox.getChildren().addAll(left, center, right);
    }

    private Image loadCardImage(String cardString) {
        if (cardString == null || cardString.isEmpty()) return null;
        try {
            String imagePath = "/cards/" + mapCardStringToImagePath(cardString);
            Image image = new Image(getClass().getResourceAsStream(imagePath));
            return image.isError() ? null : image;
        } catch (Exception e) {
            System.err.println("Error loading image for card '" + cardString + "': " + e.getMessage());
            return null;
        }
    }

    private String mapCardStringToImagePath(String cardString) {
        String suit = cardString.substring(cardString.length() - 1);
        String rank = cardString.substring(0, cardString.length() - 1);

        String suitName = "";
        switch (suit) {
            case "♠": suitName = "spades"; break;
            case "♥": suitName = "hearts"; break;
            case "♦": suitName = "diamonds"; break;
            case "♣": suitName = "clubs"; break;
            default: suitName = "unknown";
        }

        String rankName = "";
        switch (rank) {
            case "6": rankName = "6"; break;
            case "7": rankName = "7"; break;
            case "8": rankName = "8"; break;
            case "9": rankName = "9"; break;
            case "Banner": rankName = "jack"; break;
            case "Under": rankName = "queen"; break;
            case "Ober": rankName = "king"; break;
            case "König": rankName = "ace"; break;
            case "10": rankName = "10"; break;
            case "Ass": rankName = "ace"; break;
            default: rankName = "unknown";
        }

        return rankName + "_of_" + suitName + ".png";
    }

    public javafx.scene.Scene getFxScene() {
        return fxScene;
    }

    public void playCard(String card) {
        if (!isMyTurn() || !trumpChosen) return;
        playedCards.set(currentPlayerIdx, card);
        hand.remove(card);
        // Add to flipped cards
        flippedCards.add(card);
        updateHandDisplay();
        updatePlayedCardsDisplay();
        updateFlippedCardsDisplay();
        statusLabel.setText("You played: " + card);
        nextTurn();
    }

    private void nextTurn() {
        if (allCardsPlayed()) {
            int winner = determineTrickWinner();
            playerScores[winner] += 1;
            statusLabel.setText("Trick won by: " + playerNames.get(winner));
            trickCount++;
            for (int i = 0; i < playedCards.size(); i++) playedCards.set(i, "");
            updatePlayedCardsDisplay();
            updateFlippedCardsDisplay();
            currentPlayerIdx = winner;
            updateHandDisplay();
            updateUI();
            if (trickCount == 9) {
                endGame();
            }
        } else {
            currentPlayerIdx = (currentPlayerIdx + 1) % 3;
            updateHandDisplay();
            updateUI();
        }
    }

    private boolean allCardsPlayed() {
        for (String card : playedCards) {
            if (card.isEmpty()) return false;
        }
        return true;
    }

    private int determineTrickWinner() {
        String leadSuit = null;
        int winner = 0;
        int bestValue = -1;
        for (int i = 0; i < playedCards.size(); i++) {
            String card = playedCards.get(i);
            if (card.isEmpty()) continue;
            String suit = card.substring(card.length() - 1);
            String rank = card.substring(0, card.length() - 1);
            int value = Arrays.asList(RANKS).indexOf(rank);
            if (i == 0) leadSuit = suit;
            if (trumpSuit != null && suit.equals(trumpSuit)) value += 100;
            else if (suit.equals(leadSuit)) value += 50;
            if (value > bestValue) {
                bestValue = value;
                winner = i;
            }
        }
        return winner;
    }

    private void updateUI() {
        deckLabel.setText("Deck: " + deckSize + " cards left");
        StringBuilder scoreText = new StringBuilder("Scores: ");
        for (int i = 0; i < playerNames.size(); i++) {
            scoreText.append(playerNames.get(i)).append(": ").append(playerScores[i]).append("  ");
        }
        statusLabel.setText((trumpChosen ? "Current turn: " + playerNames.get(currentPlayerIdx) : "Choose trump suit!") + "\n" + scoreText);
        chooseTrumpButton.setDisable(trumpChosen);
    }

    private void showTrumpChoiceDialog() {
        ChoiceDialog<String> dialog = new ChoiceDialog<>(SUITS[0], SUITS);
        dialog.setTitle("Choose Trump Suit");
        dialog.setHeaderText("Select the trump suit for this game:");
        dialog.setContentText("Trump suit:");
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(suit -> {
            trumpSuit = suit;
            trumpChosen = true;
            updateHandDisplay();
            updateUI();
        });
    }

    private boolean isMyTurn() {
        return currentPlayerIdx == 0;
    }

    public void leaveGame() {
        statusLabel.setText("You left the game. (Not yet implemented)");
    }

    @Override
    public void retrieveData() {
        // TODO: Update from server/game state
    }

    private void endGame() {
        int maxScore = Arrays.stream(playerScores).max().orElse(0);
        List<String> winners = new ArrayList<>();
        for (int i = 0; i < playerScores.length; i++) {
            if (playerScores[i] == maxScore) winners.add(playerNames.get(i));
        }
        statusLabel.setText("Game over! Winner: " + String.join(", ", winners));
        handBox.getChildren().clear();
    }

    // Update the horizontal flipped cards display
    private void updateFlippedCardsDisplay() {
        // Remove all except the label
        flippedCardsBox.getChildren().remove(1, flippedCardsBox.getChildren().size());
        for (String card : flippedCards) {
            Image img = loadCardImage(card);
            if (img != null) {
                ImageView imgView = new ImageView(img);
                imgView.setFitWidth(40);
                imgView.setFitHeight(60);
                imgView.setPreserveRatio(true);
                flippedCardsBox.getChildren().add(imgView);
            } else if (card != null && !card.isEmpty()) {
                Label cardLabel = new Label(card);
                cardLabel.setStyle("-fx-background-color: #fff; -fx-text-fill: #000; -fx-padding: 2 4 2 4; -fx-border-color: #333;");
                flippedCardsBox.getChildren().add(cardLabel);
            }
        }
    }
}