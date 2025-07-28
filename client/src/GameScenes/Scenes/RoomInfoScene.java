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
/**
 * This scene shows detailed information about a game room
 * Players can view the room name, see who is inside, chat,
 * and interact with room options like editing or starting the game.
 */
public class RoomInfoScene implements Scene {
    private Chat chat;
    private String[] players;
    private javafx.scene.Scene fxScene;
    private String name;
    private NetworkManager networkManager;
    private ListView<String> playerList;
    private TextArea chatArea;
    /**
     * Sets up the UI to show room name, player list, chat, and action buttons.
     * Some test data is used here temporarily to simulate real players.
     *
     * @param name The name of the room to display
     */
    public RoomInfoScene(String name) {
        this.chat = new Chat();
        this.players = new String[]{"Elly", "Bot Nr. 1", null}; //test data
        this.networkManager = Main.networkManager;
        this.name = name;

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // Room title
        Label title = new Label("Spielraum Info");
        title.setFont(new Font(18));
        BorderPane.setAlignment(title, Pos.CENTER);
        root.setTop(title);

        // Room and player info
        VBox center = new VBox(10);

        TextField roomName = new TextField(name); //test
        roomName.setEditable(false);

        HBox infoArea = new HBox(10);

        // Chat area

        VBox playerBox = new VBox(5);
        Label playerTitle = new Label("Spieler");
        playerList = new ListView<>();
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
        chatArea = new TextArea();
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
                networkManager.sendChatMessage(msg);
                chatInput.clear();
            }
        });

        chatBox.getChildren().addAll(chatTitle, chatArea, chatInput);
        chatBox.setVgrow(chatArea, Priority.ALWAYS);

        infoArea.getChildren().addAll(playerBox, chatBox);
        infoArea.setHgrow(chatBox, Priority.ALWAYS);

        center.getChildren().addAll(roomName, infoArea);
        root.setCenter(center);

        // Buttons for room actions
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


    /**
     * Returns the JavaFX scene for rendering this view.
     * @return the JavaFX Scene
     */
    public javafx.scene.Scene getScene() {
        return fxScene;
    }



    /**
     * Called when the "Bearbeiten" (Edit) button is clicked.
     * Switches to the EditRoomScene.
     */
    public void edit() {
        Main.changeScene(Main.scenes[6]);
    }
    /**
     * Triggered when the user wants to enter the room.
     */
    public void enter() {
        if (name != null) {
            networkManager.joinRoom(name);
        }
    }

    /**
     * Triggered when the user wants to leave the room.
     */
    public void leave() {
        networkManager.leaveRoom();
    }
    /**
     * Triggered when the user wants to start the game.
     */
    public void start() {
        networkManager.startGame();
        Main.changeScene(Main.scenes[8]); // Go to game scene
    }

    /**
     * Goes back to the lobby scene.
     */
    public void cancel() {
        Main.changeScene(Main.scenes[2]);
    }
    /**
     * Updates the room info from the server.
     */
    public void retrieveData() {
        if (name != null && networkManager.isConnected()) {
            networkManager.getChat();
        }
    }

    public void handleServerMessage(String message) {
        System.out.println("RoomInfoScene received message: " + message);

        Platform.runLater(() -> {
            String[] parts = NetworkManager.parseMessage(message);

            if (parts.length > 0) {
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
                                    // Successfully joined room
                                    break;
                                case "leaveRoom":
                                    // Successfully left room, go back to lobby
                                    Main.changeScene(Main.scenes[2]);
                                    break;
                                case "sendChat":
                                    // Chat message sent successfully, refresh chat
                                    networkManager.getChat();
                                    break;
                            }
                        }
                        break;
                    case "error":
                        String errorType = NetworkManager.getErrorType(message);
                        showError("Error: " + errorType);
                        break;
                }
            }
        });
    }

    private void updatePlayerList(String[] parts) {
        playerList.getItems().clear();
        for (int i = 1; i < parts.length; i++) {
            if (parts[i] != null && !parts[i].isEmpty()) {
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
