package GameScenes.Scenes;

import GameScenes.Scene;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import mainapp.Main;

import java.util.ArrayList;
import java.util.List;

/**
 * Scene for editing an existing game room.
 * Allows the user to rename the room, manage players, add bots, and remove the room.
 */
public class EditRoomScene implements Scene {
    private String name;
    private String[] players;
    private javafx.scene.Scene fxScene;
    private mainapp.NetworkManager networkManager;
    private ListView<String> playerList;
    private TextField roomNameField;

    /**
     * Constructs the EditRoomScene for a specific room.
     * @param roomName the name of the room to edit
     */
    public EditRoomScene(String roomName) {
        this.name = roomName != null ? roomName : "";
        this.players = new String[3];
        this.networkManager = Main.networkManager;
        this.playerList = new ListView<>();

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        Label title = new Label("Spielraum bearbeiten");
        title.setFont(new Font(18));
        BorderPane.setAlignment(title, Pos.CENTER);
        root.setTop(title);

        VBox center = new VBox(10);

        roomNameField = new TextField(name);
        roomNameField.setPromptText("Raumname");

        Label playerLabel = new Label("Spieler");

        Button removePlayerBtn = new Button("Spieler entfernen");
        removePlayerBtn.setOnAction(e -> {
            String selected = playerList.getSelectionModel().getSelectedItem();
            if (selected != null && !selected.startsWith("Bot")) {
                playerList.getItems().remove(selected);
                networkManager.sendMessage("removePlayer;" + networkManager.getCookie() + ";" + selected);
            }
        });

        // Bot hinzufügen
        Button addBotBtn = new Button("Bot hinzufügen");
        addBotBtn.setOnAction(e -> {
            if (!playerList.getItems().contains("Bot Nr. 1")) {
                playerList.getItems().add("Bot Nr. 1");
                networkManager.addBot(1); // Default medium difficulty
            } else if (!playerList.getItems().contains("Bot Nr. 2")) {
                playerList.getItems().add("Bot Nr. 2");
                networkManager.addBot(1); // Default medium difficulty
            }
        });

        VBox playerBox = new VBox(5, playerLabel, playerList, removePlayerBtn, addBotBtn);
        center.getChildren().addAll(new Label("Raumname:"), roomNameField, playerBox);
        root.setCenter(center);

        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER);

        Button saveBtn = new Button("Speichern");
        saveBtn.setOnAction(e -> {
            this.name = roomNameField.getText();
            this.players = playerList.getItems().toArray(new String[0]);
            sendData();
        });

        Button cancelBtn = new Button("Abbrechen");
        cancelBtn.setOnAction(e -> cancel());

        Button deleteBtn = new Button("Raum löschen");
        deleteBtn.setOnAction(e -> {
            deleteRoom();
            cancel();
        });

        buttons.getChildren().addAll(saveBtn, cancelBtn, deleteBtn);
        root.setBottom(buttons);

        fxScene = new javafx.scene.Scene(root, 450, 400);
    }
    /**
     * Returns the scene so it can be displayed in the main window.
     * @return the JavaFX scene for editing the room
     */
    public javafx.scene.Scene getScene() {
        return fxScene;
    }
    /**
     * Called when the scene is shown.
     * Should refresh displayed data
     */
    @Override
    public void retrieveData() {
        if (name != null && !name.isBlank()) {
            networkManager.sendMessage("getRoomDetails;" + networkManager.getCookie() + ";" + name);
        } else {
            System.err.println("Kein Raumname gesetzt.");
        }
    }
    /**
     * Handles server messages.
     * Updates the player list with the received room data.
     * @param message sent by the server.
     */
    public void handleServerMessage(String message) {
        if (message.startsWith("roomDetails")) {
            String[] parts = message.split(";");
            List<String> players = new ArrayList<>();
            for (int i = 1; i < parts.length; i++) {
                players.add(parts[i]);
            }

            Platform.runLater(() -> {
                playerList.getItems().clear();
                playerList.getItems().addAll(players);
            });
        }
    }
    /**
     * Sends the updated room name to the server.
     */
    public void sendData() {
        if (name != null && !name.isBlank()) {
            networkManager.editRoom(name);
        }
    }
    /**
     * Called when the user chooses to delete the room.
     */
    public void deleteRoom() {
        networkManager.deleteRoom();
        Alert alert = new Alert(Alert.AlertType.INFORMATION, "Raum wurde gelöscht.", ButtonType.OK);
        alert.showAndWait();
    }
    /**
     * returns back to lobby.
     */
    public void cancel() {
        Main.changeScene(Main.scenes[2]);
    }
}

