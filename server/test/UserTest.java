import Administration.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    @Test
    public void testConstructorInitializesFields() {
        User user = new User("Alice", "password123", 0);

        assertEquals("Alice", user.getName());
        assertEquals("password123", user.getPassword());
        assertEquals("", user.getCookie());
        assertEquals(0, user.getWins());
    }

    @Test
    public void testSetAndGetName() {
        User user = new User("OldName", "pass", 0);
        user.setName("NewName");

        assertEquals("NewName", user.getName());
        assertNotEquals("OldName", user.getName());
    }

    @Test
    public void testSetAndGetPassword() {
        User user = new User("Bob", "initialPass", 0);
        user.setPassword("updated");
        assertNotEquals("initialPass", user.getPassword());
        assertEquals("updated", user.getPassword());
    }

    @Test
    public void testSetAndGetCookie() {
        User user = new User("Bob", "pass", 0);
        user.setCookie("SESSION_COOKIE");

        assertEquals("SESSION_COOKIE", user.getCookie());
    }

    @Test
    public void testSetAndGetWins() {
        User user = new User("Alice", "pass", 0);
        user.setWins(5);

        assertEquals(5, user.getWins());
    }

    @Test
    public void testSetWinsWithNegativeValueThrowsException() {
        User user = new User("Alice", "pass", 0);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            user.setWins(-3);
        });

        assertEquals("Anzahl von win muss positiv sein", exception.getMessage());
    }


    @Test
    public void testEmptyNameAndPassword() {
        User user = new User("", "", 0);

        assertEquals("", user.getName());
        assertEquals("", user.getPassword());
    }
}

    /*

    public void setWins(int wins) {
        if (wins < 0) {
            throw new IllegalArgumentException("Anzahl von win muss positiv sein");
        }
        this.wins = wins;
    }

*/