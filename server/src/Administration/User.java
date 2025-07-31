package Administration;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * Represents a registered user in the system.
 * Stores credentials, authentication token (cookie), number of wins, and login status.
 */
public class User {
    private String name;
    private String password;
    private String cookie;
    private int wins;
    private boolean loggedIn = false;

    /**
     * Constructs a new user object with the given credentials and wins.
     * A random session cookie is generated during instantiation.
     *
     * @param name     username
     * @param password hashed password
     * @param wins     number of wins
     */
    public User(String name, String password, int wins) {
        this.name = name;
        this.password = password;
        this.wins = wins;

        SecureRandom secureRandom = new SecureRandom();
        byte[] tokenBytes = new byte[32];
        secureRandom.nextBytes(tokenBytes);
        this.cookie = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
    }

    public String getName() {
        return name;
    }

    /**
     * Sets the username.
     * @param name new username
     */
    public void setName(String name) {
        this.name = name;
    }

    public String getPassword() {
        return password;
    }

    /**
     * Sets the hashed password.
     * @param password new hashed password
     */
    public void setPassword(String password) {
        this.password = password;
    }

    public String getCookie() {
        return cookie;
    }

    /**
     * Manually sets the session cookie (if needed).
     * @param cookie new session cookie
     */
    public void setCookie(String cookie) {
        this.cookie = cookie;
    }

    public int getWins() {
        return wins;
    }

    /**
     * Updates the win count.
     * @param wins new number of wins
     */
    public void setWins(int wins) {
        this.wins = wins;
    }

    /**
     * Checks whether the user is currently logged in.
     * @return true if logged in, false otherwise
     */
    public boolean isLoggedIn() { return loggedIn; }

    /**
     * Sets the user's login state.
     * @param loggedIn true to mark as logged in, false for logged out
     */
    public void setLoggedIn(boolean loggedIn) { this.loggedIn = loggedIn; }
}
