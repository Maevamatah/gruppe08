package GameScenes.Scenes;

import GameScenes.Scene;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import mainapp.Main;

public class LoginScene implements Scene {

    private String name;
    private String password;

    private final javafx.scene.Scene fxScene;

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

    public javafx.scene.Scene getFxScene() {
        return fxScene;
    }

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

    public void register() {
        Main.changeScene(Main.scenes[1]);
    }

    public void errorPopup(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.showAndWait();
    }

    @Override
    public void retrieveData() {
        // TODO
    }
}


