package GameScenes.Scenes;


import GameScenes.Scene;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import mainapp.Main;


/**
 * Scene for editing an existing game room.
 * Allows the user to rename the room, manage players, add bots, and remove the room.
 */
public class EditRoomScene implements Scene {
    private String name;
    private String[] players;
    private javafx.scene.Scene fxScene;
    private mainapp.NetworkManager networkManager;


    /**
     * Builds the constructor of editing a room.
     * Includes room name input, player list, buttons to add/remove bots, and save/delete options.
     */
    public EditRoomScene() {
        this.name = "";
        this.players = new String[3];
        this.networkManager = mainapp.Main.networkManager;

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        Label title = new Label("Spielraum bearbeiten");
        title.setFont(new Font(18));
        BorderPane.setAlignment(title, Pos.CENTER);
        root.setTop(title);

        VBox center = new VBox(10);


        TextField roomNameField = new TextField(name);
        roomNameField.setPromptText("Raumname");


        Label playerLabel = new Label("Spieler");
        ListView<String> playerList = new ListView<>();
        for (String p : players) {
            if (p != null) playerList.getItems().add(p);
        }

        Button removePlayerBtn = new Button("Spieler entfernen");
        removePlayerBtn.setOnAction(e -> {
            String selected = playerList.getSelectionModel().getSelectedItem();
            if (selected != null && !selected.startsWith("Bot")) {
                playerList.getItems().remove(selected);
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
     * Called when the user chooses to delete the room.
     */
    public void deleteRoom() {
        networkManager.deleteRoom();

        Alert alert = new Alert(Alert.AlertType.INFORMATION, "Raum wurde gelöscht.", ButtonType.OK);
        alert.showAndWait();
    }
    /**
     * Intended to handle logic for removing players.
     */
    public void removePlayer() {

    }
    /**
     * Intended to handle logic for adding bots.
     */
    public void addBot() {

    }

    public void sendData() {
        if (name != null && !name.isBlank()) {
            networkManager.editRoom(name);
        }
    }
    /**
     * Cancels editing and goes back to the lobby.
     */
    public void cancel() {
        Main.changeScene(Main.scenes[2]);
    }
    /**
     * Called when the scene is shown.
     * Should refresh displayed data
     */
    public void retrieveData() {

    }
}
