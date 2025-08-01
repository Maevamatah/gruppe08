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
 * Scene that allows the user to log into the application.
 * It includes username and password fields, and buttons for Login and Registration.
 */
public class LoginScene implements Scene {

    private String name;
    private String password;
    private NetworkManager networkManager;

    private final javafx.scene.Scene fxScene;

    /**
     * Constructs the login screen with input fields and buttons.
     * Sets up action handlers for login and switching to registration.
     */
    public LoginScene() {
        this.name = "";
        this.password = "";
        this.networkManager = Main.networkManager;

        // Main container with improved styling
        VBox mainContainer = new VBox(25);
        mainContainer.setPadding(new Insets(40));
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.setStyle("-fx-background-color: #f8f9fa;");

        // Title
        Label titleLabel = new Label("🎮 Willkommen zurück");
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
        nameField.setPromptText("Geben Sie Ihren Benutzernamen ein");
        nameField.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 14px; " +
                          "-fx-background-color: white; -fx-border-color: #ced4da; " +
                          "-fx-border-radius: 6px; -fx-background-radius: 6px; " +
                          "-fx-padding: 12px; -fx-pref-width: 280px;");

        Label passwordLabel = new Label("Passwort:");
        passwordLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        passwordLabel.setStyle("-fx-text-fill: #495057;");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Geben Sie Ihr Passwort ein");
        passwordField.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 14px; " +
                              "-fx-background-color: white; -fx-border-color: #ced4da; " +
                              "-fx-border-radius: 6px; -fx-background-radius: 6px; " +
                              "-fx-padding: 12px; -fx-pref-width: 280px;");

        // Buttons with improved styling
        Button loginButton = new Button("🔐 Anmelden");
        Button registerButton = new Button("📝 Registrieren");

        String loginButtonStyle = "-fx-font-family: 'Segoe UI'; -fx-font-size: 14px; -fx-font-weight: bold; " +
                                 "-fx-background-color: #007bff; -fx-text-fill: white; -fx-border-radius: 6px; " +
                                 "-fx-background-radius: 6px; -fx-padding: 12px 30px; -fx-cursor: hand; -fx-pref-width: 140px;";
        
        String registerButtonStyle = "-fx-font-family: 'Segoe UI'; -fx-font-size: 14px; -fx-font-weight: bold; " +
                                    "-fx-background-color: #28a745; -fx-text-fill: white; -fx-border-radius: 6px; " +
                                    "-fx-background-radius: 6px; -fx-padding: 12px 30px; -fx-cursor: hand; -fx-pref-width: 140px;";

        loginButton.setStyle(loginButtonStyle);
        registerButton.setStyle(registerButtonStyle);

        // Add hover effects
        loginButton.setOnMouseEntered(e -> loginButton.setStyle(loginButtonStyle + "-fx-background-color: #0056b3;"));
        loginButton.setOnMouseExited(e -> loginButton.setStyle(loginButtonStyle));
        registerButton.setOnMouseEntered(e -> registerButton.setStyle(registerButtonStyle + "-fx-background-color: #218838;"));
        registerButton.setOnMouseExited(e -> registerButton.setStyle(registerButtonStyle));

        // Button container
        VBox buttonContainer = new VBox(12, loginButton, registerButton);
        buttonContainer.setAlignment(Pos.CENTER);

        // Add all elements to form container
        formContainer.getChildren().addAll(
            nameLabel, nameField,
            passwordLabel, passwordField,
            buttonContainer
        );

        // Add elements to main container
        mainContainer.getChildren().addAll(titleLabel, formContainer);

        fxScene = new javafx.scene.Scene(mainContainer, 450, 600);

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
     * Checks from the server message, if the login is successful or not.
     * @param message sent by the server.
     */
    public void handleServerMessage(String message) {
        System.out.println("LoginScene received message: " + message);
        System.out.println("isSuccess check: " + NetworkManager.isSuccess(message));
        System.out.println("isError check: " + NetworkManager.isError(message));

        if (NetworkManager.isSuccess(message)) {
            String[] parts = NetworkManager.parseMessage(message);
            System.out.println("LoginScene processing success message with " + parts.length + " parts");
            for (int i = 0; i < parts.length; i++) {
                System.out.println("  Part " + i + ": " + parts[i]);
            }
            if (parts.length > 1 && parts[1].equals("login")) {
                // Extract cookie from login response
                if (parts.length > 2) {
                    String cookie = parts[2];
                    networkManager.setCookie(cookie);
                    System.out.println("Login successful, cookie set: " + cookie);
                }
                // Login successful
                System.out.println("Navigating to lobby scene...");
                System.out.println("Main.scenes[2] is: " + (Main.scenes[2] != null ? Main.scenes[2].getClass().getSimpleName() : "null"));

                // Force scene change on JavaFX Application Thread
                Platform.runLater(() -> {
                    try {
                        Main.changeScene(Main.scenes[2]);
                        ((LobbyScene) Main.scenes[2]).retrieveData();

                        System.out.println("changeScene called successfully");
                    } catch (Exception e) {
                        System.err.println("Error changing scene: " + e.getMessage());
                        e.printStackTrace();
                    }
                });
            } else {
                System.out.println("Message is success but not login type or wrong format");
            }
        } else if (NetworkManager.isError(message)) {
            String errorType = NetworkManager.getErrorType(message);
            String errorMessage;
            if (errorType.equals("wrongPassword")) {
                errorMessage = "Falsches Passwort!";
            } else if (errorType.equals("usernameNotFound")) {
                errorMessage = "Benutzername nicht gefunden!";
            } else {
                errorMessage = "Anmeldung fehlgeschlagen: " + errorType;
            }
            System.out.println("Login error: " + errorMessage);
            Platform.runLater(() -> errorPopup(errorMessage));
        } else {
            System.out.println("Message is neither success nor error: " + message);
        }
    }

    /**
     * Returns the JavaFX scene to display this login interface.
     * @return the login scene
     */
    public javafx.scene.Scene getFxScene() {
        return fxScene;
    }

    /**
     * Checks login credentials using the NetworkManager.
     * If login is successful, navigates to the lobby scene.
     * Otherwise, shows an error popup.
     */
    public void login() {
        if (name == null || name.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            errorPopup("Bitte geben Sie Benutzername und Passwort ein.");
            return;
        }

        // Use NetworkManager for login
        networkManager.login(name.trim(), password.trim());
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

    @Override
    public void retrieveData() {
        // Not needed for login scene
    }
}


