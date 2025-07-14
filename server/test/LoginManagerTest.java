import Administration.LoginManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginManagerTest {
    private LoginManager manager;

    @BeforeEach
    public void setup() {
        manager = new LoginManager();
    }

    @Test
    public void testRegisterNewUserSuccess() {
        boolean result = manager.register("alice", "pass123");
        assertTrue(result);
        assertEquals(1, manager.getUsers().size());
    }

    @Test
    public void testRegisterDuplicateUserFails() {
        manager.register("bob", "secret");
        boolean result = manager.register("bob", "other");
        assertFalse(result);
        assertEquals(1, manager.getUsers().size());
    }

    @Test
    public void testLoginSuccess() {
        manager.register("carol", "pwd");
        assertTrue(manager.login("carol", "pwd") == 1);
    }

    @Test
    public void testLoginFailsWithWrongPassword() {
        manager.register("dan", "1234");
        assertFalse(manager.login("dan", "wrongPass") == 1);
    }

    @Test
    public void testLoginFailsWithUnknownUser() {
        assertFalse(manager.login("eve", "any") == 1);//noch nicht registriert
    }

    @Test
    public void testEditPasswordSuccess() {
        manager.register("frank", "abc");
        boolean result = manager.edit("frank", "abc", "xyz");
        assertTrue(result);
        assertTrue(manager.login("frank", "xyz") == 1);
        assertFalse(manager.login("frank", "abc") == 1);
    }

    @Test
    public void testEditFailsIfPasswordIncorrect() {
        manager.register("gina", "pw");
        boolean result = manager.edit("gina", "wrong", "newpw");
        assertFalse(result);
        assertTrue(manager.login("gina", "pw") == 1);
    }

    @Test
    public void testLogoutAlwaysReturnsTrue() {
        assertTrue(manager.logout("anyone")); // Stub method
    }

    @Test
    public void testLogoutSuccess() {
        manager.register("leo", "pw");
        manager.login("leo", "pw");
        assertTrue(manager.logout("leo"));
    }

    @Test
    public void testLogoutFailsForNotLoggedIn() {
        assertFalse(manager.logout("nobody"));
    }


    @Test
    public void testEditFailsIfNewNameExists() {
        manager.register("ali", "pw1");
        manager.register("omar", "pw2");
        manager.login("ali", "pw1");
        boolean result = manager.edit("ali", "omar", "newpass");
        assertFalse(result);
    }

}

