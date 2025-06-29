package mainapp;

import GameScenes.Scene;
import javafx.application.Application;
import javafx.stage.Stage;


public class Main extends Application {
    public static Scene[] scenes;
    public static Scene currentScene;
    private static Stage primaryStage;

    public Main() {
        scenes = new Scene[12];
        currentScene = null;
    }

    public static void main(String[] args) {
        launch(args);
    }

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
        currentScene = scenes[0];


        primaryStage = stage;
        changeScene(currentScene);
        stage.setTitle("Login");
        stage.show();
    }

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
        }
    }

    public void connect(){

    }

    public void disconnect(){

    }


    public void sendMessageToServer(String message){

    }
}