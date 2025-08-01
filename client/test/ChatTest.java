import GameScenes.Chat;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChatTest {
    @Test
    public void testSendMessageAndGetChatlog() {
        Chat chat = new Chat();
        assertEquals(0,chat.getChatlog().size());
        chat.sendMessage("Hallo Welt!");
        assertEquals(1, chat.getChatlog().size());
        assertEquals("Hallo Welt!", chat.getChatlog().get(0));
    }
    @Test
    public void testGetChatlog() {
        Chat chat = new Chat();
        chat.sendMessage("A");
        chat.sendMessage("B");
        List<String> log = chat.getChatlog();

        assertEquals(2, log.size());
        assertTrue(log.contains("A"));
        assertTrue(log.contains("B"));
        assertFalse("B".equals(chat.getChatlog().get(0)));
    }
}