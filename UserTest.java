package Tests;

import Server.User;

import Server.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    @Test
    public void testConstructorInitializesFields() {
        User user = new User("Alice", "password123");

        assertEquals("Alice", user.getName());
        assertEquals("password123", user.getPassword());
        assertEquals("", user.getCookie());
        assertEquals(0, user.getWins());
    }

    @Test
    public void testSetAndGetName() {
        User user = new User("OldName", "pass");
        user.setName("NewName");

        assertEquals("NewName", user.getName());
        assertNotEquals("Oldname",user.getName());
    }

    @Test
    public void testSetAndGetPassword() {
        User user = new User("Bob", "initialPass");
        user.setPassword("updated");
        assertNotEquals("initialPass",user.getPassword());
        assertEquals("updated", user.getPassword());
    }

    @Test
    public void testSetAndGetCookie() {
        User user = new User("Bob", "pass");
        user.setCookie("SESSION_COOKIE");

        assertEquals("SESSION_COOKIE", user.getCookie());
    }

    @Test
    public void testSetAndGetWins() {
        User user = new User("Alice", "pass");
        user.setWins(5);

        assertEquals(5, user.getWins());
    }

    @Test
    public void testSetWinsWithNegativeValueThrowsException() {
        User user = new User("Alice", "pass");

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            user.setWins(-3);
        });

        assertEquals("Anzahl von win muss positiv sein", exception.getMessage());
    }


    @Test
    public void testEmptyNameAndPassword() {
        User user = new User("", "");

        assertEquals("", user.getName());
        assertEquals("", user.getPassword());
    }

    @Test
    public void testLoadMethodStub() {
        User user = new User("Test", "1234");
        user.load(); // rien ne se passe actuellement

        // Test à définir quand la méthode sera implémentée
        assertEquals("1234", user.getPassword());
    }

    @Test
    public void testSaveMethodStub() {
        User user = new User("Test", "1234");
        user.save();


        assertDoesNotThrow(() -> user.save());
    }
}