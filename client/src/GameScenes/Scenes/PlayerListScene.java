package GameScenes.Scenes;

import GameScenes.Scene;

import java.util.ArrayList;
import java.util.List;

public class PlayerListScene implements Scene {
    private List<String> players;

    public void PlayerListScene(){
        this.players = new ArrayList<>();
    }

    public void close(){

    }

    public void retrieveData() {

    }
}
