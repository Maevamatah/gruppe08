package GameScenes.Scenes;

import GameScenes.Chat;
import GameScenes.Scene;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import mainapp.Main;
import mainapp.NetworkManager;

public class RoomInfoScene implements Scene {
    private Chat chat;
    private javafx.scene.Scene fxScene;
    private String name;
    private NetworkManager networkManager;
    private ListView<String> playerList;
    private TextArea chatArea;
    private TextField roomNameField;

    public RoomInfoScene(String name) {
        this.chat = new Chat();
        this.name = name;
        this.networkManager = Main.networkManager;

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        Label title = new Label("Spielraum Info");
        title.setFont(new Font(18));
        BorderPane.setAlignment(title, Pos.CENTER);
        root.setTop(title);

        VBox center = new VBox(10);
        roomNameField = new TextField(name);  // Raumname dynamisch anzeigen
        roomNameField.setEditable(false);
        roomNameField.setFocusTraversable(false);

        HBox infoArea = new HBox(10);

        VBox playerBox = new VBox(5);
        Label playerTitle = new Label("Spieler");
        playerList = new ListView<>();

        Label playerCount = new Label("Spieler im Raum");
        playerCount.setMaxWidth(Double.MAX_VALUE);
        playerCount.setAlignment(Pos.CENTER);

        playerBox.getChildren().addAll(playerCount, playerTitle, playerList);

        VBox chatBox = new VBox(5);
        Label chatTitle = new Label("Chat");
        chatArea = new TextArea();
        chatArea.setEditable(false);
        chatArea.setPrefHeight(150);

        TextField chatInput = new TextField();
        chatInput.setPromptText("Schreibe...");

        chatInput.setOnAction(e -> {
            String msg = chatInput.getText();
            if (!msg.isBlank()) {
                networkManager.sendChatMessage(msg);
                chatInput.clear();
            }
        });

        chatBox.getChildren().addAll(chatTitle, chatArea, chatInput);
        chatBox.setVgrow(chatArea, Priority.ALWAYS);

        infoArea.getChildren().addAll(playerBox, chatBox);
        infoArea.setHgrow(chatBox, Priority.ALWAYS);

        center.getChildren().addAll(roomNameField, infoArea);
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
        enterBtn.setOnAction(e -> enter());
        leaveBtn.setOnAction(e -> leave());
        startBtn.setOnAction(e -> start());

        root.setBottom(backBtn);
        BorderPane.setAlignment(backBtn, Pos.CENTER);

        fxScene = new javafx.scene.Scene(root, 550, 400);
    }

    public javafx.scene.Scene getScene() {
        return fxScene;
    }

    public void edit() {
        Main.changeScene(Main.scenes[6]); // EditRoomScene
    }

    public void enter() {
        if (name != null) {
            networkManager.joinRoom(name);
        }
    }

    public void leave() {
        networkManager.leaveRoom();
    }

    public void start() {
        networkManager.startGame();
        Main.changeScene(Main.scenes[8]);
    }

    public void cancel() {
        Main.changeScene(Main.scenes[2]); // Lobby
    }

    public void retrieveData() {
        if (name != null && networkManager.isConnected()) {
            networkManager.getRoomDetails(name);
            networkManager.getChat();
        }
    }

    public void handleServerMessage(String message) {
        System.out.println("RoomInfoScene received message: " + message);
        Platform.runLater(() -> {
            String[] parts = NetworkManager.parseMessage(message);
            if (parts.length == 0) return;

            switch (parts[0]) {
                case "roomDetails":
                    updatePlayerList(parts);
                    break;
                case "chatlog":
                    updateChatFromServer(parts);
                    break;
                case "success":
                    if (parts.length > 1) {
                        switch (parts[1]) {
                            case "joinRoom":
                                break;
                            case "leaveRoom":
                                Main.changeScene(Main.scenes[2]);
                                break;
                            case "sendChat":
                                networkManager.getChat();
                                break;
                            case "deleteRoom":
                                Main.changeScene(Main.scenes[2]);
                                break;
                        }
                    }
                    break;
                case "error":
                    showError("Fehler: " + NetworkManager.getErrorType(message));
                    break;
            }
        });
    }

    private void updatePlayerList(String[] parts) {
        playerList.getItems().clear();
        for (int i = 1; i < parts.length; i++) {
            if (parts[i] != null && !parts[i].isBlank()) {
                playerList.getItems().add(parts[i]);
            }
        }
    }

    private void updateChatFromServer(String[] parts) {
        chatArea.clear();
        for (int i = 1; i < parts.length; i++) {
            chatArea.appendText(parts[i] + "\n");
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.showAndWait();
    }
}

