import Administration.LoginManager;
import Administration.User;
import Game.Lobby;
import Game.Players.Bot;
import Game.Players.Player;
import Game.Room;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class Server {
    public static LoginManager loginManager;
    public static Lobby lobby;
    private static int port = 10200;

    public static void main(String[] args) {
        init();
    }

    public Server() {

    }

    public static void init() {
        loginManager = new LoginManager();
        lobby = new Lobby();

        try {
            ServerSocket serverSocket = new ServerSocket(port);
            while(true) {
                Socket socket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(socket);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    static class ClientHandler implements Runnable {
        private final Socket socket;
        private PrintWriter out;
        private BufferedReader in;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void sendMessage(String message) {
            if(out != null) {
                out.println(message);
            }
        }

        @Override
        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                String message;
                while((message = in.readLine()) != null) {
                    processRequest(message);
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            } finally {
                try {
                    socket.close();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }

        private User cookieCheck(String cookie) {
            List<User> users = Server.loginManager.getUsers();
            for(User user : users) {
                if(user.getCookie().equals(cookie)) {
                    return user;
                }
            }
            return null;
        }

        public void processRequest(String request) {
            String[] requestAtr = request.split(";");

            switch (requestAtr[0]) {
                case "login" -> {
                    String name = requestAtr[1];
                    String password = requestAtr[2];
                    int code = Server.loginManager.login(name, password);
                    if (code == 0) {
                        sendMessage("error;wrongPassword");
                    } else if (code == -1) {
                        sendMessage("error;usernameNotFound");
                    } else {
                        sendMessage("success;login");
                    }
                }
                case "register" -> {
                    String name = requestAtr[1];
                    String password = requestAtr[2];
                    if (Server.loginManager.register(name, password)) {
                        sendMessage("success;register");
                    } else {
                        sendMessage("error;usernameTaken");
                    }
                }
                case "logout" -> {
                    String cookie = requestAtr[1];
                    User user = cookieCheck(cookie);
                    if (user == null) {
                        sendMessage("error;cookieNotFound");
                    } else {
                        if (Server.loginManager.logout(user.getName())) {
                            sendMessage("success;logout");
                        } else {
                            sendMessage("error;userNotFound");
                        }
                    }
                }
                case "editProfile" -> {
                    String cookie = requestAtr[1];
                    User user = cookieCheck(cookie);
                    if (user == null) {
                        sendMessage("error;cookieNotFound");
                    } else {
                        String newName = requestAtr[2];
                        String newPassword = requestAtr[3];
                        if (Server.loginManager.edit(user.getName(), newName, newPassword)) {
                            sendMessage("success;editProfile");
                        } else {
                            sendMessage("error;usernameTaken");
                        }
                    }
                }
                case "createRoom" -> {
                    String cookie = requestAtr[1];
                    User user = cookieCheck(cookie);
                    if (user == null) {
                        sendMessage("error;cookieNotFound");
                    } else {
                        String name = requestAtr[2];
                        Server.lobby.createRoom(new Room(name));
                        sendMessage("success;createRoom");
                    }
                }
                case "deleteRoom" -> {
                    String cookie = requestAtr[1];
                    User user = cookieCheck(cookie);
                    if (user == null) {
                        sendMessage("error;cookieNotFound");
                    } else {
                        Room room = Server.lobby.getRoomOfUser(user);
                        if (room.getPlayerAmount() == 1) {
                            Server.lobby.getRooms().remove(room);
                            sendMessage("success;deleteRoom");
                        } else {
                            sendMessage("error;roomNotEmpty");
                        }
                    }
                }
                case "editRoom" -> {
                    String cookie = requestAtr[1];
                    User user = cookieCheck(cookie);
                    if (user == null) {
                        sendMessage("error;cookieNotFound");
                    } else {
                        String name = requestAtr[2];
                        Room room = Server.lobby.getRoomOfUser(user);
                        if (room == null) {
                            sendMessage("error;roomNotFound");
                        } else {
                            room.setName(name);
                            sendMessage("success;editRoom");
                        }
                    }
                }
                case "joinRoom" -> {
                    String cookie = requestAtr[1];
                    User user = cookieCheck(cookie);
                    if (user == null) {
                        sendMessage("error;cookieNotFound");
                    } else {
                        Room room = Server.lobby.getRoomOfUser(user);
                        if (room == null) {
                            String name = requestAtr[2];
                            for (Room r : Server.lobby.getRooms()) {
                                if (r.getName().equals(name)) {
                                    r.addPlayer(new Player(user));
                                    sendMessage("success;joinRoom");
                                    return;
                                }
                            }
                            sendMessage("error;roomNotFound");
                        } else {
                            sendMessage("error;alreadyJoined");
                        }
                    }
                }
                case "roomDetails" -> {
                    String cookie = requestAtr[1];
                    User user = cookieCheck(cookie);
                    if (user == null) {
                        sendMessage("error;cookieNotFound");
                    } else {
                        String name = requestAtr[2];
                        for (Room r : Server.lobby.getRooms()) {
                            if (r.getName().equals(name)) {
                                Player[] players = r.getPlayers();
                                StringBuilder builder = new StringBuilder("roomDetails");
                                for (Player p : players) {
                                    builder.append(";").append(p.getUser().getName());
                                }
                                sendMessage(builder.toString());
                                return;
                            }
                        }
                        sendMessage("error roomNotFound");
                    }
                }
                case "leaveRoom" -> {
                    String cookie = requestAtr[1];
                    User user = cookieCheck(cookie);
                    if (user == null) {
                        sendMessage("error;cookieNotFound");
                    } else {
                        Room room = Server.lobby.getRoomOfUser(user);
                        if (room == null) {
                            sendMessage("error;roomNotFound");
                        } else {
                            for (Player player : room.getPlayers()) {
                                if (player.getUser().getName().equals(user.getName())) {
                                    room.removePlayer(player);
                                    sendMessage("success;leaveRoom");
                                    return;
                                }
                            }
                        }
                    }
                }
                case "getChat" -> {
                    String cookie = requestAtr[1];
                    User user = cookieCheck(cookie);
                    if (user == null) {
                        sendMessage("error;cookieNotFound");
                    } else {
                        Room room = Server.lobby.getRoomOfUser(user);
                        List<String> chatlog;
                        if (room == null) {
                            chatlog = Server.lobby.getChat().getChatLog();
                        } else {
                            chatlog = room.getChat().getChatLog();
                        }
                        StringBuilder message = new StringBuilder("chatlog");
                        for (String line : chatlog) {
                            message.append(";").append(line);
                        }
                        sendMessage(message.toString());
                    }
                }
                case "sendChat" -> {
                    String cookie = requestAtr[1];
                    User user = cookieCheck(cookie);
                    if (user == null) {
                        sendMessage("error;cookieNotFound");
                    } else {
                        Room room = Server.lobby.getRoomOfUser(user);
                        String message = requestAtr[2];
                        if (room == null) {
                            Server.lobby.getChat().addMessage(user.getName(), message);
                        } else {
                            room.getChat().addMessage(user.getName(), message);
                        }
                        sendMessage("success;sendChat");
                    }
                }
                case "playerList" -> {
                    String cookie = requestAtr[1];
                    User user = cookieCheck(cookie);
                    if (user == null) {
                        sendMessage("error;cookieNotFound");
                    } else {
                        List<String> players = new ArrayList<>();
                        for (User u : Server.loginManager.getUsers()) {
                            players.add(u.getName());
                        }
                        StringBuilder builder = new StringBuilder("playerList");
                        for (String string : players) {
                            builder.append(" ").append(string);
                        }
                        sendMessage(builder.toString());
                    }
                }
                case "addBot" -> {
                    String cookie = requestAtr[1];
                    User user = cookieCheck(cookie);
                    if (user == null) {
                        sendMessage("error;cookieNotFound");
                    } else {
                        Room room = Server.lobby.getRoomOfUser(user);
                        if (room == null) {
                            sendMessage("error;roomNotFound");
                        } else {
                            room.addBot(new Bot(room));
                            sendMessage("success;addBot");
                        }
                    }
                }
                default -> sendMessage("error;commandNotFound");
            }
        }
    }

}

/*
Client Side:

String serverAddress = "localhost";
int port = 12345;

try (Socket socket = new Socket(serverAddress, port)) {
    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
    BufferedReader console = new BufferedReader(new InputStreamReader(System.in));

    // Thread to read server messages
    new Thread(() -> {
        try {
            String serverMessage;
            while ((serverMessage = in.readLine()) != null) {
                System.out.println(serverMessage);
            }
        } catch (IOException e) {
            System.out.println("Disconnected from server.");
        }
    }).start();

    String userInput;
    while ((userInput = console.readLine()) != null) {
        out.println(userInput);
        if ("exit".equalsIgnoreCase(userInput)) break;
    }

} catch (IOException e) {
    e.printStackTrace();
}
 */