package GameScenes.Scenes;


import GameScenes.Scene;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import mainapp.Main;

public class EditRoomScene implements Scene {
    private String name;
    private String[] players;
    private javafx.scene.Scene fxScene;

    public EditRoomScene() {
        this.name = "";
        this.players = new String[3];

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
            } else if (!playerList.getItems().contains("Bot Nr. 2")) {
                playerList.getItems().add("Bot Nr. 2");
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

    public javafx.scene.Scene getScene() {
        return fxScene;
    }

    public void deleteRoom() {

    }

    public void removePlayer() {

    }

    public void addBot() {

    }

    public void sendData() {

    }

    public void cancel() {
        Main.changeScene(Main.scenes[2]);
    }

    public void retrieveData() {

    }
}
