package GameScenes.Scenes;

import GameScenes.Chat;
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
import javafx.scene.text.Text;
import mainapp.Main;
import mainapp.NetworkManager;

import java.util.ArrayList;
import java.util.List;

public class LobbyScene implements Scene {
    private Chat chat;
    private TableView<RoomEntry> roomTable;
    private NetworkManager networkManager;
    private javafx.scene.Scene fxScene;
    private TextArea chatArea;
    private ObservableList<RoomEntry> roomEntries = FXCollections.observableArrayList();

    public LobbyScene() {
        this.chat = new Chat();
        this.networkManager = Main.networkManager;

        // Chat setup with improved styling
        chatArea = new TextArea();
        chatArea.setEditable(false);
        chatArea.setWrapText(true);
        chatArea.setPrefHeight(200);
        chatArea.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 12px; -fx-background-color: #f8f9fa; -fx-border-color: #dee2e6;");

        TextField chatInput = new TextField();
        chatInput.setPromptText("Type your message...");
        chatInput.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 12px; -fx-background-color: white; -fx-border-color: #dee2e6; -fx-border-radius: 3px;");
        chatInput.setOnAction(e -> {
            String message = chatInput.getText().trim();
            if (!message.isEmpty()) {
                chat.sendMessage(message);
                networkManager.sendChatMessage(message);
                updateChatDisplay();
                chatInput.clear();
            }
        });

        Text chatTitle = new Text("Chat");
        chatTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        chatTitle.setStyle("-fx-fill: #495057;");

        VBox chatBox = new VBox(8, chatTitle, chatArea, chatInput);
        chatBox.setPadding(new Insets(15));
        chatBox.setStyle("-fx-background-color: white; -fx-border-color: #dee2e6; -fx-border-radius: 5px;");

        // Room table setup with improved styling
        roomTable = new TableView<>();
        roomTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        roomTable.setItems(roomEntries);
        roomTable.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 12px; -fx-background-color: white; -fx-border-color: #dee2e6;");

        TableColumn<RoomEntry, String> nameCol = new TableColumn<>("Raumname");
        nameCol.setCellValueFactory(data -> data.getValue().nameProperty());
        nameCol.setStyle("-fx-font-weight: bold;");

        TableColumn<RoomEntry, String> playersCol = new TableColumn<>("Spieler");
        playersCol.setCellValueFactory(data -> data.getValue().playerCountProperty());

        roomTable.getColumns().addAll(nameCol, playersCol);

        // Set selection model
        roomTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        Text roomsTitle = new Text("Verfügbare Räume");
        roomsTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        roomsTitle.setStyle("-fx-fill: #495057;");

        VBox leftBox = new VBox(8, roomsTitle, roomTable);
        leftBox.setPadding(new Insets(15));
        leftBox.setStyle("-fx-background-color: white; -fx-border-color: #dee2e6; -fx-border-radius: 5px;");

        HBox mainContent = new HBox(20, leftBox, chatBox);
        mainContent.setPadding(new Insets(20));
        mainContent.setHgrow(chatBox, Priority.ALWAYS);

        // Buttons with improved styling
        Button btnCreateRoom = new Button("Raum erstellen");
        Button btnRoomInfo = new Button("Raum Details");
        Button btnPlayerList = new Button("Spielerliste");
        Button btnLeaderboard = new Button("Bestenliste");
        Button btnEditProfile = new Button("Profil bearbeiten");
        Button btnLogout = new Button("Abmelden");
        Button btnJoinGame = new Button("Spiel beitreten");


        // Apply consistent button styling
        String buttonStyle = "-fx-font-family: 'Segoe UI'; -fx-font-size: 12px; -fx-font-weight: bold; " +
                           "-fx-background-color: #007bff; -fx-text-fill: white; -fx-border-radius: 5px; " +
                           "-fx-background-radius: 5px; -fx-padding: 8px 16px; -fx-cursor: hand;";
        
        String logoutButtonStyle = "-fx-font-family: 'Segoe UI'; -fx-font-size: 12px; -fx-font-weight: bold; " +
                                 "-fx-background-color: #dc3545; -fx-text-fill: white; -fx-border-radius: 5px; " +
                                 "-fx-background-radius: 5px; -fx-padding: 8px 16px; -fx-cursor: hand;";

        btnCreateRoom.setStyle(buttonStyle);
        btnRoomInfo.setStyle(buttonStyle);
        btnPlayerList.setStyle(buttonStyle);
        btnLeaderboard.setStyle(buttonStyle);
        btnEditProfile.setStyle(buttonStyle);
        btnLogout.setStyle(logoutButtonStyle);
        btnJoinGame.setStyle(buttonStyle);

        // Add hover effects
        btnCreateRoom.setOnMouseEntered(e -> btnCreateRoom.setStyle(buttonStyle + "-fx-background-color: #0056b3;"));
        btnCreateRoom.setOnMouseExited(e -> btnCreateRoom.setStyle(buttonStyle));
        btnRoomInfo.setOnMouseEntered(e -> btnCreateRoom.setStyle(buttonStyle + "-fx-background-color: #0056b3;"));
        btnRoomInfo.setOnMouseExited(e -> btnCreateRoom.setStyle(buttonStyle));
        btnPlayerList.setOnMouseEntered(e -> btnCreateRoom.setStyle(buttonStyle + "-fx-background-color: #0056b3;"));
        btnPlayerList.setOnMouseExited(e -> btnCreateRoom.setStyle(buttonStyle));
        btnLeaderboard.setOnMouseEntered(e -> btnLeaderboard.setStyle(buttonStyle + "-fx-background-color: #0056b3;"));
        btnLeaderboard.setOnMouseExited(e -> btnLeaderboard.setStyle(buttonStyle));
        btnEditProfile.setOnMouseEntered(e -> btnEditProfile.setStyle(buttonStyle + "-fx-background-color: #0056b3;"));
        btnEditProfile.setOnMouseExited(e -> btnEditProfile.setStyle(buttonStyle));
        btnLogout.setOnMouseEntered(e -> btnLogout.setStyle(logoutButtonStyle + "-fx-background-color: #c82333;"));
        btnLogout.setOnMouseExited(e -> btnLogout.setStyle(logoutButtonStyle));
        btnJoinGame.setOnMouseEntered(e -> btnJoinGame.setStyle(buttonStyle + "-fx-background-color: #0056b3;"));
        btnJoinGame.setOnMouseExited(e -> btnJoinGame.setStyle(buttonStyle));

        btnLogout.setOnAction(e -> logout());
        btnCreateRoom.setOnAction(e -> createRoom());
        btnJoinGame.setOnAction(e -> joinGame());
        btnLeaderboard.setOnAction(e -> openLeaderboard());
        btnEditProfile.setOnAction(e -> openEditProfile());
        btnRoomInfo.setOnAction(e -> openRoomDetails());
        btnPlayerList.setOnAction(e -> playerList());

        GridPane buttonGrid = new GridPane();
        buttonGrid.setHgap(10);
        buttonGrid.setVgap(10);
        buttonGrid.setAlignment(Pos.CENTER);
        buttonGrid.addRow(0, btnCreateRoom, btnPlayerList, btnEditProfile);
        buttonGrid.addRow(1, btnRoomInfo, btnLeaderboard, btnLogout);

        VBox root = new VBox(mainContent, buttonGrid);
        root.setSpacing(20);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f8f9fa;");

        fxScene = new javafx.scene.Scene(root, 900, 600);

        // Request initial data
        retrieveData();
    }

