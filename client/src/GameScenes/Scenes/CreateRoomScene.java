package GameScenes.Scenes;

import GameScenes.Scene;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import mainapp.Main;
/**
 * UI scene that allows the user to create a new game room with optional bots and difficulty settings.
 */
public class CreateRoomScene implements Scene {
    private String name;
    private boolean botNr1;
    private boolean botNr2;
    private int botNr1Difficulty;
    private int botNr2Difficulty;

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
     * Placeholder method for actually creating the game room.
     */
    public void create(){
        // TODO
    }
    /**
     * Returnsto the lobby scene without saving changes.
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

