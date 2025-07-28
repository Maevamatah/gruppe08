package Administration;

import java.security.SecureRandom;
import java.util.Base64;

public class User {
    private String name;
    private String password;
    private String cookie;
    private int wins;
    private boolean loggedIn = false;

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
    public void setName(String name) {
        this.name = name;
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public String getCookie() {
        return cookie;
    }
    public void setCookie(String cookie) {
        this.cookie = cookie;
    }

    public int getWins() {
        return wins;
    }

    public void setWins(int wins) {
        this.wins = wins;
    }

    public boolean isLoggedIn() { return loggedIn; }

    public void setLoggedIn(boolean loggedIn) { this.loggedIn = loggedIn; }
}