    private void updateChatDisplay() {
        StringBuilder sb = new StringBuilder();
        for (String message : chat.getChatlog()) {
            sb.append(message).append("\n");
        }
        chatArea.setText(sb.toString());
        chatArea.setScrollTop(Double.MAX_VALUE);
    }

    public static class RoomEntry {
        private final javafx.beans.property.SimpleStringProperty name;
        private final javafx.beans.property.SimpleStringProperty playerCount;

        public RoomEntry(String name, String playerCount) {
            this.name = new javafx.beans.property.SimpleStringProperty(name);
            this.playerCount = new javafx.beans.property.SimpleStringProperty(playerCount);
        }

        public javafx.beans.property.StringProperty nameProperty() {
            return name;
        }

        public javafx.beans.property.StringProperty playerCountProperty() {
            return playerCount;
        }
    }

    public void handleServerMessage(String message) {
        Platform.runLater(() -> {
            String[] parts = NetworkManager.parseMessage(message);
            if (parts.length > 0) {
                switch (parts[0]) {
                    case "roomsList":
                        updateRoomList(parts);
                        break;
                    case "chatlog":
                        updateChatFromServer(parts);
                        break;
                    case "success":
                        if (parts.length > 1 && parts[1].equals("joinRoom")) {
                            Main.changeScene(Main.scenes[8]); // CosmicEidexGameScene
                            ((CosmicEidexGameScene) Main.scenes[8]).retrieveData();
                        }
                        break;
                    case "error":
                        if (parts.length > 1 && parts[1].equals("alreadyJoined")) {
                            // Force leave current room and retry join
                            System.out.println("Already in a room, attempting to leave first");
                            networkManager.leaveRoom();
                        } else {
                            showError("Error: " + (parts.length > 1 ? parts[1] : "Unknown error"));
                        }
                        break;
                }
            }
        });
    }

