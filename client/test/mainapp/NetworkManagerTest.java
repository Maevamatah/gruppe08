package mainapp;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NetworkManagerTest {

    @Test
    void setCookie_and_getCookie() {
        NetworkManager nm = new NetworkManager();
        nm.setCookie("abc123");
        assertEquals("abc123", nm.getCookie());
    }

    @Test
    void parseMessage() {
        String[] result = NetworkManager.parseMessage("hello;world;test");
        assertArrayEquals(new String[]{"hello", "world", "test"}, result);
    }

    @Test
    void isSuccess() {
        assertTrue(NetworkManager.isSuccess("success;logged_in"));
        assertFalse(NetworkManager.isSuccess("error;login_failed"));
    }

    @Test
    void isError() {
        assertTrue(NetworkManager.isError("error;not_found"));
        assertFalse(NetworkManager.isError("success;ok"));
    }

    @Test
    void getErrorType() {
        assertEquals("login_failed", NetworkManager.getErrorType("error;login_failed"));
        assertEquals("unknown", NetworkManager.getErrorType("error"));
        assertNull(NetworkManager.getErrorType("success;ok"));
    }

    // Les tests suivants ne vérifient pas l’envoi réseau mais confirment qu’aucune exception n’est levée

    @Test
    void createRoom() {
        NetworkManager nm = new NetworkManager();
        nm.setCookie("cookie");
        assertDoesNotThrow(() -> nm.createRoom("Room1"));
    }

    @Test
    void addBot() {
        NetworkManager nm = new NetworkManager();
        nm.setCookie("cookie");
        assertDoesNotThrow(() -> nm.addBot(2));
    }

    @Test
    void joinRoom() {
        NetworkManager nm = new NetworkManager();
        nm.setCookie("cookie");
        assertDoesNotThrow(() -> nm.joinRoom("Room1"));
    }

    @Test
    void leaveRoom() {
        NetworkManager nm = new NetworkManager();
        nm.setCookie("cookie");
        assertDoesNotThrow(nm::leaveRoom);
    }

    @Test
    void getRoomDetails() {
        NetworkManager nm = new NetworkManager();
        nm.setCookie("cookie");
        assertDoesNotThrow(() -> nm.getRoomDetails("Room1"));
    }

    @Test
    void editRoom() {
        NetworkManager nm = new NetworkManager();
        nm.setCookie("cookie");
        assertDoesNotThrow(() -> nm.editRoom("Room1"));
    }

    @Test
    void deleteRoom() {
        NetworkManager nm = new NetworkManager();
        nm.setCookie("cookie");
        assertDoesNotThrow(nm::deleteRoom);
    }

    @Test
    void removePlayer() {
        NetworkManager nm = new NetworkManager();
        nm.setCookie("cookie");
        assertDoesNotThrow(() -> nm.removePlayer("Alice"));
    }

    @Test
    void startGame() {
        NetworkManager nm = new NetworkManager();
        nm.setCookie("cookie");
        assertDoesNotThrow(nm::startGame);
    }

    @Test
    void playCard() {
        NetworkManager nm = new NetworkManager();
        nm.setCookie("cookie");
        assertDoesNotThrow(() -> nm.playCard("Herz10"));
    }

    @Test
    void setTrump() {
        NetworkManager nm = new NetworkManager();
        nm.setCookie("cookie");
        assertDoesNotThrow(() -> nm.setTrump("PikAss"));
    }

    @Test
    void getGameState() {
        NetworkManager nm = new NetworkManager();
        nm.setCookie("cookie");
        assertDoesNotThrow(nm::getGameState);
    }

    @Test
    void getPlayerHand() {
        NetworkManager nm = new NetworkManager();
        nm.setCookie("cookie");
        assertDoesNotThrow(nm::getPlayerHand);
    }

    @Test
    void sendChatMessage() {
        NetworkManager nm = new NetworkManager();
        nm.setCookie("cookie");
        assertDoesNotThrow(() -> nm.sendChatMessage("Hello!"));
    }

    @Test
    void getChat() {
        NetworkManager nm = new NetworkManager();
        nm.setCookie("cookie");
        assertDoesNotThrow(nm::getChat);
    }

    @Test
    void getRooms() {
        NetworkManager nm = new NetworkManager();
        nm.setCookie("cookie");
        assertDoesNotThrow(nm::getRooms);
    }}