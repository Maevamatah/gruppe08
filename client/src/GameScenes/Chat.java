package GameScenes;

import java.util.ArrayList;
import java.util.List;

public class Chat {
    private final List<String> chatlog;

    public Chat() {
        this.chatlog = new ArrayList<>();
    }

    public List<String> getChatlog() {
        return this.chatlog;
    }

    public void sendMessage(String message) {
        chatlog.add("[Du] " + message);
    }

    public void retrieveChat() {

    }
}
