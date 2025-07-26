package GameScenes.Scenes;

import GameScenes.Chat;
import GameScenes.Scene;
import Player.Player;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import mainapp.Main;

import java.util.ArrayList;
import java.util.List;


/**
 * Scene shown after login where players can chat, browse rooms,
 * and navigate to other sections of the app.
 */
public class LobbyScene implements Scene {
    private Chat chat;
    private List<String> rooms;
    private List<Integer> roomPlayerAmount;
    private TableView<RoomEntry> roomTable;

    private javafx.scene.Scene fxScene;
    private TextArea chatArea;

    /**
     * Builds the entire lobby interface: chat, room list, and navigation buttons.
     */
    public LobbyScene(){
        this.chat = new Chat();
        this.rooms = new ArrayList<>();
        this.roomPlayerAmount = new ArrayList<>();

        //chat
        chatArea = new TextArea();
        chatArea.setEditable(false);
        chatArea.setWrapText(true);
        updateChatDisplay();

        TextField chatInput = new TextField();
        chatInput.setPromptText("Schreibe...");

        chatInput.setOnAction(e -> {
            String message = chatInput.getText().trim();
            if (!message.isEmpty()) {
                chat.sendMessage(message);
                updateChatDisplay();
                chatInput.clear();
            }
        });

        VBox chatBox = new VBox(new Text("Chat"), chatArea, chatInput);
        chatBox.setSpacing(5);

        //Tabelle links
        roomTable = new TableView<>();
        roomTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<RoomEntry, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(data -> data.getValue().nameProperty());

        TableColumn<RoomEntry, String> playersCol = new TableColumn<>("Spieleranzahl");
        playersCol.setCellValueFactory(data -> data.getValue().playerCountProperty());

        roomTable.getColumns().addAll(nameCol, playersCol);

        //test data
        roomTable.getItems().add(new RoomEntry("Elly's Spielraum", "2 / 3"));

        VBox leftBox = new VBox(new Text("Spielräume"), roomTable);
        leftBox.setSpacing(5);

        HBox mainContent = new HBox(20, leftBox, chatBox);
        mainContent.setPadding(new Insets(10));
        mainContent.setHgrow(chatBox, Priority.ALWAYS);

        //Buttons
        Button btnCreateRoom = new Button("Raum erstellen");
        Button btnRoomInfo = new Button("Raum Details");
        Button btnPlayerList = new Button("Spielerliste");
        Button btnLeaderboard = new Button("Bestenliste");
        Button btnEditProfile = new Button("Profil bearbeiten");
        Button btnLogout = new Button("Abmelden");
        Button btnJoinGame = new Button("Spiel beitreten");

        btnLogout.setOnAction(e -> logout());
        btnCreateRoom.setOnAction(e -> createRoom());
        btnEditProfile.setOnAction(e -> editProfile());
        btnLeaderboard.setOnAction(e -> leaderboard());
        btnRoomInfo.setOnAction(e -> openRoomDetails());
        btnJoinGame.setOnAction(e -> joinGame());

        GridPane buttonGrid = new GridPane();
        buttonGrid.setHgap(10);
        buttonGrid.setVgap(10);
        buttonGrid.setAlignment(Pos.CENTER);
        buttonGrid.addRow(0, btnCreateRoom, btnPlayerList, btnEditProfile);
        buttonGrid.addRow(1, btnRoomInfo, btnLeaderboard, btnLogout);
        buttonGrid.addRow(2, btnJoinGame);

        VBox root = new VBox(mainContent, buttonGrid);
        root.setSpacing(15);
        root.setPadding(new Insets(15));

        fxScene = new javafx.scene.Scene(root, 600, 400);
    }

    //helper function chat
    private void updateChatDisplay() {
        StringBuilder sb = new StringBuilder();
        for (String message : chat.getChatlog()) {
            sb.append(message).append("\n");
        }
        chatArea.setText(sb.toString());
    }

    /**
     * Helper class representing a room entry in the table.
     */
    //helper function Räume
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

    private void openRoomDetails() {
        RoomEntry selected = roomTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            String name = selected.nameProperty().get();
            RoomInfoScene roomInfo = new RoomInfoScene(name);
            Main.changeScene(roomInfo);
        }
    }

    /**
     * the JavaFX scene for lobby interface.
     */

    public javafx.scene.Scene getFxScene() {
        return fxScene;
    }

    public void logout(){
        Main.changeScene(Main.scenes[0]);
    }

    public void editProfile(){
        Main.changeScene(Main.scenes[3]);
    }

    public void playerList(){

    }

    public void leaderboard(){
        Main.changeScene(Main.scenes[7]);
    }

    public void createRoom(){
        Main.changeScene(Main.scenes[4]);
    }

    public void roomInfo(){

    }

    public void retrieveData() {

    }
    public void joinGame() {
        Main.changeScene(Main.scenes[8]);
    }

}
