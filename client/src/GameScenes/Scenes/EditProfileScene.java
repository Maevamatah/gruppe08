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
 * This scene lets the user update their profile information-
 * their username or password.
 */

public class EditProfileScene implements Scene {
    private String name;
    private String password;
    private String passwordAgain;
    private NetworkManager networkManager;
    private TextField nameField;
    private PasswordField passwordField;
    private PasswordField passwordAgainField;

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
        this.networkManager = Main.networkManager;

        // Main container with improved styling
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(30));
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.setStyle("-fx-background-color: #f8f9fa;");

        // Title
        Label titleLabel = new Label("✏️ Profil bearbeiten");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        titleLabel.setStyle("-fx-text-fill: #495057; -fx-padding: 0 0 20 0;");

        // Form container with card-like styling
        VBox formContainer = new VBox(20);
        formContainer.setPadding(new Insets(30));
        formContainer.setAlignment(Pos.CENTER);
        formContainer.setStyle("-fx-background-color: white; -fx-border-color: #dee2e6; " +
                             "-fx-border-radius: 10px; -fx-background-radius: 10px; " +
                             "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");

        // Input fields with improved styling
        Label nameLabel = new Label("Benutzername:");
        nameLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        nameLabel.setStyle("-fx-text-fill: #495057;");
        
        nameField = new TextField();
        nameField.setPromptText("Geben Sie Ihren Benutzernamen ein");
        nameField.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 14px; " +
                          "-fx-background-color: white; -fx-border-color: #ced4da; " +
                          "-fx-border-radius: 5px; -fx-background-radius: 5px; " +
                          "-fx-padding: 10px; -fx-pref-width: 250px;");

        Label passwordLabel = new Label("Neues Passwort:");
        passwordLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        passwordLabel.setStyle("-fx-text-fill: #495057;");

        passwordField = new PasswordField();
        passwordField.setPromptText("Geben Sie Ihr neues Passwort ein");
        passwordField.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 14px; " +
                              "-fx-background-color: white; -fx-border-color: #ced4da; " +
                              "-fx-border-radius: 5px; -fx-background-radius: 5px; " +
                              "-fx-padding: 10px; -fx-pref-width: 250px;");

        Label passwordAgainLabel = new Label("Passwort bestätigen:");
        passwordAgainLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        passwordAgainLabel.setStyle("-fx-text-fill: #495057;");

        passwordAgainField = new PasswordField();
        passwordAgainField.setPromptText("Bestätigen Sie Ihr neues Passwort");
        passwordAgainField.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 14px; " +
                                   "-fx-background-color: white; -fx-border-color: #ced4da; " +
                                   "-fx-border-radius: 5px; -fx-background-radius: 5px; " +
                                   "-fx-padding: 10px; -fx-pref-width: 250px;");

        // Buttons with improved styling
        Button saveButton = new Button("💾 Änderungen speichern");
        Button cancelButton = new Button("❌ Abbrechen");

        String saveButtonStyle = "-fx-font-family: 'Segoe UI'; -fx-font-size: 14px; -fx-font-weight: bold; " +
                                "-fx-background-color: #28a745; -fx-text-fill: white; -fx-border-radius: 6px; " +
                                "-fx-background-radius: 6px; -fx-padding: 12px 24px; -fx-cursor: hand; -fx-pref-width: 120px;";
        
        String cancelButtonStyle = "-fx-font-family: 'Segoe UI'; -fx-font-size: 14px; -fx-font-weight: bold; " +
                                  "-fx-background-color: #6c757d; -fx-text-fill: white; -fx-border-radius: 6px; " +
                                  "-fx-background-radius: 6px; -fx-padding: 12px 24px; -fx-cursor: hand; -fx-pref-width: 120px;";

        saveButton.setStyle(saveButtonStyle);
        cancelButton.setStyle(cancelButtonStyle);

        // Add hover effects
        saveButton.setOnMouseEntered(e -> saveButton.setStyle(saveButtonStyle + "-fx-background-color: #218838;"));
        saveButton.setOnMouseExited(e -> saveButton.setStyle(saveButtonStyle));
        cancelButton.setOnMouseEntered(e -> cancelButton.setStyle(cancelButtonStyle + "-fx-background-color: #5a6268;"));
        cancelButton.setOnMouseExited(e -> cancelButton.setStyle(cancelButtonStyle));

        // Button container
        HBox buttonContainer = new HBox(15, saveButton, cancelButton);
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

        fxScene = new javafx.scene.Scene(mainContainer, 450, 600);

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
        name = nameField.getText().trim();
        password = passwordField.getText();
        passwordAgain = passwordAgainField.getText();

        if (name.isEmpty()) {
            errorPopup("Bitte geben Sie einen Benutzernamen ein!");
            return;
        }

        if (password.isEmpty()) {
            errorPopup("Bitte geben Sie ein Passwort ein!");
            return;
        }

        if (!password.equals(passwordAgain)) {
            errorPopup("Passwörter stimmen nicht überein!");
            return;
        }

        // Send profile update to server
        networkManager.sendMessage("editProfile;" + Main.networkManager.getCookie() + ";" + name + ";" + password);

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
    public void retrieveData() {}


    /**
     * Handles server messages.
     * Feedback if the profile edit was successful or not.
     * @param message sent by the server.
     */
    public void handleServerMessage(String message) {
        System.out.println("EditProfileScene received message: " + message);

        Platform.runLater(() -> {
            if (NetworkManager.isSuccess(message)) {
                String[] parts = NetworkManager.parseMessage(message);
                if (parts.length > 1 && parts[1].equals("editProfile")) {
                    // Profile updated successfully
                    Main.changeScene(Main.scenes[2]);
                }
            } else if (NetworkManager.isError(message)) {
                String errorType = NetworkManager.getErrorType(message);
                String errorMessage = "Profil konnte nicht aktualisiert werden: " + errorType;
                if (errorType.equals("usernameTaken")) {
                    errorMessage = "Benutzername ist bereits vergeben!";
                }
                errorPopup(errorMessage);
            }
        });
    }
}
