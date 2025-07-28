package GameScenes.Scenes;

import GameScenes.Scene;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import mainapp.Main;
import mainapp.NetworkManager;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


/**
 * Scene that shows the leaderboard with all players and their number of wins.
 * Displays the data in a sortable table.
 */
public class LeaderboardScene implements Scene {
    private List<String> players;
    private List<Integer> wins;
    private NetworkManager networkManager;
    private TableView<PlayerEntry> table;
    private javafx.scene.Scene fxScene;
    private ObservableList<PlayerEntry> entries = FXCollections.observableArrayList();

    /**
     * Creates a leaderboard scene with placeholder test data.
     * Real values comes later from the server.
     */
    public LeaderboardScene() {
        this.players = new ArrayList<>();
        this.wins = new ArrayList<>();
        this.networkManager = Main.networkManager;

        buildScene();
        retrieveData();
    }


    /**
     * Constructs and lays out the scene UI.
     * Sorts the players by win count and builds a table view.
     */
    private void buildScene() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: #f8f9fa;");

        // Title with improved styling
        Label title = new Label("🏆 Bestenliste");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        title.setStyle("-fx-text-fill: #495057; -fx-padding: 0 0 10 0;");
        BorderPane.setAlignment(title, Pos.CENTER);
        root.setTop(title);

        // Table with improved styling
        table = new TableView<>(entries);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13px; -fx-background-color: white; " +
                      "-fx-border-color: #dee2e6; -fx-border-radius: 8px; -fx-background-radius: 8px;");

        TableColumn<PlayerEntry, String> nameCol = new TableColumn<>("Spielername");
        nameCol.setCellValueFactory(data -> data.getValue().nameProperty());
        nameCol.setStyle("-fx-font-weight: bold; -fx-text-fill: #495057;");
        nameCol.setPrefWidth(200);

        TableColumn<PlayerEntry, Integer> winsCol = new TableColumn<>("Siege");
        winsCol.setCellValueFactory(data -> data.getValue().winsProperty().asObject());
        winsCol.setStyle("-fx-font-weight: bold; -fx-text-fill: #28a745;");
        winsCol.setPrefWidth(100);

        table.getColumns().addAll(nameCol, winsCol);

        // Add some sample data for testing
        List<PlayerEntry> entries = new ArrayList<>();
        for (int i = 0; i < players.size(); i++) {
            entries.add(new PlayerEntry(players.get(i), wins.get(i)));
        }

        entries.sort(Comparator.comparingInt(PlayerEntry::getWins).reversed());
        table.getItems().addAll(entries);

        // Center the table with some padding
        VBox tableContainer = new VBox(table);
        tableContainer.setPadding(new Insets(20));
        tableContainer.setAlignment(Pos.CENTER);
        root.setCenter(tableContainer);

        // Back button with improved styling
        Button backBtn = new Button("← Zurück zur Lobby");
        backBtn.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 14px; -fx-font-weight: bold; " +
                        "-fx-background-color: #6c757d; -fx-text-fill: white; -fx-border-radius: 6px; " +
                        "-fx-background-radius: 6px; -fx-padding: 10px 20px; -fx-cursor: hand;");
        
        backBtn.setOnMouseEntered(e -> backBtn.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 14px; -fx-font-weight: bold; " +
                                                       "-fx-background-color: #5a6268; -fx-text-fill: white; -fx-border-radius: 6px; " +
                                                       "-fx-background-radius: 6px; -fx-padding: 10px 20px; -fx-cursor: hand;"));
        backBtn.setOnMouseExited(e -> backBtn.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 14px; -fx-font-weight: bold; " +
                                                      "-fx-background-color: #6c757d; -fx-text-fill: white; -fx-border-radius: 6px; " +
                                                      "-fx-background-radius: 6px; -fx-padding: 10px 20px; -fx-cursor: hand;"));
        
        backBtn.setOnAction(e -> cancel());
        
        HBox buttonBox = new HBox(backBtn);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(20, 0, 0, 0));
        root.setBottom(buttonBox);

        fxScene = new javafx.scene.Scene(root, 500, 600);
    }
    /**
     * Helper class that represents a row in the leaderboard table.
     */
    //helper functions für Tabelle
    public static class PlayerEntry {
        private final javafx.beans.property.SimpleStringProperty name;
        private final javafx.beans.property.SimpleIntegerProperty wins;

        public PlayerEntry(String name, int wins) {
            this.name = new javafx.beans.property.SimpleStringProperty(name);
            this.wins = new javafx.beans.property.SimpleIntegerProperty(wins);
        }

        public String getName() {
            return name.get();
        }

        public javafx.beans.property.StringProperty nameProperty() {
            return name;
        }

        public int getWins() {
            return wins.get();
        }

        public javafx.beans.property.IntegerProperty winsProperty() {
            return wins;
        }
    }
    /**
     * Returns the JavaFX Scene that render the leaderboard UI.
     * @return the JavaFX scene
     */
    public javafx.scene.Scene getFxScene() {
        return fxScene;
    }

    /**
     * Goes back to the lobby screen.
     */
    public void cancel() {
        Main.changeScene(Main.scenes[2]);
    }
    /**
     * Placeholder for refreshing leaderboard data.
     */
    public void retrieveData() {
        Main.networkManager.sendMessage("getLeaderboard;" + Main.networkManager.getCookie());
    }


    public void handleServerMessage(String message) {
        System.out.println("LeaderboardScene received message: " + message);

        if (message.startsWith("leaderboard")) {
            String[] parts = message.split(";");
            List<PlayerEntry> entries = new ArrayList<>();

            for (int i = 1; i < parts.length; i++) {
                String[] playerData = parts[i].split(",");
                if (playerData.length == 2) {
                    String name = playerData[0];
                    int wins = Integer.parseInt(playerData[1]);
                    entries.add(new PlayerEntry(name, wins));
                }
            }

            Platform.runLater(() -> {
                this.entries.setAll(entries);
            });
        }
    }

    private void updatePlayerList(String[] parts) {
        players.clear();
        wins.clear();

        // Parse player list from server
        // Format: playerList;player1;wins1;player2;wins2;...
        for (int i = 1; i < parts.length; i += 2) {
            if (i + 1 < parts.length) {
                String playerName = parts[i];
                try {
                    int playerWins = Integer.parseInt(parts[i + 1]);
                    players.add(playerName);
                    wins.add(playerWins);
                } catch (NumberFormatException e) {
                    // Skip invalid entries
                }
            }
        }

        // Update table
        table.getItems().clear();
        List<PlayerEntry> entries = new ArrayList<>();
        for (int i = 0; i < players.size(); i++) {
            entries.add(new PlayerEntry(players.get(i), wins.get(i)));
        }
        entries.sort(Comparator.comparingInt(PlayerEntry::getWins).reversed());
        table.getItems().addAll(entries);
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.showAndWait();
    }
}
