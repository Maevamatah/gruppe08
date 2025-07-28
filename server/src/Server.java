import Administration.LoginManager;
import Administration.User;
import Game.Card.Trick;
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
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Server {
    public static LoginManager loginManager;
    public static Lobby lobby;
    private static int port = 10200;
    private static List<ClientHandler> connectedClients = new CopyOnWriteArrayList<>();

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
            System.out.println("Server started on port " + port);
            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("New client connected: " + socket.getInetAddress());
                ClientHandler handler = new ClientHandler(socket);
                connectedClients.add(handler);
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
        private String clientAddress;
        private User user;

        public ClientHandler(Socket socket) {
            this.socket = socket;
            this.clientAddress = socket.getInetAddress().toString();
        }

        public void sendMessage(String message) {
            if (out != null) {
                System.out.println("[" + clientAddress + "] Sending: " + message);
                out.println(message);
            }
        }

        @Override
        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                String message;
                while ((message = in.readLine()) != null) {
                    System.out.println("[" + clientAddress + "] Received: " + message);
                    processRequest(message);
                }
            } catch (IOException e) {
                System.out.println("[" + clientAddress + "] Connection closed");
            } finally {
                try {
                    connectedClients.remove(this);
                    if (user != null) {
                        handleDisconnect();
                    }
                    socket.close();
                    System.out.println("[" + clientAddress + "] Connection closed");
                } catch (IOException e) {
                    System.out.println("[" + clientAddress + "] Error closing connection: " + e.getMessage());
                }
            }
        }

        private void handleDisconnect() {
            Room room = Server.lobby.getRoomOfUser(user);
            if (room != null) {
                room.getChat().addMessage("System", user.getName() + " disconnected");
                broadcastRoomChat(room, "System", user.getName() + " disconnected");
                removePlayerFromRoom(room);
            }
        }

        private void removePlayerFromRoom(Room room) {
            for (int i = 0; i < room.getPlayers().length; i++) {
                if (room.getPlayers()[i] != null && room.getPlayers()[i].getUser().equals(user)) {
                    room.getPlayers()[i] = null;
                    break;
                }
            }
        }

        private void broadcastRoomChat(Room room, String sender, String message) {
            String chatMessage = "chatlog;" + "[" + sender + "] " + message;
            for (ClientHandler client : connectedClients) {
                Room clientRoom = Server.lobby.getRoomOfUser(client.user);
                if (clientRoom != null && clientRoom.equals(room)) {
                    client.sendMessage(chatMessage);
                }
            }
        }

        private void broadcastLobbyChat(String sender, String message) {
            String chatMessage = "chatlog;" + "[" + sender + "] " + message;
            for (ClientHandler client : connectedClients) {
                client.sendMessage(chatMessage);

            }
        }

        private User cookieCheck(String cookie) {
            if (cookie == null) return null;
            for (User user : Server.loginManager.getUsers()) {
                if (cookie.equals(user.getCookie())) {
                    this.user = user;
                    return user;
                }
            }
            return null;
        }

        private int getPlayerIndex(Room room, User user) {
            System.out.println("[" + clientAddress + "] Getting player index for user: " + user.getName());
            for (int i = 0; i < room.getPlayers().length; i++) {
                Player player = room.getPlayers()[i];
                System.out.println("[" + clientAddress + "] Player " + i + ": " + (player != null ? player.getUser().getName() : "null"));
                if (player != null && player.getUser().equals(user)) {
                    System.out.println("[" + clientAddress + "] Found user at index " + i);
                    return i;
                }
            }
            System.out.println("[" + clientAddress + "] User not found in room");
            return -1;
        }

        private Player getPlayer(Room room, User user) {
            for (Player p : room.getPlayers()) {
                if (p != null && p.getUser().equals(user)) {
                    return p;
                }
            }
            return null;
        }

        private String getSuit(String card) {
            return card.substring(card.length() - 1);
        }

        private int getRankIndex(String card) {
            String rank = card.substring(0, card.length() - 1);
            String[] ranks = {"6", "7", "8", "9", "10", "Banner", "Under", "Ober", "König"};
            for (int i = 0; i < ranks.length; i++) {
                if (ranks[i].equals(rank)) {
                    return i;
                }
            }
            return -1;
        }

        private boolean hasSuit(List<String> hand, String suit) {
            for (String c : hand) {
                if (getSuit(c).equals(suit)) {
                    return true;
                }
            }
            return false;
        }

        private boolean isValidPlay(Room room, Player player, String card) {
            if (room.getCurrentTrick().getCards().isEmpty()) {
                return true;
            }
            String ledSuit = getSuit(room.getCurrentTrick().getCards().get(0));
            if (hasSuit(player.getHand(), ledSuit)) {
                return getSuit(card).equals(ledSuit);
            }
            return true;
        }

        private boolean isHigher(String card, String winningCard, String ledSuit, String trumpSuit) {
            boolean cardIsTrump = getSuit(card).equals(trumpSuit);
            boolean winningIsTrump = getSuit(winningCard).equals(trumpSuit);
            if (cardIsTrump && !winningIsTrump) {
                return true;
            } else if (!cardIsTrump && winningIsTrump) {
                return false;
            } else if (cardIsTrump && winningIsTrump) {
                return getRankIndex(card) > getRankIndex(winningCard);
            } else if (getSuit(card).equals(ledSuit)) {
                return getRankIndex(card) > getRankIndex(winningCard);
            } else {
                return false;
            }
        }

        private int determineTrickWinner(Room room) {
            List<String> cards = room.getCurrentTrick().getCards();
            List<Integer> players = room.getCurrentTrick().getPlayerIndices();
            String ledSuit = getSuit(cards.get(0));
            String trumpSuit = room.getTrumpSuit();
            String winningCard = cards.get(0);
            int winningPlayer = players.get(0);
            for (int i = 1; i < 3; i++) {
                String card = cards.get(i);
                if (isHigher(card, winningCard, ledSuit, trumpSuit)) {
                    winningCard = card;
                    winningPlayer = players.get(i);
                }
            }
            return winningPlayer;
        }

        public void processRequest(String request) {
            String[] requestAtr = request.split(";");
            switch (requestAtr[0]) {
                case "login" -> handleLogin(requestAtr);
                case "register" -> handleRegister(requestAtr);
                case "logout" -> handleLogout(requestAtr);
                case "editProfile" -> handleEditProfile(requestAtr);
                case "createRoom" -> handleCreateRoom(requestAtr);
                case "deleteRoom" -> handleDeleteRoom(requestAtr);
                case "editRoom" -> handleEditRoom(requestAtr);
                case "joinRoom" -> handleJoinRoom(requestAtr);
                case "checkRoomOwner" -> handleCheckRoomOwner(requestAtr);
                case "roomDetails" -> handleRoomDetails(requestAtr);
                case "leaveRoom" -> handleLeaveRoom(requestAtr);
                case "getChat" -> handleGetChat(requestAtr);
                case "sendChat" -> handleSendChat(requestAtr);
                case "playerList" -> handlePlayerList(requestAtr);
                case "addBot" -> handleAddBot(requestAtr);
                case "getRooms" -> handleGetRooms(requestAtr);
                case "startGame" -> handleStartGame(requestAtr);
                case "setTrump" -> handleSetTrump(requestAtr);
                case "playCard" -> handlePlayCard(requestAtr);
                case "getGameState" -> handleGetGameState(requestAtr);
                case "getPlayerHand" -> handleGetPlayerHand(requestAtr);
                case "getPlayerInfo" -> handleGetPlayerInfo(requestAtr);
                case "getRoomPlayers" -> handleGetRoomPlayers(requestAtr);
                case "getLeaderboard" -> handleGetLeaderboard(requestAtr);
                case "getRoomDetails" -> handleGetRoomDetails(requestAtr);
                default -> {
                    System.out.println("[" + clientAddress + "] Unknown command: " + request);
                    sendMessage("error;commandNotFound");
                }
            }
        }

        private void handleGetRoomPlayers(String[] requestAtr) {
            if (requestAtr.length < 2) {
                sendMessage("error;missingCookie");
                return;
            }
            String cookie = requestAtr[1];
            User user = cookieCheck(cookie);
            if (user == null || !user.isLoggedIn()) {
                sendMessage("error;notLoggedIn");
                return;
            }

            Room room = Server.lobby.getRoomOfUser(user);
            if (room == null) {
                sendMessage("error;roomNotFound");
                return;
            }

            StringBuilder builder = new StringBuilder("roomPlayers");
            for (Player p : room.getPlayers()) {
                if (p == null) {
                    builder.append(";null");
                } else if (p.getUser() != null) {
                    builder.append(";").append(p.getUser().getName());
                } else {
                    builder.append(";Bot");
                }
            }

            sendMessage(builder.toString());
        }

        private void handleLogin(String[] requestAtr) {
            if (requestAtr.length < 3) {
                sendMessage("error;missingParameters");
                return;
            }
            String name = requestAtr[1];
            String password = requestAtr[2];
            System.out.println("[" + clientAddress + "] Login attempt for user: " + name);
            int code = Server.loginManager.login(name, password);
            if (code == 0) {
                sendMessage("error;wrongPassword");
            } else if (code == -1) {
                sendMessage("error;usernameNotFound");
            } else {
                for (User user : Server.loginManager.getUsers()) {
                    if (user.getName().equals(name)) {
                        this.user = user;
                        user.setLoggedIn(true);
                        Server.lobby.removePlayerByName(user.getName());
                        Server.lobby.addPlayer(new Player(user));
                        sendMessage("success;login;" + user.getCookie());
                        System.out.println("[" + clientAddress + "] User " + name + " logged in successfully");
                        return;
                    }
                }
                sendMessage("error;userNotFound");
            }
        }

        private void handleRegister(String[] requestAtr) {
            if (requestAtr.length < 3) {
                sendMessage("error;missingParameters");
                return;
            }
            String name = requestAtr[1];
            String password = requestAtr[2];
            System.out.println("[" + clientAddress + "] Registration attempt for user: " + name);
            if (Server.loginManager.register(name, password)) {
                sendMessage("success;register");
                System.out.println("[" + clientAddress + "] User " + name + " registered successfully");
            } else {
                sendMessage("error;usernameTaken");
            }
        }

        private void handleLogout(String[] requestAtr) {
            if (requestAtr.length < 2) {
                sendMessage("error;missingCookie");
                return;
            }
            String cookie = requestAtr[1];
            System.out.println("[" + clientAddress + "] Logout request for cookie: " + cookie);
            User user = cookieCheck(cookie);
            if (user == null) {
                sendMessage("error;cookieNotFound");
            } else {
                if (Server.loginManager.logout(user.getName())) {
                    user.setLoggedIn(false);
                    sendMessage("success;logout");
                    System.out.println("[" + clientAddress + "] User " + user.getName() + " logged out");
                } else {
                    sendMessage("error;userNotFound");
                }
            }
        }

        private void handleEditProfile(String[] requestAtr) {
            if (requestAtr.length < 4) {
                sendMessage("error;missingParameters");
                return;
            }
            String cookie = requestAtr[1];
            User user = cookieCheck(cookie);
            if (user == null) {
                sendMessage("error;cookieNotFound");
            } else {
                String newName = requestAtr[2];
                String newPassword = requestAtr[3];
                System.out.println("[" + clientAddress + "] Profile edit request from " + user.getName() + " to " + newName);
                if (Server.loginManager.edit(user.getName(), newName, newPassword)) {
                    sendMessage("success;editProfile");
                    System.out.println("[" + clientAddress + "] Profile updated successfully");
                } else {
                    sendMessage("error;usernameTaken");
                }
            }
        }

        private void handleCreateRoom(String[] requestAtr) {
            if (requestAtr.length < 3) {
                sendMessage("error;missingParameters");
                return;
            }
            String cookie = requestAtr[1];
            User user = cookieCheck(cookie);
            if (user == null) {
                sendMessage("error;cookieNotFound");
            } else {
                String name = requestAtr[2];
                System.out.println("[" + clientAddress + "] " + user.getName() + " creating room: " + name);
                Room newRoom = new Room(name);
                newRoom.addPlayer(new Player(user));

                // Add bots if specified
                if (requestAtr.length > 3) {
                    boolean bot1 = Boolean.parseBoolean(requestAtr[3]);
                    if (bot1) {
                        int difficulty1 = requestAtr.length > 4 ? Integer.parseInt(requestAtr[4]) : 1;
                        newRoom.addBot(difficulty1);
                    }
                }
                if (requestAtr.length > 5) {
                    boolean bot2 = Boolean.parseBoolean(requestAtr[5]);
                    if (bot2) {
                        int difficulty2 = requestAtr.length > 6 ? Integer.parseInt(requestAtr[6]) : 1;
                        newRoom.addBot(difficulty2);
                    }
                }

                Server.lobby.createRoom(newRoom);
                newRoom.getChat().addMessage("System", "Room created by " + user.getName());
                broadcastRoomChat(newRoom, "System", "Room created by " + user.getName());
                sendMessage("success;createRoom");
            }
        }

        private void handleGetRoomDetails(String[] requestAtr) {
            if (requestAtr.length < 3) {
                sendMessage("error;missingRoomName");
                return;
            }

            String cookie = requestAtr[1];
            String roomName = requestAtr[2];

            User user = cookieCheck(cookie);
            if (user == null) {
                sendMessage("error;cookieNotFound");
                return;
            }

            Room room = Server.lobby.getRoomByName(roomName);
            if (room == null) {
                sendMessage("error;roomNotFound");
                return;
            }

            StringBuilder response = new StringBuilder("roomDetails");
            for (Player p : room.getPlayers()) {
                if (p instanceof Bot) {
                    response.append(";Bot");
                } else if (p != null) {
                    User u = p.getUser();
                    if (u != null) {
                        response.append(";").append(u.getName());
                    }
                }
            }

            sendMessage(response.toString());
        }

        private void handleDeleteRoom(String[] requestAtr) {
            if (requestAtr.length < 2) {
                sendMessage("error;missingCookie");
                return;
            }
            String cookie = requestAtr[1];
            User user = cookieCheck(cookie);
            if (user == null) {
                sendMessage("error;cookieNotFound");
            } else {
                Room room = Server.lobby.getRoomOfUser(user);
                if (room == null) {
                    sendMessage("error;roomNotFound");
                } else if (room.getPlayerAmount() > 1) {
                    sendMessage("error;roomNotEmpty");
                } else {
                    System.out.println("[" + clientAddress + "] " + user.getName() + " deleting room: " + room.getName());
                    Server.lobby.getRooms().remove(room);
                    sendMessage("success;deleteRoom");
                }
            }
        }

        private void handleEditRoom(String[] requestAtr) {
            if (requestAtr.length < 3) {
                sendMessage("error;missingParameters");
                return;
            }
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
                    System.out.println("[" + clientAddress + "] " + user.getName() + " renaming room from " + room.getName() + " to " + name);
                    room.setName(name);
                    sendMessage("success;editRoom");
                }
            }
        }

        private void handleJoinRoom(String[] requestAtr) {
            if (requestAtr.length < 3) {
                sendMessage("error;missingParameters");
                return;
            }
            String cookie = requestAtr[1];
            User user = cookieCheck(cookie);
            if (user == null) {
                sendMessage("error;cookieNotFound");
            } else {
                Room currentRoom = Server.lobby.getRoomOfUser(user);
                if (currentRoom != null) {
                    sendMessage("error;alreadyJoined");
                    return;
                }

                String name = requestAtr[2];
                System.out.println("[" + clientAddress + "] " + user.getName() + " joining room: " + name);
                for (Room room : Server.lobby.getRooms()) {
                    if (room.getName().equals(name)) {
                        if (room.getPlayerAmount() >= 3) {
                            sendMessage("error;roomFull");
                            return;
                        }

                        room.addPlayer(new Player(user));
                        sendMessage("success;joinRoom");
                        room.getChat().addMessage("System", user.getName() + " joined the room");
                        broadcastRoomChat(room, "System", user.getName() + " joined the room");

                        // If room is now full (3 total players including bots), start the game automatically
                        if (room.getPlayerAmount() == 3) {
                            System.out.println("[" + clientAddress + "] Room is full, starting game automatically");
                            room.startGame();
                            
                            // Broadcast game started to all players
                            for (ClientHandler client : connectedClients) {
                                Room clientRoom = Server.lobby.getRoomOfUser(client.user);
                                if (clientRoom != null && clientRoom.equals(room)) {
                                    client.sendMessage("gameStarted");
                                    sendInitialGameState(client, room);
                                }
                            }
                        } else if (room.getGameState().equals("playing") || room.getGameState().equals("waiting_for_trump")) {
                            // If game is already in progress, send current state to the new player
                            System.out.println("[" + clientAddress + "] Game already in progress, sending current state to new player");
                            sendInitialGameState(this, room);
                        }

                        System.out.println("[" + clientAddress + "] " + user.getName() + " joined room successfully");
                        return;
                    }
                }
                sendMessage("error;roomNotFound");
            }
        }
        private String getGameStateMessage(Room room) {
            StringBuilder msg = new StringBuilder("gameState");
            // ... build game state string ...
            return msg.toString();
        }
        private void broadcastRoomMessage(Room room, String message) {
            for (ClientHandler client : connectedClients) {
                Room clientRoom = Server.lobby.getRoomOfUser(client.user);
                if (clientRoom != null && clientRoom.equals(room)) {
                    client.sendMessage(message);
                }
            }
        }

        private void handleCheckRoomOwner(String[] requestAtr) {
            if (requestAtr.length < 2) {
                sendMessage("error;missingCookie");
                return;
            }
            String cookie = requestAtr[1];
            User user = cookieCheck(cookie);
            if (user == null) {
                sendMessage("error;cookieNotFound");
            } else {
                Room room = Server.lobby.getRoomOfUser(user);
                System.out.println("[" + clientAddress + "] Checking room owner for user: " + user.getName());
                System.out.println("[" + clientAddress + "] Room found: " + (room != null));
                if (room != null) {
                    System.out.println("[" + clientAddress + "] Room players: " + Arrays.toString(room.getPlayers()));
                    System.out.println("[" + clientAddress + "] First player: " + (room.getPlayers()[0] != null ? room.getPlayers()[0].getUser().getName() : "null"));
                }
                if (room != null && room.getPlayers()[0] != null &&
                        room.getPlayers()[0].getUser().equals(user)) {
                    System.out.println("[" + clientAddress + "] User is room owner");
                    sendMessage("roomOwner");
                } else {
                    System.out.println("[" + clientAddress + "] User is not room owner");
                }
            }
        }

        private void handleRoomDetails(String[] requestAtr) {
            if (requestAtr.length < 3) {
                sendMessage("error;missingParameters");
                return;
            }

            String cookie = requestAtr[1];
            String roomName = requestAtr[2];

            User user = cookieCheck(cookie);
            if (user == null || !user.isLoggedIn()) {
                sendMessage("error;notLoggedIn");
                return;
            }

            Room room = Server.lobby.getRoomByName(roomName);
            if (room == null) {
                sendMessage("error;roomNotFound");
                return;
            }

            StringBuilder response = new StringBuilder("roomDetails");
            int botCounter = 1;

            for (Player p : room.getPlayers()) {
                if (p.getUser() != null) {
                    response.append(";").append(p.getUser().getName());
                } else {
                    response.append(";Bot Nr. ").append(botCounter++);
                }
            }

            sendMessage(response.toString());
        }

        private void handleLeaveRoom(String[] requestAtr) {
            if (requestAtr.length < 2) {
                sendMessage("error;missingCookie");
                return;
            }
            String cookie = requestAtr[1];
            User user = cookieCheck(cookie);
            if (user == null) {
                sendMessage("error;cookieNotFound");
            } else {
                Room room = Server.lobby.getRoomOfUser(user);
                if (room == null) {
                    sendMessage("error;roomNotFound");
                } else {
                    System.out.println("[" + clientAddress + "] " + user.getName() + " leaving room: " + room.getName());
                    for (Player player : room.getPlayers()) {
                        if (player != null && player.getUser().equals(user)) {
                            room.removePlayer(player);
                            room.getChat().addMessage("System", user.getName() + " left the room");
                            broadcastRoomChat(room, "System", user.getName() + " left the room");
                            sendMessage("success;leaveRoom");
                            return;
                        }
                    }
                }
            }
        }

        private void handleGetChat(String[] requestAtr) {
            if (requestAtr.length < 2) {
                sendMessage("error;missingCookie");
                return;
            }
            String cookie = requestAtr[1];
            User user = cookieCheck(cookie);
            if (user == null) {
                sendMessage("error;cookieNotFound");
            } else {
                Room room = Server.lobby.getRoomOfUser(user);
                List<String> chatlog;
                if (room == null) {
                    System.out.println("[" + clientAddress + "] " + user.getName() + " requesting lobby chat");
                    chatlog = Server.lobby.getChat().getChatLog();
                } else {
                    System.out.println("[" + clientAddress + "] " + user.getName() + " requesting room chat for " + room.getName());
                    chatlog = room.getChat().getChatLog();
                }
                StringBuilder message = new StringBuilder("chatlog");
                for (String line : chatlog) {
                    message.append(";").append(line);
                }
                sendMessage(message.toString());
            }
        }

        private void handleSendChat(String[] requestAtr) {
            if (requestAtr.length < 3) {
                sendMessage("error;missingParameters");
                return;
            }
            String cookie = requestAtr[1];
            User user = cookieCheck(cookie);
            if (user == null) {
                sendMessage("error;cookieNotFound");
            } else {
                Room room = Server.lobby.getRoomOfUser(user);
                String message = requestAtr[2];
                if (room == null) {
                    System.out.println("[" + clientAddress + "] " + user.getName() + " sent lobby chat: " + message);
                    Server.lobby.getChat().addMessage(user.getName(), message);
                    broadcastLobbyChat(user.getName(), message);
                } else {
                    System.out.println("[" + clientAddress + "] " + user.getName() + " sent room chat in " + room.getName() + ": " + message);
                    room.getChat().addMessage(user.getName(), message);
                    broadcastRoomChat(room, user.getName(), message);
                }
                sendMessage("success;sendChat");
            }
        }

        private void handlePlayerList(String[] requestAtr) {
            if (requestAtr.length < 2) {
                sendMessage("error;missingCookie");
                return;
            }

            String cookie = requestAtr[1];
            User user = cookieCheck(cookie);
            if (user == null || !user.isLoggedIn()) {
                sendMessage("error;notLoggedIn");
                return;
            }

            List<Player> players = Server.lobby.getPlayers();

            StringBuilder builder = new StringBuilder("playerList");
            for (Player p : players) {
                if (p != null && p.getUser() != null) {
                    builder.append(";").append(p.getUser().getName());
                }
            }

            sendMessage(builder.toString());
        }

        private void handleAddBot(String[] requestAtr) {
            if (requestAtr.length < 2) {
                sendMessage("error;missingCookie");
                return;
            }
            String cookie = requestAtr[1];
            User user = cookieCheck(cookie);
            if (user == null) {
                sendMessage("error;cookieNotFound");
            } else {
                Room room = Server.lobby.getRoomOfUser(user);
                if (room == null) {
                    sendMessage("error;roomNotFound");
                } else {
                    int difficulty = requestAtr.length > 2 ? Integer.parseInt(requestAtr[2]) : 1;
                    System.out.println("[" + clientAddress + "] " + user.getName() + " adding bot with difficulty " + difficulty + " to room " + room.getName());
                    if (room.addBot(difficulty)) {
                        sendMessage("success;addBot");
                    } else {
                        sendMessage("error;roomFull");
                    }
                }
            }
        }

        private void handleGetRooms(String[] requestAtr) {
            if (requestAtr.length < 2) {
                sendMessage("error;missingCookie");
                return;
            }
            String cookie = requestAtr[1];
            User user = cookieCheck(cookie);
            if (user == null) {
                sendMessage("error;cookieNotFound");
            } else {
                System.out.println("[" + clientAddress + "] " + user.getName() + " requested room list");
                StringBuilder builder = new StringBuilder("roomsList");
                for (Room room : Server.lobby.getRooms()) {
                    builder.append(";").append(room.getName()).append(";").append(room.getPlayerAmount());
                }
                sendMessage(builder.toString());
            }
        }

        private void handleStartGame(String[] requestAtr) {
            if (requestAtr.length < 2) {
                sendMessage("error;missingCookie");
                return;
            }
            String cookie = requestAtr[1];
            User user = cookieCheck(cookie);
            if (user == null) {
                sendMessage("error;cookieNotFound");
            } else {
                Room room = Server.lobby.getRoomOfUser(user);
                if (room == null) {
                    sendMessage("error;roomNotFound");
                } else {
                    System.out.println("[" + clientAddress + "] " + user.getName() + " attempting to start game in room " + room.getName());
                    if (room.startGame()) {
                        sendMessage("success;startGame");
                        System.out.println("[" + clientAddress + "] Game started successfully in room " + room.getName());
                    } else {
                        sendMessage("error;gameStartFailed");
                    }
                }
            }
        }
        private void handleGetLeaderboard(String[] requestAtr) {
            if (requestAtr.length < 2) {
                sendMessage("error;missingCookie");
                return;
            }

            String cookie = requestAtr[1];
            User user = cookieCheck(cookie);
            if (user == null || !user.isLoggedIn()) {
                sendMessage("error;notLoggedIn");
                return;
            }

            List<Player> players = Server.lobby.getPlayers();
            StringBuilder builder = new StringBuilder("leaderboard");

            for (Player p : players) {
                if (p.getUser() != null) {
                    builder.append(";").append(p.getUser().getName()).append(",").append(p.getUser().getWins());
                }
            }

            sendMessage(builder.toString());
        }

        private void handleSetTrump(String[] requestAtr) {
            if (requestAtr.length < 3) {
                sendMessage("error;missingParameters");
                return;
            }
            String cookie = requestAtr[1];
            User user = cookieCheck(cookie);
            if (user == null) {
                sendMessage("error;cookieNotFound");
            } else {
                Room room = Server.lobby.getRoomOfUser(user);
                if (room == null) {
                    sendMessage("error;roomNotFound");
                } else if (!room.getGameState().equals("waiting_for_trump")) {
                    sendMessage("error;notWaitingForTrump");
                } else if (room.getCurrentPlayerIndex() != getPlayerIndex(room, user)) {
                    sendMessage("error;notYourTurn");
                } else {
                    String suit = requestAtr[2];
                    if (!suit.equals("♠") && !suit.equals("♥") && !suit.equals("♦")) {
                        sendMessage("error;invalidSuit");
                    } else {
                        room.setTrumpSuit(suit);
                        room.setGameState("playing");
                        
                        // Broadcast updated game state to all players in the room
                        for (ClientHandler client : connectedClients) {
                            Room clientRoom = Server.lobby.getRoomOfUser(client.user);
                            if (clientRoom != null && clientRoom.equals(room)) {
                                // Send game state
                                StringBuilder msg = new StringBuilder("gameState");
                                msg.append(";").append(room.getCurrentPlayerIndex());
                                msg.append(";").append(room.getTrumpSuit() != null ? room.getTrumpSuit() : "null");
                                msg.append(";").append(room.getDeck().size());
                                for (int score : room.getScores()) {
                                    msg.append(";").append(score);
                                }
                                List<String> trickCards = room.getCurrentTrick().getCards();
                                for (int i = 0; i < 3; i++) {
                                    msg.append(";").append(i < trickCards.size() ? trickCards.get(i) : "null");
                                }
                                for (Player p : room.getPlayers()) {
                                    msg.append(";").append(p != null ? (p.getUser() != null ? p.getUser().getName() : "Bot") : "null");
                                }
                                client.sendMessage(msg.toString());
                            }
                        }
                        
                        // Handle bot moves if the next player is a bot
                        handleBotMoves(room);
                        
                        sendMessage("success;setTrump");
                    }
                }
            }
        }

        private void handlePlayCard(String[] requestAtr) {
            if (requestAtr.length < 3) {
                sendMessage("error;missingParameters");
                return;
            }
            String cookie = requestAtr[1];
            User user = cookieCheck(cookie);
            if (user == null) {
                sendMessage("error;cookieNotFound");
            } else {
                Room room = Server.lobby.getRoomOfUser(user);
                if (room == null) {
                    sendMessage("error;roomNotFound");
                } else if (!room.getGameState().equals("playing")) {
                    sendMessage("error;gameNotPlaying");
                } else if (room.getCurrentPlayerIndex() != getPlayerIndex(room, user)) {
                    sendMessage("error;notYourTurn");
                } else {
                    String card = requestAtr[2];
                    Player player = getPlayer(room, user);
                    if (player == null) {
                        sendMessage("error;playerNotFound");
                    } else if (!player.getHand().contains(card)) {
                        sendMessage("error;cardNotInHand");
                    } else if (!isValidPlay(room, player, card)) {
                        sendMessage("error;invalidPlay");
                    } else {
                        player.getHand().remove(card);
                        room.getCurrentTrick().addCard(room.getCurrentPlayerIndex(), card);
                        room.setCurrentPlayerIndex((room.getCurrentPlayerIndex() + 1) % 3);
                        if (room.getCurrentTrick().getCards().size() == 3) {
                            int winnerIndex = determineTrickWinner(room);
                            room.getScores()[winnerIndex]++;
                            room.setCurrentPlayerIndex(winnerIndex);
                            room.setCurrentTrick(new Trick());
                            room.setTricksPlayed(room.getTricksPlayed() + 1);
                            
                            System.out.println("[" + clientAddress + "] Trick completed. Tricks played: " + room.getTricksPlayed() + "/9");
                            
                            // Check if game is finished (9 tricks or all hands empty)
                            boolean allHandsEmpty = true;
                            System.out.println("[" + clientAddress + "] Checking hand sizes:");
                            for (int i = 0; i < room.getPlayers().length; i++) {
                                Player p = room.getPlayers()[i];
                                if (p != null) {
                                    System.out.println("[" + clientAddress + "] Player " + i + " (" + p.getUser().getName() + "): " + p.getHand().size() + " cards");
                                    if (!p.getHand().isEmpty()) {
                                        allHandsEmpty = false;
                                    }
                                }
                            }
                            
                            if (room.getTricksPlayed() == 9 || allHandsEmpty) {
                                System.out.println("[" + clientAddress + "] Game finished! Tricks: " + room.getTricksPlayed() + ", All hands empty: " + allHandsEmpty);
                                room.setGameState("finished");
                                int maxScore = 0;
                                List<Integer> winners = new ArrayList<>();
                                for (int i = 0; i < 3; i++) {
                                    if (room.getScores()[i] > maxScore) {
                                        maxScore = room.getScores()[i];
                                        winners.clear();
                                        winners.add(i);
                                    } else if (room.getScores()[i] == maxScore) {
                                        winners.add(i);
                                    }
                                }
                                StringBuilder msg = new StringBuilder("gameOver");
                                for (int w : winners) {
                                    msg.append(";").append(w);
                                }
                                
                                // Broadcast game over to all players in the room
                                for (ClientHandler client : connectedClients) {
                                    Room clientRoom = Server.lobby.getRoomOfUser(client.user);
                                    if (clientRoom != null && clientRoom.equals(room)) {
                                        client.sendMessage(msg.toString());
                                    }
                                }
                            }
                        }
                        
                        // Broadcast updated game state to all players in the room
                        for (ClientHandler client : connectedClients) {
                            Room clientRoom = Server.lobby.getRoomOfUser(client.user);
                            if (clientRoom != null && clientRoom.equals(room)) {
                                // Send game state
                                StringBuilder msg = new StringBuilder("gameState");
                                msg.append(";").append(room.getCurrentPlayerIndex());
                                msg.append(";").append(room.getTrumpSuit() != null ? room.getTrumpSuit() : "null");
                                msg.append(";").append(room.getDeck().size());
                                for (int score : room.getScores()) {
                                    msg.append(";").append(score);
                                }
                                List<String> trickCards = room.getCurrentTrick().getCards();
                                for (int i = 0; i < 3; i++) {
                                    msg.append(";").append(i < trickCards.size() ? trickCards.get(i) : "null");
                                }
                                for (Player p : room.getPlayers()) {
                                    msg.append(";").append(p != null ? (p.getUser() != null ? p.getUser().getName() : "Bot") : "null");
                                }
                                client.sendMessage(msg.toString());
                                
                                // Send player hand to the specific player
                                if (client.user != null && client.user.equals(user)) {
                                    Player currentPlayer = getPlayer(room, user);
                                    if (currentPlayer != null) {
                                        StringBuilder handMsg = new StringBuilder("playerHand");
                                        for (String handCard : currentPlayer.getHand()) {
                                            handMsg.append(";").append(handCard);
                                        }
                                        client.sendMessage(handMsg.toString());
                                        
                                        // Check if this player's hand is empty
                                        if (currentPlayer.getHand().isEmpty()) {
                                            System.out.println("[" + clientAddress + "] Player " + user.getName() + " hand is empty");
                                        }
                                    }
                                }
                            }
                        }
                        
                        // Handle bot moves if the next player is a bot
                        handleBotMoves(room);
                        
                        sendMessage("success;playCard");
                    }
                }
            }
        }

        private void handleGetGameState(String[] requestAtr) {
            if (requestAtr.length < 2) {
                sendMessage("error;missingCookie");
                return;
            }
            String cookie = requestAtr[1];
            User user = cookieCheck(cookie);
            if (user == null) {
                sendMessage("error;cookieNotFound");
            } else {
                Room room = Server.lobby.getRoomOfUser(user);
                if (room == null) {
                    sendMessage("error;roomNotFound");
                } else {
                    StringBuilder msg = new StringBuilder("gameState");
                    msg.append(";").append(room.getCurrentPlayerIndex());
                    msg.append(";").append(room.getTrumpSuit() != null ? room.getTrumpSuit() : "null");
                    msg.append(";").append(room.getDeck().size());
                    for (int score : room.getScores()) {
                        msg.append(";").append(score);
                    }
                    List<String> trickCards = room.getCurrentTrick().getCards();
                    for (int i = 0; i < 3; i++) {
                        msg.append(";").append(i < trickCards.size() ? trickCards.get(i) : "null");
                    }
                                for (Player p : room.getPlayers()) {
                msg.append(";").append(p != null ? (p.getUser() != null ? p.getUser().getName() : "Bot") : "null");
            }
                    sendMessage(msg.toString());
                }
            }
        }
                private void sendInitialGameState(ClientHandler client, Room room) {
            System.out.println("[" + clientAddress + "] Sending initial game state to " + (client.user != null ? client.user.getName() : "unknown"));
            System.out.println("[" + clientAddress + "] Room state: currentPlayer=" + room.getCurrentPlayerIndex() + ", trump=" + room.getTrumpSuit() + ", deckSize=" + room.getDeck().size());
            
            StringBuilder msg = new StringBuilder("gameState");
            msg.append(";").append(room.getCurrentPlayerIndex());
            msg.append(";").append(room.getTrumpSuit() != null ? room.getTrumpSuit() : "null");
            msg.append(";").append(room.getDeck().size());
            for (int score : room.getScores()) {
                msg.append(";").append(score);
            }
            for (int i = 0; i < 3; i++) {
                msg.append(";").append("null"); // Initially no cards played
            }
            for (Player p : room.getPlayers()) {
                msg.append(";").append(p != null ? (p.getUser() != null ? p.getUser().getName() : "Bot") : "null");
            }
            client.sendMessage(msg.toString());

            // Send each player their hand
            if (client.user != null) {
                Player currentPlayer = getPlayer(room, client.user);
                if (currentPlayer != null) {
                    StringBuilder handMsg = new StringBuilder("playerHand");
                    for (String handCard : currentPlayer.getHand()) {
                        handMsg.append(";").append(handCard);
                    }
                    client.sendMessage(handMsg.toString());
                    System.out.println("[" + clientAddress + "] Sent hand with " + currentPlayer.getHand().size() + " cards to " + client.user.getName());
                } else {
                    System.out.println("[" + clientAddress + "] Could not find player for user: " + client.user.getName());
                    // Send empty hand if player not found
                    client.sendMessage("playerHand");
                }
            }
        }

        // Helper method to handle bot moves and chain them properly
        private void handleBotMoves(Room room) {
            // Keep processing bot moves until it's a human player's turn or game is over
            int maxIterations = 20; // Increased to handle more complex scenarios
            int iterations = 0;
            
            while (room.isCurrentPlayerBot() && !room.getGameState().equals("finished") && iterations < maxIterations) {
                System.out.println("[" + clientAddress + "] Current player is a bot, handling bot move. Iteration: " + iterations);
                System.out.println("[" + clientAddress + "] Current player index: " + room.getCurrentPlayerIndex() + ", Game state: " + room.getGameState());
                
                // Store current state before bot move
                int currentPlayerBefore = room.getCurrentPlayerIndex();
                String gameStateBefore = room.getGameState();
                int tricksPlayedBefore = room.getTricksPlayed();
                
                room.handleBotMove();
                iterations++;
                
                // Check if the bot move actually changed anything meaningful
                // We should continue if:
                // 1. Current player is still a bot, OR
                // 2. A trick was completed (tricksPlayed increased), OR
                // 3. Game state changed
                boolean shouldContinue = room.isCurrentPlayerBot() || 
                                       room.getTricksPlayed() > tricksPlayedBefore ||
                                       !gameStateBefore.equals(room.getGameState());
                
                if (!shouldContinue) {
                    System.out.println("[" + clientAddress + "] Bot move didn't change state meaningfully, breaking loop");
                    break;
                }
                
                // Broadcast the bot's move to all players
                for (ClientHandler client : connectedClients) {
                    Room clientRoom = Server.lobby.getRoomOfUser(client.user);
                    if (clientRoom != null && clientRoom.equals(room)) {
                        // Send updated game state after bot move
                        StringBuilder msg = new StringBuilder("gameState");
                        msg.append(";").append(room.getCurrentPlayerIndex());
                        msg.append(";").append(room.getTrumpSuit() != null ? room.getTrumpSuit() : "null");
                        msg.append(";").append(room.getDeck().size());
                        for (int score : room.getScores()) {
                            msg.append(";").append(score);
                        }
                        List<String> trickCards = room.getCurrentTrick().getCards();
                        for (int i = 0; i < 3; i++) {
                            msg.append(";").append(i < trickCards.size() ? trickCards.get(i) : "null");
                        }
                        for (Player p : room.getPlayers()) {
                            msg.append(";").append(p != null ? (p.getUser() != null ? p.getUser().getName() : "Bot") : "null");
                        }
                        client.sendMessage(msg.toString());
                        
                        // Send player hand to the specific player if they have one
                        if (client.user != null) {
                            Player currentPlayer = getPlayer(room, client.user);
                            if (currentPlayer != null && !currentPlayer.getHand().isEmpty()) {
                                StringBuilder handMsg = new StringBuilder("playerHand");
                                for (String handCard : currentPlayer.getHand()) {
                                    handMsg.append(";").append(handCard);
                                }
                                client.sendMessage(handMsg.toString());
                            }
                        }
                    }
                }
                
                // Small delay to prevent infinite loops
                try {
                    Thread.sleep(200); // Increased delay
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            
            if (iterations >= maxIterations) {
                System.out.println("[" + clientAddress + "] Warning: Bot move handling reached max iterations");
            } else {
                System.out.println("[" + clientAddress + "] Bot move handling completed after " + iterations + " iterations");
            }
        }



        private void handleGetPlayerHand(String[] requestAtr) {
            if (requestAtr.length < 2) {
                sendMessage("error;missingCookie");
                return;
            }
            String cookie = requestAtr[1];
            User user = cookieCheck(cookie);
            if (user == null) {
                sendMessage("error;cookieNotFound");
            } else {
                Room room = Server.lobby.getRoomOfUser(user);
                if (room == null) {
                    sendMessage("error;roomNotFound");
                } else {
                    Player currentPlayer = getPlayer(room, user);
                    if (currentPlayer != null) {
                        StringBuilder msg = new StringBuilder("playerHand");
                        for (String handCard : currentPlayer.getHand()) {
                            msg.append(";").append(handCard);
                        }
                        sendMessage(msg.toString());
                    } else {
                        sendMessage("error;playerNotFound");
                    }
                }
            }
        }

        private void handleGetPlayerInfo(String[] requestAtr) {
            if (requestAtr.length < 2) {
                sendMessage("error;missingCookie");
                return;
            }
            String cookie = requestAtr[1];
            User user = cookieCheck(cookie);
            if (user == null) {
                sendMessage("error;cookieNotFound");
            } else {
                Room room = Server.lobby.getRoomOfUser(user);
                if (room == null) {
                    sendMessage("error;roomNotFound");
                } else {
                    int playerIndex = getPlayerIndex(room, user);
                    System.out.println("[" + clientAddress + "] Player info request for " + user.getName() + ", playerIndex=" + playerIndex);
                    if (playerIndex != -1) {
                        sendMessage("playerInfo;" + user.getName() + ";" + playerIndex);
                        System.out.println("[" + clientAddress + "] Sent player info: " + user.getName() + " is player " + playerIndex);
                    } else {
                        sendMessage("error;playerNotFound");
                        System.out.println("[" + clientAddress + "] Player not found in room");
                    }
                }
            }
        }
    }
}