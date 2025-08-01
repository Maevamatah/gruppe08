package Administration;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles user authentication and account management logic.
 * Provides methods to register, login, logout and edit user data.
 * User data is persisted in a local text file.
 */
public class LoginManager {
    private final List<User> users;
    private List<String> userFileLines;
    private static String userFile;

    /**
     * Constructs the LoginManager and loads users from the user file.
     * Creates the file if it doesn't exist yet.
     */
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

    /**
     * Returns a list of currently logged-in users.
     * @return list of active users
     */
    public List<User> getUsers() {
        return users;
    }

    /**
     * Attempts to log in a user with the given credentials.
     *
     * @param name username
     * @param password plain-text password
     * @return 1 if success, 0 if wrong password, -1 if user not found
     */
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

   /**
     * Logs out a user and removes them from the active user list.
     * @param name name of the user to logout
     * @return true if successfully removed, false otherwise
    */
   public boolean logout(String name) {
        for(User user : users) {
            if(user.getName().equals(name)) {
                users.remove(user);
                return true;
            }
        }
        return false;
   }

    /**
     * Registers a new user with the given name and password.
     * Prevents duplicate usernames.
     *
     * @param name username to register
     * @param password plain-text password
     * @return true if registration successful, false if username already exists
     */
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

    /**
     * Edits an existing user's credentials.
     * Prevents renaming to an already existing username.
     *
     * @param name existing username
     * @param newName new username
     * @param newPassword new plain-text password
     * @return true if update successful, false if new name already taken
     */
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

    /**
     * Loads users from the user data file into memory.
     */
    public void loadUsers() {
        try {
            userFileLines = Files.readAllLines(Paths.get(userFile));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Saves current user data (userFileLines) back to disk.
     */
    public void saveUsers() {
        try {
            Files.write(Paths.get(userFile), userFileLines);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
