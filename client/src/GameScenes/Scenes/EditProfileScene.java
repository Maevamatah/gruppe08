package GameScenes.Scenes;

import GameScenes.Scene;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import mainapp.Main;

/**
 * This scene lets the user update their profile information-
 * their username or password.
 */

public class EditProfileScene implements Scene {
    private String name;
    private String password;
    private String passwordAgain;

    private javafx.scene.Scene fxScene;
    /**
     * Sets up the edit profile interface.
     * Includes input fields for name, password, and password confirmation,
     * save and cancel buttons.
     */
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
    /**
     * Returns the JavaFX scene so the application can display it.
     * @return the scene for this screen
     */
    public javafx.scene.Scene getFxScene() {
        return fxScene;
    }
    /**
     * If the passwords don’t match, shows an error.
     * Otherwise, navigates back to the lobby.
     */
    public void sendData() {
        if (!password.equals(passwordAgain)) {
            errorPopup("Passwörter stimmen nicht überein!");
            return;
        }

        Main.changeScene(Main.scenes[2]);
    }
    /**
     * Pops up an error message with the given text.
     * @param msg the error message to show
     */
    public void errorPopup(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.showAndWait();
    }
    /**
     * Cancels the profile edit and takes the user back to the lobby(scene 2 in main)
     */
    public void cancel() {
        Main.changeScene(Main.scenes[2]);
    }

    /**
     * Called when the scene is shown.
     * It refreshs fields or pull in current data
     */
    public void retrieveData() {
        //TODO
    }
}
