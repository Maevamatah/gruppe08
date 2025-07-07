package GameScenes.Scenes;

import GameScenes.Scene;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import mainapp.Main;
/**
 * Scene for registering a new user.
 * Collects username and password input, checks validity, and allows cancellation or submission.
 */
public class RegisterScene implements Scene {

    private String name;
    private String password;
    private String passwordAgain;

    private javafx.scene.Scene fxScene;

    /**
     * Sets up the registration form.
     * Includes fields for username, password (entered twice), and two action buttons:
     * "Register" to submit and "Cancel" to return to the login screen.
     */
    public RegisterScene() {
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

        Button registerButton = new Button("Registrieren");
        Button cancelButton = new Button("Abbrechen");

        // UI-Layout
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));
        layout.getChildren().addAll(
                nameLabel, nameField,
                passwordLabel, passwordField,
                passwordAgainLabel, passwordAgainField,
                registerButton, cancelButton
        );

        fxScene = new javafx.scene.Scene(layout, 300, 300);

        registerButton.setOnAction(e -> {
            name = nameField.getText();
            password = passwordField.getText();
            passwordAgain = passwordAgainField.getText();
            register();
        });

        cancelButton.setOnAction(e -> cancel());
    }
    /**
     * Provides access to the JavaFX scene so it can be displayed.
     * @return the scene representing the registration screen
     */
    public javafx.scene.Scene getFxScene() {
        return fxScene;
    }

    /**
     * Validates the registration form.
     * Checks that both entered passwords match. If they don’t, shows an error.
     * If everything is valid, proceeds with registration and returns to the login screen.
     */
    public void register() {
        if (!password.equals(passwordAgain)) {
            errorPopup("Passwörter stimmen nicht überein!");
            return;
        }

        System.out.println("Registrierung mit Benutzername: " + name);
        // TODO: Registrierung absenden

        // zurück zur LoginScene
        Main.changeScene(Main.scenes[0]); // back to login
    }
    /**
     * Displays an error popup with a message.
     * @param msg the message to show
     */
    public void errorPopup(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.showAndWait();
    }

    /**
     * Cancels the registration and returns to the login screen.
     */
    public void cancel() {
        Main.changeScene(Main.scenes[0]); // Zurück zur LoginScene
    }


    /**
     * Called when the scene is activated. Can be used to reset form or load data.
     * Currently not used.
     */
    @Override
    public void retrieveData() {
        // Optional
    }
}

