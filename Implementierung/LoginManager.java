import java.util.ArrayList;
import java.util.List;

public class LoginManager {
    private List<User> users;

    //methods:

    public LoginManager() {
        users = new ArrayList<>();
    }

    public List<User> getUsers() {
        return users;
    }

    public boolean register(String name, String password) {
        for (User u : users) {
            if (u.getName().equals(name))
                System.out.println("username is taken");
            return false;
        }
        User user = new User(name, password);
        users.add(user);
        return true;
    }

    public boolean login(String name, String password) {
        for (User u : users) {
            if (u.getName().equals(name) && u.getPassword().equals(password)) {
                u.setCookie("token" + System.currentTimeMillis());
                return true;
            }
        }
        return false;
    }

    public boolean logout(String name) {
        for (User u : users) {
            if (u.getName().equals(name)) {
                u.setCookie(null);
                return true;
            }
        }
        return false;
    }

    public boolean edit(String name, String newPassword) {
        for (User u : users) {
            if (u.getName().equals(name)) {
                u.setPassword(newPassword);
                return true;
            }
        }
        return false;
    }

}
