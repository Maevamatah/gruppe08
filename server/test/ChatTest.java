import Game.Chat;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChatTest {
    @Test
    public void testAddMessageAndGetChatLog() {
        Chat chat = new Chat();
        assertEquals(0,chat.getChatLog().size());
        chat.addMessage("Test", "Hallo Welt!");
        assertEquals(1, chat.getChatLog().size());
        assertEquals("Hallo Welt!", chat.getChatLog().get(0));
    }
    @Test
    public void testGetChatLog() {
        Chat chat = new Chat();
        chat.addMessage("Test","A");
        chat.addMessage("Test","B");
        List<String> log = chat.getChatLog();

        assertEquals(2, log.size());
        assertTrue(log.contains("A"));
        assertTrue(log.contains("B"));
        assertFalse("B".equals(chat.getChatLog().get(0)));
    }
}