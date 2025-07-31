package GameScenes.Scenes;

import GameScenes.Scene;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import mainapp.Main;
import mainapp.NetworkManager;

/**
 * Scene for registering a new user.
 * Collects username and password input, checks validity, and allows cancellation or submission.
 */
public class RegisterScene implements Scene {

    private String name;
    private String password;
    private String passwordAgain;
    private NetworkManager networkManager;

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
        this.networkManager = Main.networkManager;

        // Main container with improved styling
        VBox mainContainer = new VBox(25);
        mainContainer.setPadding(new Insets(40));
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.setStyle("-fx-background-color: #f8f9fa;");

        // Title
        Label titleLabel = new Label("📝 Konto erstellen");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        titleLabel.setStyle("-fx-text-fill: #495057; -fx-padding: 0 0 10 0;");

        // Form container with card-like styling
        VBox formContainer = new VBox(20);
        formContainer.setPadding(new Insets(35));
        formContainer.setAlignment(Pos.CENTER);
        formContainer.setStyle("-fx-background-color: white; -fx-border-color: #dee2e6; " +
                             "-fx-border-radius: 12px; -fx-background-radius: 12px; " +
                             "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 15, 0, 0, 3);");

        // Input fields with improved styling
        Label nameLabel = new Label("Benutzername:");
        nameLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        nameLabel.setStyle("-fx-text-fill: #495057;");
        
        TextField nameField = new TextField();
        nameField.setPromptText("Wählen Sie einen Benutzernamen");
        nameField.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 14px; " +
                          "-fx-background-color: white; -fx-border-color: #ced4da; " +
                          "-fx-border-radius: 6px; -fx-background-radius: 6px; " +
                          "-fx-padding: 12px; -fx-pref-width: 280px;");

        Label passwordLabel = new Label("Passwort:");
        passwordLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        passwordLabel.setStyle("-fx-text-fill: #495057;");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Wählen Sie ein Passwort");
        passwordField.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 14px; " +
                              "-fx-background-color: white; -fx-border-color: #ced4da; " +
                              "-fx-border-radius: 6px; -fx-background-radius: 6px; " +
                              "-fx-padding: 12px; -fx-pref-width: 280px;");

        Label passwordAgainLabel = new Label("Passwort bestätigen:");
        passwordAgainLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        passwordAgainLabel.setStyle("-fx-text-fill: #495057;");

        PasswordField passwordAgainField = new PasswordField();
        passwordAgainField.setPromptText("Bestätigen Sie Ihr Passwort");
        passwordAgainField.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 14px; " +
                                   "-fx-background-color: white; -fx-border-color: #ced4da; " +
                                   "-fx-border-radius: 6px; -fx-background-radius: 6px; " +
                                   "-fx-padding: 12px; -fx-pref-width: 280px;");

        // Buttons with improved styling
        Button registerButton = new Button("✅ Registrieren");
        Button cancelButton = new Button("❌ Abbrechen");

        String registerButtonStyle = "-fx-font-family: 'Segoe UI'; -fx-font-size: 14px; -fx-font-weight: bold; " +
                                    "-fx-background-color: #28a745; -fx-text-fill: white; -fx-border-radius: 6px; " +
                                    "-fx-background-radius: 6px; -fx-padding: 12px 30px; -fx-cursor: hand; -fx-pref-width: 140px;";
        
        String cancelButtonStyle = "-fx-font-family: 'Segoe UI'; -fx-font-size: 14px; -fx-font-weight: bold; " +
                                  "-fx-background-color: #6c757d; -fx-text-fill: white; -fx-border-radius: 6px; " +
                                  "-fx-background-radius: 6px; -fx-padding: 12px 30px; -fx-cursor: hand; -fx-pref-width: 140px;";

        registerButton.setStyle(registerButtonStyle);
        cancelButton.setStyle(cancelButtonStyle);

        // Add hover effects
        registerButton.setOnMouseEntered(e -> registerButton.setStyle(registerButtonStyle + "-fx-background-color: #218838;"));
        registerButton.setOnMouseExited(e -> registerButton.setStyle(registerButtonStyle));
        cancelButton.setOnMouseEntered(e -> cancelButton.setStyle(cancelButtonStyle + "-fx-background-color: #5a6268;"));
        cancelButton.setOnMouseExited(e -> cancelButton.setStyle(cancelButtonStyle));

        // Button container
        VBox buttonContainer = new VBox(12, registerButton, cancelButton);
        buttonContainer.setAlignment(Pos.CENTER);

        // Add all elements to form container
        formContainer.getChildren().addAll(
            nameLabel, nameField,
            passwordLabel, passwordField,
            passwordAgainLabel, passwordAgainField,
            buttonContainer
        );

        // Add elements to main container
        mainContainer.getChildren().addAll(titleLabel, formContainer);

        fxScene = new javafx.scene.Scene(mainContainer, 450, 700);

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
        networkManager.register(name.trim(), password.trim());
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

    /**
     * Checks from the server message, if the registration is successful or not.
     * @param message sent by the server.
     */
    public void handleServerMessage(String message) {
        System.out.println("RegisterScene received message: " + message);

        Platform.runLater(() -> {
            if (NetworkManager.isSuccess(message)) {
                String[] parts = NetworkManager.parseMessage(message);
                if (parts.length > 1 && parts[1].equals("register")) {
                    // Registration successful, go back to login
                    Main.changeScene(Main.scenes[0]);
                }
            } else if (NetworkManager.isError(message)) {
                String errorType = NetworkManager.getErrorType(message);
                String errorMessage = "Registrierung fehlgeschlagen: " + errorType;
                if (errorType.equals("usernameTaken")) {
                    errorMessage = "Benutzername ist bereits vergeben!";
                }
                errorPopup(errorMessage);
            }
        });
    }
}

