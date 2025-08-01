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
    @Test
    public void testReceiveMessage() {
        Chat chat = new Chat();
        chat.receiveMessage("Server: Hello client");
        assertEquals(1, chat.getChatlog().size());
        assertEquals("Server: Hello client", chat.getChatlog().get(0));
    }
    @Test
    public void testSendMessageMax100Messages() {
        Chat chat = new Chat();
        for (int i = 1; i <= 105; i++) {
            chat.sendMessage("Message " + i);
        }
        List<String> log = chat.getChatlog();
        assertEquals(100, log.size()); // Ne doit pas dépasser 100
        assertEquals("Message 6", log.get(0)); // Les 5 premiers supprimés
        assertEquals("Message 105", log.get(99));
    }
    @Test
    public void testReceiveMessageMax100Messages() {
        Chat chat = new Chat();
        for (int i = 1; i <= 110; i++) {
            chat.receiveMessage("Msg " + i);
        }
        List<String> log = chat.getChatlog();
        assertEquals(100, log.size());
        assertEquals("Msg 11", log.get(0)); // Les 10 premiers supprimés
    }

}