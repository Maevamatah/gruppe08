package GameScenes.Scenes;

import GameScenes.Scene;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import mainapp.Main;
import mainapp.NetworkManager;
/**
 * UI scene that allows the user to create a new game room with optional bots and difficulty settings.
 */
public class CreateRoomScene implements Scene {
    private String name;
    private boolean botNr1;
    private boolean botNr2;
    private int botNr1Difficulty;
    private int botNr2Difficulty;
    private NetworkManager networkManager;

    private javafx.scene.Scene fxScene;
    /**
     * Constructs the CreateRoomScene with all GUI components initialized
     * set up text fields, checkboxes, combo boxes, and buttons
     * wires botton actions to capture user input and change acenes
     */
    public CreateRoomScene(){
        this.name = "";
        this.botNr1 = false;
        this.botNr2 = false;
        this.botNr1Difficulty = 0;
        this.botNr2Difficulty = 0;
        this.networkManager = Main.networkManager;

        VBox root = new VBox(10);
        root.setPadding(new Insets(20));

        Label title = new Label("Spielraum erstellen");
        title.setFont(new Font(18));

        TextField roomNameField = new TextField();
        roomNameField.setPromptText("Spielraum Name");

        CheckBox bot1Check = new CheckBox("Bot Nr. 1");
        CheckBox bot2Check = new CheckBox("Bot Nr. 2");

        ComboBox<String> bot1Diff = new ComboBox<>();
        bot1Diff.getItems().addAll("Einfach", "Mittel", "Schwer");
        bot1Diff.setPromptText("Schwierigkeitsstufe");

        ComboBox<String> bot2Diff = new ComboBox<>();
        bot2Diff.getItems().addAll("Einfach", "Mittel", "Schwer");
        bot2Diff.setPromptText("Schwierigkeitsstufe");

        HBox botsRow = new HBox(10, bot1Check, bot1Diff, bot2Check, bot2Diff);
        botsRow.setPadding(new Insets(10, 0, 10, 0));

        Button cancelButton = new Button("Abbrechen");
        Button createButton = new Button("Erstellen");

        HBox buttonRow = new HBox(20, cancelButton, createButton);
        buttonRow.setPadding(new Insets(10));
        buttonRow.setSpacing(60);

        root.getChildren().addAll(title, roomNameField, botsRow, buttonRow);
        fxScene = new javafx.scene.Scene(root, 400, 300);

        // Actions
        cancelButton.setOnAction(e -> cancel());

        createButton.setOnAction(e -> {
            this.name = roomNameField.getText();
            this.botNr1 = bot1Check.isSelected();
            this.botNr2 = bot2Check.isSelected();
            this.botNr1Difficulty = bot1Diff.getSelectionModel().getSelectedIndex();
            this.botNr2Difficulty = bot2Diff.getSelectionModel().getSelectedIndex();

            create();
        });
    }
    /**
     * Returns the JavaFX scene object used to render this screen.
     * @return the JavaFX Scene object
     */
    public javafx.scene.Scene getFxScene() {
        return fxScene;
    }
    /**
     * Creates the game room by sending request to server.
     */
    public void create(){
        if (name == null || name.trim().isEmpty()) {
            showError("Please enter a room name.");
            return;
        }

        // Build the create room request with bot information
        StringBuilder request = new StringBuilder("createRoom;");
        request.append(networkManager.getCookie()).append(";");
        request.append(name.trim());
        
        // Add bot information
        request.append(";").append(botNr1);
        if (botNr1) {
            request.append(";").append(botNr1Difficulty);
        }
        request.append(";").append(botNr2);
        if (botNr2) {
            request.append(";").append(botNr2Difficulty);
        }

        // Send create room request to server
        networkManager.sendMessage(request.toString());
    }
    /**
     * Handles the response message from the server regarding the room creation.
     * On success, switches to the lobby scene and refreshes its data.
     * On failure, shows an error alert.
     *
     * @param message sent by the server.
     */
    public void handleServerMessage(String message) {
        System.out.println("CreateRoomScene received message: " + message);

        Platform.runLater(() -> {
            if (NetworkManager.isSuccess(message)) {
                String[] parts = NetworkManager.parseMessage(message);
                if (parts.length > 1 && parts[1].equals("createRoom")) {
                    // Room created successfully, go back to lobby
                    Main.changeScene(Main.scenes[2]);
                    ((LobbyScene) Main.scenes[2]).retrieveData(); // Force refresh

                }
            } else if (NetworkManager.isError(message)) {
                String errorType = NetworkManager.getErrorType(message);
                String errorMessage = "Failed to create room: " + errorType;
                showError(errorMessage);
            }
        });
    }

    /**
     * Displays an error message popup.
     * @param message the message to show
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.showAndWait();
    }
    /**
     * Returns to the lobby scene without saving changes.
     */
    public void cancel(){
        Main.changeScene(Main.scenes[2]);
    }

    /**
     * Called when this scene becomes active to refresh any displayed data.
     */
    @Override
    public void retrieveData() {}
}

