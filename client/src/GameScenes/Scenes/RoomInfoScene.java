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
 * Scene displaying information about a specific game room.
 * Shows player list, room name, chat interface, and provides options to join, leave, edit or start the game.
 */
public class RoomInfoScene implements Scene {
    private Chat chat;

    /** JavaFX scene instance. */
    private javafx.scene.Scene fxScene;

    /** Name of the room being displayed. */
    private String name;

    /** Network manager for server communication. */
    private NetworkManager networkManager;

    /** GUI component listing current room players. */
    private ListView<String> playerList;

    /** Chat display area. */
    private TextArea chatArea;

    /** TextField displaying the room name. */
    private TextField roomNameField;

    /**
     * Sets up the UI to show room name, player list, chat, and action buttons.
     * Some test data is used here temporarily to simulate real players.
     *
     * @param name The name of the room to display
     */
    public RoomInfoScene(String name) {
        this.chat = new Chat();
        this.name = name;
        this.networkManager = Main.networkManager;

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // Room title
        Label title = new Label("Spielraum Info");
        title.setFont(new Font(18));
        BorderPane.setAlignment(title, Pos.CENTER);
        root.setTop(title);

        // Room and player info
        VBox center = new VBox(10);
        roomNameField = new TextField(name);  // Raumname dynamisch anzeigen
        roomNameField.setEditable(false);
        roomNameField.setFocusTraversable(false);

        HBox infoArea = new HBox(10);

        // Chat area
        VBox playerBox = new VBox(5);
        Label playerTitle = new Label("Spieler");
        playerList = new ListView<>();

        Label playerCount = new Label("Spieler im Raum");
        playerCount.setMaxWidth(Double.MAX_VALUE);
        playerCount.setAlignment(Pos.CENTER);

        playerBox.getChildren().addAll(playerCount, playerTitle, playerList);

        // Chat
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
        Main.openEditRoomScene(name);
    }

    /**
     * Sends request to server to join the current room.
     */
    public void enter() {
        if (name != null) {
            networkManager.joinRoom(name);
        }
    }

    /**
     * Sends request to server to leave the current room.
     */
    public void leave() {
        networkManager.leaveRoom();
    }

    /**
    * Sends request to start the game and transitions to game scene.
    */
    public void start() {
        networkManager.startGame();
        Main.changeScene(Main.scenes[8]); // Go to game scene
    }

    /**
     * Returns to the lobby scene without making any changes.
     */
    public void cancel() {
        Main.changeScene(Main.scenes[2]); // Lobby
    }

    /**
     * Called when this scene becomes active. Fetches updated room and chat data.
     */
    public void retrieveData() {
        if (name != null && networkManager.isConnected()) {
            networkManager.getRoomDetails(name);
            networkManager.getChat();
        }
    }

    /**
     * Handles incoming server messages and updates room info or chat accordingly.
     * @param message the message from the server.
     */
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

    /**
     * Updates the player list in the room from a server message.
     * @param parts message parts from server
     */
    private void updatePlayerList(String[] parts) {
        playerList.getItems().clear();
        for (int i = 1; i < parts.length; i++) {
            if (parts[i] != null && !parts[i].isBlank()) {
                playerList.getItems().add(parts[i]);
            }
        }
    }

    /**
     * Updates the chat area from chat log data received from the server.
     * @param parts chatlog message parts
     */
    private void updateChatFromServer(String[] parts) {
        chatArea.clear();
        for (int i = 1; i < parts.length; i++) {
            chatArea.appendText(parts[i] + "\n");
        }
    }

    /**
     * Generates error pop up.
     * @param message displayed text on pop up.
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.showAndWait();
    }
}

