package GameScenes.Scenes;

import GameScenes.Scene;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import mainapp.Main;

/**
 * Scene that allows the user to log into the application.
 * It includes username and password fields, and buttons for Login and Registration.
 */
public class LoginScene implements Scene {

    private String name;
    private String password;

    private final javafx.scene.Scene fxScene;

    /**
     * Constructs the login screen with input fields and buttons.
     * Sets up action handlers for login and switching to registration.
     */
    public LoginScene() {
        this.name = "";
        this.password = "";

        // UI
        Label nameLabel = new Label("Benutzername:");
        TextField nameField = new TextField();

        Label passwordLabel = new Label("Passwort:");
        PasswordField passwordField = new PasswordField();

        Button loginButton = new Button("Login");
        Button registerButton = new Button("Registrieren");

        // UI-Layout
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));
        layout.getChildren().addAll(
                nameLabel, nameField,
                passwordLabel, passwordField,
                loginButton, registerButton
        );

        fxScene = new javafx.scene.Scene(layout, 300, 250);

        // Login-Logik
        loginButton.setOnAction(e -> {
            name = nameField.getText();
            password = passwordField.getText();
            login();
        });

        // wechsel zu register
        registerButton.setOnAction(e -> register());
    }

    /**
     * Returns the JavaFX scene to display this login interface.
     * @return the login scene
     */
    public javafx.scene.Scene getFxScene() {
        return fxScene;
    }

    /**
     * Checks login credentials.
     * Currently hardcoded for testing purposes (admin/1234).
     * If login is successful, navigates to the lobby scene.
     * Otherwise, shows an error popup.
     */
    public void login() {
        // login-test
        System.out.println("Login mit Benutzername: " + name + ", Passwort: " + password);
        if (name.equals("admin") && password.equals("1234")) {
            Main.changeScene(Main.scenes[2]);
        } else  {
            System.out.println("Login nicht erfolgreich!");
            errorPopup("Falsches Passwort oder nicht existierender Benutzer.");
        }
    }

    /**
     * Switches to the registration scene.
     */
    public void register() {
        Main.changeScene(Main.scenes[1]);
    }

    /**
     * Displays an error message popup.
     * @param msg the message to show
     */
    public void errorPopup(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.showAndWait();
    }

    /**
     * Called when this scene becomes active.
     * Reserved for future use (e.g., resetting input fields).
     */
    @Override
    public void retrieveData() {
        // TODO
    }
}


