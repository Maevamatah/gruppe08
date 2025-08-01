package GameScenes.Scenes;
import GameScenes.Scene;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import mainapp.Main;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
/**
 * Shows a list of players currently online or available.
 */
public class PlayerListScene implements Scene {
    private ObservableList<String> players;
    private javafx.scene.Scene fxScene;
    /**
     * Initializes the scene with an empty list of players.
     */
    public PlayerListScene(){
        this.players = FXCollections.observableArrayList();
        buildScene();
    }
    /**
     * Builds the UI layout including title, player list, and back button.
     * This method is called during construction of the scene.
     */
    private void buildScene() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));
        // Titel
        Label title = new Label("Angemeldete Spieler");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        // Liste der Spieler
        ListView<String> playerListView = new ListView<>(players);
        playerListView.setPrefHeight(300);
        // Zurück-Button
        Button backButton = new Button("Zurück");
        backButton.setPrefWidth(100);
        backButton.setOnAction(e -> close());
        VBox content = new VBox(10, title, playerListView, backButton);
        content.setPadding(new Insets(10));
        root.setCenter(content);
        fxScene = new javafx.scene.Scene(root, 300, 400);
    }
    /**
     * Closes the player list view
     */
    public void close(){
        Main.changeScene(Main.scenes[2]);
    }
    public javafx.scene.Scene getFxScene() {
        return fxScene;
    }
    /**
     * Loads or updates the list of players from the server.
     */
    public void retrieveData() {
        Main.networkManager.sendMessage("playerList;" + Main.networkManager.getCookie());
    }
    public List<String> getPlayers() {
        return this.players;
    }


    /**
     * Handles messages received from the server to update the player list.
     * @param message the message from the server
     */
    public void handleServerMessage(String message) {
        if (message.startsWith("playerList")) {
            String[] parts = message.split(";");
            List<String> newPlayers = new ArrayList<>();
            if (parts.length > 1) {
                newPlayers.addAll(Arrays.asList(parts).subList(1, parts.length));
            }

            // GUI-Update nur im JavaFX-Thread
            Platform.runLater(() -> {
                players.setAll(newPlayers);  // ersetzt clear() + addAll()
            });
        }
    }
}
