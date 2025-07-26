package mainapp;

import GameScenes.Scene;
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

    /**
     * constructor
     */
    public Main() {
        scenes = new Scene[12];
        currentScene = null;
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
        scenes[6] = new GameScenes.Scenes.EditRoomScene();
        scenes[7] = new GameScenes.Scenes.LeaderboardScene();
        scenes[8] = new GameScenes.Scenes.CosmicEidexGameScene();
        currentScene = scenes[0];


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
        currentScene = scene;
        javafx.scene.Scene fxScene = null;

        if (scene instanceof GameScenes.Scenes.LoginScene loginScene) {
            primaryStage.setScene(loginScene.getFxScene());
        } else if (scene instanceof GameScenes.Scenes.RegisterScene registerScene) {
            primaryStage.setScene(registerScene.getFxScene());
            primaryStage.setTitle("Registrierung");
        } else if (scene instanceof GameScenes.Scenes.LobbyScene lobbyScene) {
            primaryStage.setScene(lobbyScene.getFxScene());
            primaryStage.setTitle("Lobby");
        } else if (scene instanceof GameScenes.Scenes.EditProfileScene editProfileScene) {
            primaryStage.setScene(editProfileScene.getFxScene());
            primaryStage.setTitle("Profil bearbeiten");
        } else if (scene instanceof GameScenes.Scenes.CreateRoomScene createRoomScene) {
            primaryStage.setScene(createRoomScene.getFxScene());
            primaryStage.setTitle("Spielraum erstellen");
        } else if (scene instanceof GameScenes.Scenes.RoomInfoScene roomInfoScene) {
            primaryStage.setScene(roomInfoScene.getScene());
            primaryStage.setTitle("Spielraum Info");
        } else if (scene instanceof GameScenes.Scenes.EditRoomScene editRoomScene) {
            primaryStage.setScene(editRoomScene.getScene());
            primaryStage.setTitle("Spielraum bearbeiten");
        } else if (scene instanceof GameScenes.Scenes.LeaderboardScene leaderboardScene) {
            primaryStage.setScene(leaderboardScene.getFxScene());
            primaryStage.setTitle("Bestenliste");
        } else if (scene instanceof GameScenes.Scenes.CosmicEidexGameScene cosmicEidexGameScene) {
            primaryStage.setScene(cosmicEidexGameScene.getFxScene());
            primaryStage.setTitle("Cosmic Eidex Game");
        }
    }

    public void connect(){

    }

    public void disconnect(){

    }


    public void sendMessageToServer(String message){

    }
}