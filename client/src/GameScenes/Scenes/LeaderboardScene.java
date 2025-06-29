package GameScenes.Scenes;

import GameScenes.Scene;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import mainapp.Main;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class LeaderboardScene implements Scene {
    private List<String> players;
    private List<Integer> wins;
    private javafx.scene.Scene fxScene;

    public LeaderboardScene() {
        this.players = new ArrayList<>();
        this.wins = new ArrayList<>();

        //test data
        players.add("Elly");
        wins.add(12);

        players.add("Bert");
        wins.add(8);

        players.add("Alice");
        wins.add(15);

        buildScene();
    }

    private void buildScene() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        Label title = new Label("Bestenliste");
        title.setFont(new Font(18));
        BorderPane.setAlignment(title, Pos.CENTER);
        root.setTop(title);

        // Tabelle
        TableView<PlayerEntry> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<PlayerEntry, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(data -> data.getValue().nameProperty());

        TableColumn<PlayerEntry, Integer> winsCol = new TableColumn<>("Siege");
        winsCol.setCellValueFactory(data -> data.getValue().winsProperty().asObject());

        table.getColumns().addAll(nameCol, winsCol);

        //sort
        List<PlayerEntry> entries = new ArrayList<>();
        for (int i = 0; i < players.size(); i++) {
            entries.add(new PlayerEntry(players.get(i), wins.get(i)));
        }

        entries.sort(Comparator.comparingInt(PlayerEntry::getWins).reversed());
        table.getItems().addAll(entries);

        root.setCenter(table);

        Button backBtn = new Button("Zurück");
        backBtn.setOnAction(e -> cancel());
        HBox buttonBox = new HBox(backBtn);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(10));
        root.setBottom(buttonBox);

        fxScene = new javafx.scene.Scene(root, 400, 400);
    }

    //helper functions für Tabelle
    public static class PlayerEntry {
        private final javafx.beans.property.SimpleStringProperty name;
        private final javafx.beans.property.SimpleIntegerProperty wins;

        public PlayerEntry(String name, int wins) {
            this.name = new javafx.beans.property.SimpleStringProperty(name);
            this.wins = new javafx.beans.property.SimpleIntegerProperty(wins);
        }

        public String getName() {
            return name.get();
        }

        public javafx.beans.property.StringProperty nameProperty() {
            return name;
        }

        public int getWins() {
            return wins.get();
        }

        public javafx.beans.property.IntegerProperty winsProperty() {
            return wins;
        }
    }

    public javafx.scene.Scene getFxScene() {
        return fxScene;
    }

    public void cancel() {
        Main.changeScene(Main.scenes[2]);
    }

    public void retrieveData() {

    }
}
