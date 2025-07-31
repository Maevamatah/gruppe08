package Game;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a simple chat system for the game.
 * Stores chat messages and maintains a fixed-size log.
 */
public class Chat {
    private List<String> chatLog;

    /**
     * Constructs a new Chat instance with an empty chat log.
     */
    public Chat() {
        this.chatLog = new ArrayList<>();
    }

    /**
     * @return the current chat log
     */
    public List<String> getChatLog() {
        return chatLog;
    }

    /**
     * Adds a new message to the chat log.
     * Automatically removes the oldest message if the log exceeds 100 entries.
     *
     * @param name the name of the sender
     * @param message the message content
     */
    public void addMessage(String name, String message) {
        chatLog.add("[" + name + "] " + message);
        // Keep chat log to a reasonable size
        if (chatLog.size() > 100) {
            chatLog.remove(0);
        }
    }
}