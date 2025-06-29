public class User {
    private String name;
    private String password;
    private String cookie;
    private int wins;

    public User(String name, String password) {
        this.name = name;
        this.password = password;
        this.cookie = null;
        this.wins = o;
    }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public String getPassword() { return password; }

    public void setPassword(String password) { this.password = password; }

    public String getCookie() { return cookie; }

    public void setCookie(String cookie) { this.cookie = cookie; }

    public int getWins() { return wins; }

    public void setWins(int wins) { this.wins = wins; }

    public void save() {
    }

    public void load() {
    }
}
