package mainapp;

import GameScenes.Scene;
import GameScenes.Scenes.RoomInfoScene;
import GameScenes.Scenes.EditRoomScene;
import javafx.application.Application;
import javafx.stage.Stage;


public class Main extends Application {

    /**
     * Array of available UI scene in the application.
     */
    public static Scene[] scenes;
    /**
     * The current scene.
     */
    public static Scene currentScene;
    /**
     * The main window of the JavaFX application
     */
    private static Stage primaryStage;
    public static NetworkManager networkManager;

    /**
     * constructor
     */
    public Main() {
        scenes = new Scene[12];
        currentScene = null;
        networkManager = new NetworkManager();

        // Connect to server
        if (!networkManager.connect()) {
            System.err.println("Failed to connect to server!");
        }
    }
    /**
     * The main method. Launches JavaFX application.
     */
    public static void main(String[] args) {
        launch(args);
    }


    /**
     * JavaFX lifecycle method. Sets up the stage and initial scene.
     * @param stage the primary JavaFX stage
     */
    @Override
    public void start(Stage stage){
        scenes = new GameScenes.Scene[12];
        scenes[0] = new GameScenes.Scenes.LoginScene();
        scenes[1] = new GameScenes.Scenes.RegisterScene();
        scenes[2] = new GameScenes.Scenes.LobbyScene();
        scenes[3] = new GameScenes.Scenes.EditProfileScene();
        scenes[4] = new GameScenes.Scenes.CreateRoomScene();
        scenes[5] = new GameScenes.Scenes.RoomInfoScene(null);
        scenes[6] = new GameScenes.Scenes.EditRoomScene("");
        scenes[7] = new GameScenes.Scenes.LeaderboardScene();
        scenes[8] = new GameScenes.Scenes.CosmicEidexGameScene();
        scenes[9] = new GameScenes.Scenes.PlayerListScene();
        scenes[10] = new GameScenes.Scenes.RatingScene();
        scenes[11] = new GameScenes.Scenes.ResultScene();
        currentScene = scenes[0];

        // Set initial message listener for login scene
        networkManager.setMessageListener(((GameScenes.Scenes.LoginScene) scenes[0])::handleServerMessage);

        primaryStage = stage;
        changeScene(currentScene);
        stage.setTitle("Login");
        stage.show();
    }


    /**
     * Changes the current scene displayed in the primary stage based on the type of the scene.
     * @param scene the new scene to display (must not be null)
     */
    public static void changeScene(GameScenes.Scene scene) {
        System.out.println("Main.changeScene called with: " + scene.getClass().getSimpleName());
        currentScene = scene;
        javafx.scene.Scene fxScene = null;

        if (scene instanceof GameScenes.Scenes.LoginScene loginScene) {
            primaryStage.setScene(loginScene.getFxScene());
            // Set message listener for login scene
            networkManager.setMessageListener(loginScene::handleServerMessage);
        } else if (scene instanceof GameScenes.Scenes.RegisterScene registerScene) {
            primaryStage.setScene(registerScene.getFxScene());
            primaryStage.setTitle("Registrierung");
            networkManager.setMessageListener(registerScene::handleServerMessage);
        } else if (scene instanceof GameScenes.Scenes.LobbyScene lobbyScene) {
            System.out.println("Setting LobbyScene and updating message listener");
            primaryStage.setScene(lobbyScene.getFxScene());
            primaryStage.setTitle("Lobby");
            networkManager.setMessageListener(lobbyScene::handleServerMessage);
            System.out.println("LobbyScene set successfully");
        } else if (scene instanceof GameScenes.Scenes.EditProfileScene editProfileScene) {
            primaryStage.setScene(editProfileScene.getFxScene());
            primaryStage.setTitle("Profil bearbeiten");
            networkManager.setMessageListener(editProfileScene::handleServerMessage);
        } else if (scene instanceof GameScenes.Scenes.CreateRoomScene createRoomScene) {
            primaryStage.setScene(createRoomScene.getFxScene());
            primaryStage.setTitle("Spielraum erstellen");
            networkManager.setMessageListener(createRoomScene::handleServerMessage);
        } else if (scene instanceof GameScenes.Scenes.RoomInfoScene roomInfoScene) {
            primaryStage.setScene(roomInfoScene.getScene());
            primaryStage.setTitle("Spielraum Info");
            networkManager.setMessageListener(roomInfoScene::handleServerMessage);
            roomInfoScene.retrieveData();
        } else if (scene instanceof GameScenes.Scenes.EditRoomScene editRoomScene) {
            primaryStage.setScene(editRoomScene.getScene());
            primaryStage.setTitle("Spielraum bearbeiten");
            networkManager.setMessageListener(editRoomScene::handleServerMessage);
            editRoomScene.retrieveData();
        } else if (scene instanceof GameScenes.Scenes.LeaderboardScene leaderboardScene) {
            primaryStage.setScene(leaderboardScene.getFxScene());
            primaryStage.setTitle("Bestenliste");
            networkManager.setMessageListener(leaderboardScene::handleServerMessage);
            leaderboardScene.retrieveData();
        } else if (scene instanceof GameScenes.Scenes.CosmicEidexGameScene cosmicEidexGameScene) {
            primaryStage.setScene(cosmicEidexGameScene.getFxScene());
            primaryStage.setTitle("Cosmic Eidex Game");
            networkManager.setMessageListener(cosmicEidexGameScene::handleServerMessage);
        }  else if (scene instanceof GameScenes.Scenes.PlayerListScene playerListScene) {
            primaryStage.setScene(playerListScene.getFxScene());
            primaryStage.setTitle("Spieler online");
            networkManager.setMessageListener(playerListScene::handleServerMessage);
            playerListScene.retrieveData();
        }
        scene.retrieveData();
    }

    /**
     * Opens the EditRoomScene for a given room name.
     * @param roomName name of the room to edit
     */
    public static void openEditRoomScene(String roomName) {
        scenes[6] = new EditRoomScene(roomName);
        changeScene(scenes[6]);
    }

    public void connect(){

    }

    public void disconnect(){

    }


    public void sendMessageToServer(String message){

    }
}