package GameScenes.Scenes;

import GameScenes.Scene;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.util.Duration;
import mainapp.Main;
import mainapp.NetworkManager;

import java.util.*;

public class CosmicEidexGameScene implements Scene {
    private final javafx.scene.Scene fxScene;
    private Label statusLabel;
    private Label deckLabel;
    private HBox handBox;
    private HBox handButtonBox;
    private HBox playedCardsBox;
    private List<String> hand = new ArrayList<>();
    private List<String> playerNames = new ArrayList<>(Arrays.asList("You", "Player 2", "Player 3"));
    private Button leaveGameButton;
    private Button chooseTrumpButton;
    private Button startGameButton;
    private String trumpSuit;
    private boolean trumpChosen = false;
    private int currentPlayerIdx = -1;
    private int[] playerScores = new int[3];
    private List<String> playedCards = new ArrayList<>(Arrays.asList("", "", ""));
    private NetworkManager networkManager;
    private int myPlayerIndex = -1;
    private boolean isRoomOwner = false;
    private boolean gameStarted = false;
    private List<Label> scoreLabels;
    private List<Label> nameLabels;
    private HBox leftPlayerBox;
    private HBox rightPlayerBox;
    private BorderPane rootPane;

    private static final String CARD_BACK_IMAGE_PATH = "/resources/card.png";
    private Image cardBackImage;

