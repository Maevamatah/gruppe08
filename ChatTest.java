package Tests;

import Client.Chat;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChatTest {
    @Test
    public void testSendMessageandGetChatlog() {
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
    public void testRetrieveOneChatClearsLog() {/*nur fur ein chat*/
        Chat chat = new Chat();
        chat.sendMessage("Test");
        chat.retrieveChat();
        assertTrue(chat.getChatlog().isEmpty());
    }
    @Test
    public void testRetrievemorethan1(){
        Chat chat = new Chat();
        chat.sendMessage("Test");
        chat.sendMessage("A");
        chat.sendMessage("B");
        assertEquals(3,chat.getChatlog().size());
        chat.retrieveChat();
        assertEquals(2,chat.getChatlog().size());
        assertEquals("A",chat.getChatlog().get(1));
        assertFalse(chat.getChatlog().contains("B"));
    }
}