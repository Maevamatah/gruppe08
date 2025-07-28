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
        chatLog.add("[" + name + "] " + message);
        // Keep chat log to a reasonable size
        if (chatLog.size() > 100) {
            chatLog.remove(0);
        }
    }
}