    public CosmicEidexGameScene() {
        this.networkManager = Main.networkManager;

        try {
            cardBackImage = new Image(getClass().getResourceAsStream(CARD_BACK_IMAGE_PATH));
            if (cardBackImage == null) {
                System.out.println("Card back image is null, trying alternative path");
                cardBackImage = new Image(getClass().getResourceAsStream("/card_back.png"));
            }
            if (cardBackImage != null) {
                System.out.println("Card back image loaded successfully");
            } else {
                System.out.println("Could not load card back image from any path");
            }
        } catch (Exception e) {
            System.err.println("Error loading card back image: " + e.getMessage());
            cardBackImage = null;
        }

        rootPane = new BorderPane();
        rootPane.setPadding(new Insets(20));
        rootPane.setStyle("-fx-background-color: #2E8B57;");

        // Top section with scores and deck info - centered
        VBox topBox = new VBox(15);
        topBox.setAlignment(Pos.CENTER);
        topBox.setPadding(new Insets(10, 0, 10, 0));
        
        // Score table with better styling
        HBox scoreTable = new HBox(50);
        scoreTable.setAlignment(Pos.CENTER);
        scoreTable.setStyle("-fx-background-color: rgba(0,0,0,0.3); -fx-padding: 15; -fx-background-radius: 10;");
        
        List<Label> scoreLabels = new ArrayList<>();
        List<Label> nameLabels = new ArrayList<>();
        for (int i = 0; i < playerNames.size(); i++) {
            VBox playerScoreBox = new VBox(5);
            playerScoreBox.setAlignment(Pos.CENTER);
            playerScoreBox.setPadding(new Insets(5, 15, 5, 15));
            playerScoreBox.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-background-radius: 8; -fx-padding: 10;");
            
            Label nameLabel = new Label(playerNames.get(i));
            nameLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: white;");
            Label scoreLabel = new Label("Score: " + playerScores[i]);
            scoreLabel.setStyle("-fx-font-size: 18; -fx-text-fill: #FFD700; -fx-font-weight: bold;");
            
            scoreLabels.add(scoreLabel);
            nameLabels.add(nameLabel);
            playerScoreBox.getChildren().addAll(nameLabel, scoreLabel);
            scoreTable.getChildren().add(playerScoreBox);
        }
        
        deckLabel = new Label("Deck: ? cards left");
        deckLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: white;");
        deckLabel.setAlignment(Pos.CENTER);
        
        topBox.getChildren().addAll(scoreTable, deckLabel);
        rootPane.setTop(topBox);
        
        // Store score labels for updating
        this.scoreLabels = scoreLabels;
        this.nameLabels = nameLabels;

        // Player boxes on sides
        leftPlayerBox = createPlayerBox(2);
        rootPane.setLeft(leftPlayerBox);

        rightPlayerBox = createPlayerBox(1);
        rootPane.setRight(rightPlayerBox);

        // Center area for played cards and hand
        VBox centerVBox = new VBox(20);
        centerVBox.setAlignment(Pos.CENTER);
        
        // Played cards area
        playedCardsBox = new HBox(40);
        playedCardsBox.setAlignment(Pos.CENTER);
        updatePlayedCardsDisplay();
        
        // Hand area with better styling
        VBox handContainer = new VBox(15);
        handContainer.setAlignment(Pos.CENTER);
        handContainer.setStyle("-fx-background-color: rgba(0,0,0,0.2); -fx-padding: 20; -fx-background-radius: 15;");
        
        Label handLabel = new Label("Your Hand");
        handLabel.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: white;");
        handLabel.setAlignment(Pos.CENTER);
        
        handBox = new HBox(10);
        handBox.setAlignment(Pos.CENTER);
        updateHandDisplay();
        
        handContainer.getChildren().addAll(handLabel, handBox);
        
        centerVBox.getChildren().addAll(playedCardsBox, handContainer);
        rootPane.setCenter(centerVBox);

        // Bottom area for buttons only
        VBox bottomVBox = new VBox(15);
        bottomVBox.setAlignment(Pos.CENTER);
        handButtonBox = new HBox(20);
        handButtonBox.setAlignment(Pos.CENTER);

        leaveGameButton = new Button("Leave Game");
        leaveGameButton.setStyle("-fx-font-size: 14; -fx-background-color: #FF6B6B; -fx-text-fill: white; -fx-background-radius: 8; -fx-padding: 10;");
        leaveGameButton.setOnAction(e -> leaveGame());

        chooseTrumpButton = new Button("Choose Trump Suit");
        chooseTrumpButton.setStyle("-fx-font-size: 14; -fx-background-color: #4ECDC4; -fx-text-fill: white; -fx-background-radius: 8; -fx-padding: 10;");
        chooseTrumpButton.setOnAction(e -> showTrumpChoiceDialog());
        chooseTrumpButton.setDisable(false);

        startGameButton = new Button("Start Game");
        startGameButton.setStyle("-fx-font-size: 14; -fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 8; -fx-padding: 10;");
        startGameButton.setOnAction(e -> startGame());
        startGameButton.setDisable(false);

        handButtonBox.getChildren().addAll(chooseTrumpButton, startGameButton, leaveGameButton);
        bottomVBox.getChildren().addAll(handButtonBox);
        rootPane.setBottom(bottomVBox);

        statusLabel = new Label("Waiting for game to start...");
        statusLabel.setStyle("-fx-font-size: 14; -fx-text-fill: white; -fx-font-weight: bold;");
        statusLabel.setPadding(new Insets(10, 0, 0, 0));

        VBox root = new VBox(10, rootPane, statusLabel);
        root.setStyle("-fx-background-color: #2E8B57; -fx-padding: 20;");
        fxScene = new javafx.scene.Scene(root, 1000, 700);

        // Set up periodic state updates


        // Initial data request
        checkRoomOwner();
        networkManager.getGameState();
        networkManager.getPlayerHand();
        
        // Set up periodic bot move checking
        Timeline botMoveTimer = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            if (gameStarted && isMyTurn() && !trumpChosen) {
                // It's my turn to choose trump
                System.out.println("My turn to choose trump");
            } else if (gameStarted && isMyTurn() && trumpChosen) {
                // It's my turn to play a card
                System.out.println("My turn to play a card");
            }
        }));
        botMoveTimer.setCycleCount(Timeline.INDEFINITE);
        botMoveTimer.play();
    }

    private void startGame() {
        if (isRoomOwner) {
            networkManager.startGame();
            startGameButton.setDisable(true);
        }
    }

    private HBox createPlayerBox(int playerIdx) {
        HBox box = new HBox(10);
        box.setPadding(new Insets(0, 10, 0, 10));
        box.setAlignment(Pos.CENTER);
        
        // Create player label with better styling
        Label playerLabel = new Label(playerNames.get(playerIdx));
        playerLabel.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: white; -fx-background-color: rgba(0,0,0,0.5); -fx-padding: 8; -fx-background-radius: 5;");
        playerLabel.setAlignment(Pos.CENTER);
        
        // Create cards row with overlapping card backs
        VBox cardsRow = new VBox(5);
        cardsRow.setAlignment(Pos.CENTER);
        cardsRow.setStyle("-fx-background-color: rgba(0,0,0,0.2); -fx-padding: 10; -fx-background-radius: 10;");
        
        for (int i = 0; i < 9; i++) {
            ImageView cardView = createCardBackView();
            VBox.setMargin(cardView, new Insets(i == 0 ? 0 : -60, 0, 0, 0));
            cardsRow.getChildren().add(cardView);
        }
        
        // Create a container for the player info
        VBox playerContainer = new VBox(10);
        playerContainer.setAlignment(Pos.CENTER);
        playerContainer.getChildren().addAll(playerLabel, cardsRow);
        
        box.getChildren().add(playerContainer);
        return box;
    }

    private ImageView createCardBackView() {
        ImageView cardView = new ImageView();
        cardView.setFitWidth(60);
        cardView.setFitHeight(90);
        cardView.setPreserveRatio(true);
        if (cardBackImage != null) {
            cardView.setImage(cardBackImage);
        } else {
            // Create a styled card back if image is not available
            cardView.setStyle("-fx-background-color: navy; -fx-border-color: white; -fx-border-width: 2; -fx-background-radius: 5;");

        }
        return cardView;
    }

    private void updateHandDisplay() {
        System.out.println("Updating hand display with " + hand.size() + " cards");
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
                cardBtn.setText(card);
            }

            cardBtn.setGraphic(cardImageView);
            cardBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #FFFFFF; -fx-border-width: 1;");
            cardBtn.setOnAction(e -> playCard(card));
            
            boolean isMyTurnFlag = isMyTurn();
            boolean canPlay = isMyTurnFlag && trumpChosen && gameStarted;
            cardBtn.setDisable(!canPlay);
            
            System.out.println("Card button for " + card + ": isMyTurn=" + isMyTurnFlag + ", trumpChosen=" + trumpChosen + ", gameStarted=" + gameStarted + ", canPlay=" + canPlay);
            
            // Add visual feedback for disabled state
            if (!canPlay) {
                cardBtn.setStyle("-fx-background-color: #666666; -fx-border-color: #999999; -fx-border-width: 1;");
            } else {
                cardBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #FFFFFF; -fx-border-width: 1;");
            }
            
            handBox.getChildren().add(cardBtn);
        }
    }

    private void updatePlayedCardsDisplay() {
        playedCardsBox.getChildren().clear();
        double cardWidth = 80;
        double cardHeight = 120;

        VBox left = createPlayedCardBox(2, cardWidth, cardHeight);
        VBox center = createPlayedCardBox(0, cardWidth, cardHeight);
        VBox right = createPlayedCardBox(1, cardWidth, cardHeight);

        playedCardsBox.getChildren().addAll(left, center, right);
    }

    private VBox createPlayedCardBox(int playerIdx, double width, double height) {
        VBox box = new VBox(5);
        Label label = new Label(playerNames.get(playerIdx));
        label.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: white;");
        box.getChildren().add(label);

        ImageView cardView = new ImageView();
        cardView.setFitWidth(width);
        cardView.setFitHeight(height);
        cardView.setPreserveRatio(true);

        String playedCard = playedCards.get(playerIdx);
        if (!playedCard.isEmpty()) {
            Image cardImage = loadCardImage(playedCard);
            if (cardImage != null) {
                cardView.setImage(cardImage);
            } else {
                box.getChildren().add(new Label(playedCard));
            }
        } else if (cardBackImage != null) {
            cardView.setImage(cardBackImage);
        }
        box.getChildren().add(cardView);
        return box;
    }

    private Image loadCardImage(String cardString) {
        if (cardString == null || cardString.isEmpty()) return null;
        try {
            String imagePath = "/resources/cards/" + mapCardStringToImagePath(cardString);
            return new Image(getClass().getResourceAsStream(imagePath));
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
            default: suitName = "clubs";
        }

        String rankName = "";
        switch (rank) {
            case "6": rankName = "6"; break;
            case "7": rankName = "7"; break;
            case "8": rankName = "8"; break;
            case "9": rankName = "9"; break;
            case "10": rankName = "10"; break;
            case "Banner": rankName = "jack"; break;
            case "Under": rankName = "queen"; break;
            case "Ober": rankName = "king"; break;
            case "König": rankName = "ace"; break;
            default: rankName = "unknown";
        }

        return rankName + "_of_" + suitName + ".png";
    }

    public javafx.scene.Scene getFxScene() {
        return fxScene;
    }

    public void playCard(String card) {
        System.out.println("playCard called with card: " + card);
        System.out.println("Conditions: isMyTurn=" + isMyTurn() + ", trumpChosen=" + trumpChosen + ", gameStarted=" + gameStarted);
        if (!isMyTurn() || !trumpChosen || !gameStarted) {
            System.out.println("Cannot play card - conditions not met");
            return;
        }
        System.out.println("Sending playCard to server: " + card);
        networkManager.playCard(card);
    }

    private void updateUI() {
        // Update score display in the top section
        updateScoreDisplay();
        
        String statusText;
        if (!gameStarted) {
            statusText = "Waiting for game to start...";
            if (isRoomOwner) {
                statusText += " (You can start the game)";
            }
        } else if (!trumpChosen) {
            statusText = "Choose trump suit!";
        } else {
            statusText = "Current turn: " + playerNames.get(currentPlayerIdx);
        }

        statusLabel.setText(statusText);
        
        // Update button states
        boolean canChooseTrump = isMyTurn() && !trumpChosen && gameStarted;
        boolean canStartGame = isRoomOwner && !gameStarted;
        
        System.out.println("Button states: canChooseTrump=" + canChooseTrump + ", canStartGame=" + canStartGame);
        System.out.println("Conditions: isMyTurn=" + isMyTurn() + ", trumpChosen=" + trumpChosen + ", gameStarted=" + gameStarted + ", isRoomOwner=" + isRoomOwner);
        
        chooseTrumpButton.setDisable(!canChooseTrump);
        startGameButton.setDisable(!canStartGame);
        
        // Update hand display to reflect current state
        updateHandDisplay();
    }
    
    private void updateScoreDisplay() {
        // Update the score labels in the top section
        if (scoreLabels != null && nameLabels != null) {
            for (int i = 0; i < Math.min(scoreLabels.size(), playerScores.length); i++) {
                scoreLabels.get(i).setText("Score: " + playerScores[i]);
                nameLabels.get(i).setText(playerNames.get(i));
            }
        }
        System.out.println("Scores updated: " + Arrays.toString(playerScores));
        System.out.println("Player names: " + playerNames);
    }
    
    private void updatePlayerBoxes() {
        // Update the side player boxes with current player names
        if (leftPlayerBox != null && rightPlayerBox != null && playerNames.size() >= 3) {
            // Update left player box (player index 2)
            if (leftPlayerBox.getChildren().size() > 0) {
                VBox leftContainer = (VBox) leftPlayerBox.getChildren().get(0);
                if (leftContainer.getChildren().size() > 0) {
                    Label leftLabel = (Label) leftContainer.getChildren().get(0);
                    leftLabel.setText(playerNames.get(2));
                }
            }
            
            // Update right player box (player index 1)
            if (rightPlayerBox.getChildren().size() > 0) {
                VBox rightContainer = (VBox) rightPlayerBox.getChildren().get(0);
                if (rightContainer.getChildren().size() > 0) {
                    Label rightLabel = (Label) rightContainer.getChildren().get(0);
                    rightLabel.setText(playerNames.get(1));
                }
            }
        }
    }

    private void showTrumpChoiceDialog() {
        String[] SUITS = {"♠", "♥", "♦", "♣"};
        ChoiceDialog<String> dialog = new ChoiceDialog<>(SUITS[0], SUITS);
        dialog.setTitle("Choose Trump Suit");
        dialog.setHeaderText("Select the trump suit for this game:");
        dialog.setContentText("Trump suit:");
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(suit -> {
            System.out.println("Trump suit chosen: " + suit);
            trumpSuit = suit;
            trumpChosen = true;
            networkManager.setTrump(suit);
            updateUI();
        });
    }

    private boolean isMyTurn() {
        boolean result = currentPlayerIdx == myPlayerIndex;
        System.out.println("isMyTurn check: currentPlayerIdx=" + currentPlayerIdx + ", myPlayerIndex=" + myPlayerIndex + ", result=" + result);
        return result;
    }

    public void leaveGame() {
        networkManager.leaveRoom();
        Main.changeScene(Main.scenes[2]);
    }



