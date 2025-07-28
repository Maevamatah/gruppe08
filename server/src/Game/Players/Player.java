package Game.Players;

import Administration.User;

import java.util.ArrayList;
import java.util.List;

public class Player {
    private User user;
    private List<String> hand;

    public Player(User user) {
        this.user = user;
        this.hand = new ArrayList<>();
    }

    public User getUser() {
        return user;
    }

    public List<String> getHand() {
        return hand;
    }
}