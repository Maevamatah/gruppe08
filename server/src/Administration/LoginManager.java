package Administration;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class LoginManager {
    private final List<User> users;
    private List<String> userFileLines;
    private static String userFile;

    public LoginManager() {
        users = new ArrayList<>();
        userFileLines = new ArrayList<>();
        userFile = "users.txt";

        File file = new File(userFile);
        try {
            if(!file.exists()) {
                file.createNewFile();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        loadUsers();
    }

    public List<User> getUsers() {
        return users;
    }

   public int login(String name, String password) {
        for(String user : userFileLines) {
            String[] userAttr = user.split(" ");
            if(userAttr[0].equals(name)) {
                if(Integer.parseInt(userAttr[1]) == password.hashCode()) {
                    users.add(new User(userAttr[0], userAttr[1], Integer.parseInt(userAttr[2])));
                    return 1;
                } else {
                    return 0;
                }
            }
        }
        return -1;
   }

   public boolean logout(String name) {
        for(User user : users) {
            if(user.getName().equals(name)) {
                users.remove(user);
                return true;
            }
        }
        return false;
   }

    public boolean register(String name, String password) {
        for(String user : userFileLines) {
            String[] userAtr = user.split(" ");
            if(userAtr[0].equals(name)) {
                return false;
            }
        }

        User user = new User(name, String.valueOf(password.hashCode()), 0);
        users.add(user);

        String userLine = name + " " + password.hashCode() + " 0";
        userFileLines.add(userLine);
        saveUsers();

        return true;
    }

    public boolean edit(String name, String newName, String newPassword) {
        for(String user : userFileLines) {
            String[] userAtr = user.split(" ");
            if(userAtr[0].equals(newName)) {
                return false;
            }
        }

        for(User user: users) {
            if(user.getName().equals(name)) {
                user.setName(newName);
                user.setPassword(String.valueOf(newPassword.hashCode()));
            }
        }

        for(String user : userFileLines) {
            String[] userAtr = user.split(" ");
            if(userAtr[0].equals(name)) {
                String userLine = newName + " " + newPassword.hashCode() + " " + userAtr[2];
                userFileLines.remove(user);
                userFileLines.add(userLine);
            }
        }
        saveUsers();
        return true;
    }

    public void loadUsers() {
        try {
            userFileLines = Files.readAllLines(Paths.get(userFile));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void saveUsers() {
        try {
            Files.write(Paths.get(userFile), userFileLines);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