//
public void handleServerMessage(String message) {
    Platform.runLater(() -> {
        System.out.println("Client received message: " + message);
        String[] parts = message.split(";");
        if (parts.length == 0) return;

        switch (parts[0]) {
            case "gameState":
                System.out.println("Handling gameState message");
                handleGameState(parts);
                break;
            case "playerHand":
                System.out.println("Handling playerHand message");
                handlePlayerHand(parts);
                break;
            case "roomOwner":
                System.out.println("Handling roomOwner message");
                isRoomOwner = true;
                startGameButton.setDisable(gameStarted);
                updateUI();
                break;
            case "gameStarted":
                System.out.println("Handling gameStarted message");
                gameStarted = true;
                statusLabel.setText("Game started! Waiting for first turn...");
                startGameButton.setDisable(true);
                // Request updated state immediately
                networkManager.getGameState();
                networkManager.getPlayerHand();
                updateUI();
                System.out.println("Game started - current state: gameStarted=" + gameStarted + ", trumpChosen=" + trumpChosen + ", currentPlayerIdx=" + currentPlayerIdx);
                break;
            case "gameOver":
                System.out.println("Handling gameOver message");
                handleGameOver(parts);
                break;
            case "playerInfo":
                System.out.println("Handling playerInfo message");
                handlePlayerInfo(parts);
                break;
            case "error":
                String errorMsg = parts.length > 1 ? parts[1] : "Unknown error";
                System.out.println("Handling error message: " + errorMsg);
                statusLabel.setText("Error: " + errorMsg);
                break;
            default:
                System.out.println("Unknown message type: " + parts[0]);
                break;
        }
    });
}

    private void handleGameState(String[] parts) {
        if (parts.length >= 13) {
            System.out.println("Processing game state: currentPlayer=" + parts[1] + ", trump=" + parts[2] + ", deckSize=" + parts[3]);
            
            currentPlayerIdx = Integer.parseInt(parts[1]);
            trumpSuit = parts[2].equals("null") ? null : parts[2];
            trumpChosen = trumpSuit != null;
            int deckSize = Integer.parseInt(parts[3]);
            boolean newGameStarted = deckSize < 36;
            
            System.out.println("Game state: currentPlayerIdx=" + currentPlayerIdx + ", trumpChosen=" + trumpChosen + ", deckSize=" + deckSize + ", newGameStarted=" + newGameStarted);
            
            // Update game started state
            if (newGameStarted && !gameStarted) {
                gameStarted = true;
                System.out.println("Game started! Setting gameStarted=true");
                Platform.runLater(() -> {
                    statusLabel.setText("Game started! Waiting for first turn...");
                    startGameButton.setDisable(true);
                });
            } else if (newGameStarted) {
                gameStarted = true;
                System.out.println("Game already started, ensuring gameStarted=true");
            }
            
            // Update scores
            System.out.println("Updating scores from server data:");
            for (int i = 0; i < 3; i++) {
                int newScore = Integer.parseInt(parts[4 + i]);
                System.out.println("Player " + i + " score: " + playerScores[i] + " -> " + newScore);
                playerScores[i] = newScore;
            }

            // Update played cards
            for (int i = 0; i < 3; i++) {
                playedCards.set(i, parts[7 + i].equals("null") ? "" : parts[7 + i]);
            }

            // Update player names
            List<String> names = new ArrayList<>();
            for (int i = 10; i < 13; i++) {
                String name = parts[i].equals("null") ? "Player " + (i - 9) : parts[i];
                if (name.equals("Bot")) {
                    name = "Bot " + (i - 9);
                }
                names.add(name);
            }
            playerNames = names;
            
            // Update the side player boxes with new names
            updatePlayerBoxes();
            
            System.out.println("Player names from server: " + playerNames);
            System.out.println("Game state received - currentPlayerIdx: " + currentPlayerIdx + ", trumpSuit: " + trumpSuit + ", deckSize: " + deckSize);
            System.out.println("Scores from server: " + Arrays.toString(playerScores));
            System.out.println("My cookie: " + networkManager.getCookie());

            // Identify player index - we need to get the actual username from the server
            // For now, let's try to identify by requesting our player info
            if (myPlayerIndex == -1) {
                // Request player info to identify ourselves
                networkManager.sendMessage("getPlayerInfo;" + networkManager.getCookie());
            } else {
                // We already have our player index, update the player names
                if (myPlayerIndex < playerNames.size()) {
                    playerNames.set(myPlayerIndex, "You");
                }
            }
            
            System.out.println("Player identification: myPlayerIndex=" + myPlayerIndex + ", isMyTurn=" + isMyTurn());

            deckLabel.setText("Deck: " + deckSize + " cards left");
            System.out.println("Final game state after processing: gameStarted=" + gameStarted + ", trumpChosen=" + trumpChosen + ", currentPlayerIdx=" + currentPlayerIdx + ", myPlayerIndex=" + myPlayerIndex);
            updateUI();
            updatePlayedCardsDisplay();
        }
    }

    private void handlePlayerHand(String[] parts) {
        System.out.println("Processing player hand with " + (parts.length - 1) + " cards");
        hand.clear();
        for (int i = 1; i < parts.length; i++) {
            if (!parts[i].equals("null") && !parts[i].isEmpty()) {
                hand.add(parts[i]);
                System.out.println("Added card: " + parts[i]);
            }
        }
        System.out.println("Total cards in hand: " + hand.size());
        System.out.println("Hand cards: " + hand);
        
        // Check if hand is empty (game might be over)
        if (hand.isEmpty() && gameStarted) {
            System.out.println("Hand is empty - checking if game should end");
            // Request updated game state to check if game is over
            networkManager.getGameState();
        }
        
        updateHandDisplay();
    }

    private void handlePlayerInfo(String[] parts) {
        if (parts.length >= 3) {
            String username = parts[1];
            int playerIndex = Integer.parseInt(parts[2]);
            System.out.println("Received player info: username=" + username + ", playerIndex=" + playerIndex);
            
            myPlayerIndex = playerIndex;
            if (playerIndex < playerNames.size()) {
                playerNames.set(playerIndex, "You");
            }
            
            System.out.println("Updated player identification: myPlayerIndex=" + myPlayerIndex);
            updatePlayerBoxes();
            updateUI();
        }
    }

    private void handleGameOver(String[] parts) {
        gameStarted = false;
        String winnerText;
        if (parts.length == 2) {
            int winnerIdx = Integer.parseInt(parts[1]);
            winnerText = playerNames.get(winnerIdx) + " wins!";
        } else {
            List<String> winners = new ArrayList<>();
            for (int i = 1; i < parts.length; i++) {
                winners.add(playerNames.get(Integer.parseInt(parts[i])));
            }
            winnerText = "Tie between: " + String.join(", ", winners);
        }
        
        // Show final scores with better formatting
        StringBuilder finalScoreText = new StringBuilder("🏆 FINAL SCORES 🏆\n");
        finalScoreText.append("═══════════════════\n");
        for (int i = 0; i < playerNames.size(); i++) {
            finalScoreText.append("• ").append(playerNames.get(i)).append(": ").append(playerScores[i]).append(" points\n");
        }
        finalScoreText.append("═══════════════════");
        
        // Create a prominent winner display
        VBox winnerDisplay = new VBox(10);
        winnerDisplay.setAlignment(Pos.CENTER);
        winnerDisplay.setStyle("-fx-background-color: rgba(255,215,0,0.3); -fx-padding: 20; -fx-background-radius: 15; -fx-border-color: #FFD700; -fx-border-width: 3; -fx-border-radius: 15;");
        
        Label winnerLabel = new Label("🎉 GAME OVER 🎉");
        winnerLabel.setStyle("-fx-font-size: 24; -fx-font-weight: bold; -fx-text-fill: #FFD700;");
        winnerLabel.setAlignment(Pos.CENTER);
        
        Label winnerNameLabel = new Label(winnerText);
        winnerNameLabel.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: white;");
        winnerNameLabel.setAlignment(Pos.CENTER);
        
        Label scoresLabel = new Label(finalScoreText.toString());
        scoresLabel.setStyle("-fx-font-size: 16; -fx-text-fill: white; -fx-font-weight: bold;");
        scoresLabel.setAlignment(Pos.CENTER);
        
        winnerDisplay.getChildren().addAll(winnerLabel, winnerNameLabel, scoresLabel);
        
        // Clear the center area and show winner
        VBox centerVBox = (VBox) rootPane.getCenter();
        centerVBox.getChildren().clear();
        centerVBox.getChildren().add(winnerDisplay);
        
        // Clear hand and disable buttons
        handBox.getChildren().clear();
        chooseTrumpButton.setDisable(true);
        startGameButton.setDisable(true);
        
        System.out.println("Game Over! Winner: " + winnerText);
        System.out.println("Final scores: " + Arrays.toString(playerScores));
    }

    @Override
    public void retrieveData() {
        networkManager.getGameState();
        networkManager.getPlayerHand();
        checkRoomOwner();
        // Request player info to identify ourselves
        if (networkManager.getCookie() != null) {
            networkManager.sendMessage("getPlayerInfo;" + networkManager.getCookie());
        }
    }

    private void checkRoomOwner() {
        if (networkManager.getCookie() != null) {
            networkManager.sendMessage("checkRoomOwner;" + networkManager.getCookie());
        }
    }
}