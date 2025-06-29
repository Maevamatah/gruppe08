package Game;

import java.util.ArrayList;
import java.util.List;

public class Chat {
    private List<String> chatLog;

    public Chat() {
        this.chatLog = new ArrayList<>();
    }

    public List<String> getChatLog() {
        return chatLog;
    }

    public void addMessage(String name, String message) {
        String newMessage = "[" + name + "] " + message;
        chatLog.add(newMessage);
    }
}
