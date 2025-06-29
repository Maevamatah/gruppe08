package GameScenes.Scenes;

import GameScenes.Chat;
import GameScenes.Scene;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import mainapp.Main;

public class RoomInfoScene implements Scene {
    private Chat chat;
    private String[] players;
    private javafx.scene.Scene fxScene;
    private String name;

    public RoomInfoScene(String name) {
        this.chat = new Chat();
        this.players = new String[]{"Elly", "Bot Nr. 1", null}; //test data

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));


        Label title = new Label("Spielraum Info");
        title.setFont(new Font(18));
        BorderPane.setAlignment(title, Pos.CENTER);
        root.setTop(title);


        VBox center = new VBox(10);

        TextField roomName = new TextField(name); //test
        roomName.setEditable(false);

        HBox infoArea = new HBox(10);


        VBox playerBox = new VBox(5);
        Label playerTitle = new Label("Spieler");
        ListView<String> playerList = new ListView<>();
        for (String p : players) {
            if (p != null) playerList.getItems().add(p);
        }

        Label playerCount = new Label("2 / 3 Spieler");
        playerCount.setMaxWidth(Double.MAX_VALUE);
        playerCount.setAlignment(Pos.CENTER);

        playerBox.getChildren().addAll(playerCount, playerTitle, playerList);

        // Chat
        VBox chatBox = new VBox(5);
        Label chatTitle = new Label("Chat");
        TextArea chatArea = new TextArea();
        chatArea.setEditable(false);
        chatArea.setPrefHeight(150);

        for (String msg : chat.getChatlog()) {
            chatArea.appendText(msg + "\n");
        }

        TextField chatInput = new TextField();
        chatInput.setPromptText("Schreibe...");

        chatInput.setOnAction(e -> {
            String msg = chatInput.getText();
            if (!msg.isBlank()) {
                chat.sendMessage(msg);
                chatArea.appendText("[Du] " + msg + "\n");
                chatInput.clear();
            }
        });

        chatBox.getChildren().addAll(chatTitle, chatArea, chatInput);
        chatBox.setVgrow(chatArea, Priority.ALWAYS);

        infoArea.getChildren().addAll(playerBox, chatBox);
        infoArea.setHgrow(chatBox, Priority.ALWAYS);

        center.getChildren().addAll(roomName, infoArea);
        root.setCenter(center);


        VBox buttonBox = new VBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        Button editBtn = new Button("Bearbeiten");
        Button enterBtn = new Button("Spiel beitreten");
        Button leaveBtn = new Button("Spiel verlassen");
        Button startBtn = new Button("Spiel starten");

        buttonBox.getChildren().addAll(editBtn, enterBtn, leaveBtn, startBtn);
        root.setRight(buttonBox);

        Button backBtn = new Button("Zurück");
        backBtn.setOnAction(e -> cancel());

        editBtn.setOnAction(e -> edit());

        root.setBottom(backBtn);
        BorderPane.setAlignment(backBtn, Pos.CENTER);

        fxScene = new javafx.scene.Scene(root, 550, 400);
    }

    public javafx.scene.Scene getScene() {
        return fxScene;
    }

    public void edit() {
        Main.changeScene(Main.scenes[6]);
    }

    public void enter() {

    }

    public void leave() {

    }

    public void start() {

    }

    public void cancel() {
        Main.changeScene(Main.scenes[2]);
    }

    public void retrieveData() {

    }
}
