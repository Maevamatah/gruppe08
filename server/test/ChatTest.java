import Game.Chat;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChatTest {
    @Test
    public void testAddMessageAndGetChatLog() {
        Chat chat = new Chat();
        assertEquals(0,chat.getChatLog().size());
        chat.addMessage("player1", "Hallo Welt!");
        assertEquals(1, chat.getChatLog().size());
        assertEquals(("[player1] Hallo Welt!"), chat.getChatLog().get(0));
    }
    @Test
    public void testGetChatLog() {
        Chat chat = new Chat();
        chat.addMessage("Test","A");
        chat.addMessage("Test","B");
        List<String> log = chat.getChatLog();

        assertEquals(2, log.size());
        //assertTrue(log.contains(" [test] A"));
        //assertTrue(log.contains("B"));
        assertFalse("B".equals(chat.getChatLog().get(0)));
    }
    @Test
    void testMessageWithAuthorStoredCorrectly() {
        Chat chat = new Chat();
        chat.addMessage("Elly", "Hallo");

        List<String> log = chat.getChatLog();
        assertEquals(1, log.size());
        assertTrue(log.get(0).contains("Elly"));
        assertTrue(log.get(0).contains("Hallo"));
    }

    @Test
    void testMultipleMessagesWithAuthors() {
        Chat chat = new Chat();
        chat.addMessage("Elly", "Hi");
        chat.addMessage("Bot", "Hallo");

        List<String> log = chat.getChatLog();
        assertEquals(2, log.size());
        assertTrue(log.get(0).contains("Elly"));
        assertTrue(log.get(1).contains("Bot"));
    }

}