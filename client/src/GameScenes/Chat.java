package GameScenes;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents local chat interface used by the client,
 * which logs and sends messages within the ui.
 */
public class Chat {
    private final List<String> chatlog;

    /**
     * constructs a new chat object with an empty chat log.
     */
    public Chat() {
        this.chatlog = new ArrayList<>();
    }

    /**
     * @return a list of chat message strings
     */
    public List<String> getChatlog() {
        return this.chatlog;
    }

    /**
     * Adds new message to the chat log with a client prefix.
     * @param message the message text to send
     */
    public void sendMessage(String message) {
        chatlog.add(message);
        if (chatlog.size() > 100) {
            chatlog.remove(0); // Keep chat log to reasonable size
        }
    }

    /**
     * Adds a received message to the chat log
     * @param message the received message
     */
    public void receiveMessage(String message) {
        chatlog.add(message);
        if (chatlog.size() > 100) {
            chatlog.remove(0);
        }
    }
}