    private void updateRoomList(String[] parts) {
        roomEntries.clear();
        for (int i = 1; i < parts.length; i += 2) {
            if (i + 1 < parts.length) {
                roomEntries.add(new RoomEntry(parts[i], parts[i+1] + "/3"));
            }
        }
    }

    private void updateChatFromServer(String[] parts) {
        chat.getChatlog().clear();
        for (int i = 1; i < parts.length; i++) {
            if (!parts[i].isEmpty()) {
                chat.getChatlog().add(parts[i]);
            }
        }
        updateChatDisplay();
    }

    private void loadRoomsFromServer() {
        networkManager.getRooms();
        networkManager.getChat();
    }

    public javafx.scene.Scene getFxScene() {
        return fxScene;
    }

    public void logout() {
        networkManager.logout();
        Main.changeScene(Main.scenes[0]); // LoginScene
    }

    public void createRoom() {
        Main.changeScene(Main.scenes[4]); // CreateRoomScene
    }

    public void openLeaderboard() {
        Main.changeScene(Main.scenes[7]); // LeaderboardScene
        ((LeaderboardScene) Main.scenes[7]).retrieveData();
    }

    public void openEditProfile() {
        Main.changeScene(Main.scenes[3]); // EditProfileScene
        ((EditProfileScene) Main.scenes[3]).retrieveData();
    }

    public void joinGame() {
        RoomEntry selected = roomTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            String roomName = selected.nameProperty().get();

            // First leave any current room
            networkManager.leaveRoom();

            // Then join new room after a small delay to ensure leave completes
            new Thread(() -> {
                try {
                    Thread.sleep(100); // Small delay
                    Platform.runLater(() -> {
                        networkManager.joinRoom(roomName);
                        System.out.println("Attempting to join room: " + roomName);
                    });
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        } else {
            showError("Bitte wählen Sie einen Raum zum Beitreten aus");
        }
    }

    private void openRoomDetails() {
        RoomEntry selected = roomTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            String name = selected.nameProperty().get();
            RoomInfoScene roomInfo = new RoomInfoScene(name);
            Main.changeScene(roomInfo);
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.showAndWait();
    }

    public void playerList(){
        GameScenes.Scenes.PlayerListScene scene = (GameScenes.Scenes.PlayerListScene) Main.scenes[9];
        scene.retrieveData();
        Main.changeScene(scene);
    }

    @Override
    public void retrieveData() {
        loadRoomsFromServer();
    }
}