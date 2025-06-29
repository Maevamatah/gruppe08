package GameScenes.Scenes;

import GameScenes.Scene;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import mainapp.Main;

public class EditProfileScene implements Scene {
    private String name;
    private String password;
    private String passwordAgain;

    private javafx.scene.Scene fxScene;

    public EditProfileScene() {
        this.name = "";
        this.password = "";
        this.passwordAgain = "";

        // UI
        Label nameLabel = new Label("Benutzername:");
        TextField nameField = new TextField();

        Label passwordLabel = new Label("Passwort:");
        PasswordField passwordField = new PasswordField();

        Label passwordAgainLabel = new Label("Passwort wiederholen:");
        PasswordField passwordAgainField = new PasswordField();

        Button saveButton = new Button("Speichern");
        Button cancelButton = new Button("Abbrechen");

        // UI-Layout
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));
        layout.getChildren().addAll(
                nameLabel, nameField,
                passwordLabel, passwordField,
                passwordAgainLabel, passwordAgainField,
                saveButton, cancelButton
        );

        fxScene = new javafx.scene.Scene(layout, 300, 300);

        saveButton.setOnAction(e -> sendData());
        cancelButton.setOnAction(e -> cancel());
    }

    public javafx.scene.Scene getFxScene() {
        return fxScene;
    }

    public void sendData() {
        if (!password.equals(passwordAgain)) {
            errorPopup("Passwörter stimmen nicht überein!");
            return;
        }

        Main.changeScene(Main.scenes[2]);
    }

    public void errorPopup(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.showAndWait();
    }

    public void cancel() {
        Main.changeScene(Main.scenes[2]);
    }

    public void retrieveData() {
        //TODO
    }
}
