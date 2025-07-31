package mainapp;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NetworkManager {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int SERVER_PORT = 10200;

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private ExecutorService executor;
    private boolean connected = false;
    private String currentCookie = null;
    private MessageListener messageListener;
    private static NetworkManager instance;

    public NetworkManager() {
        executor = Executors.newSingleThreadExecutor();
        instance = this;
    }

    public static NetworkManager getInstance() {
        if (instance == null) {
            instance = new NetworkManager();
        }
        return instance;
    }

    public boolean connect() {
        try {
            socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            connected = true;
            startListening();
            return true;
        } catch (IOException e) {
            System.err.println("Failed to connect to server: " + e.getMessage());
            return false;
        }
    }

    public void disconnect() {
        connected = false;
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
            if (executor != null) {
                executor.shutdown();
            }
        } catch (IOException e) {
            System.err.println("Error closing socket: " + e.getMessage());
        }
    }

    private void startListening() {
        executor.submit(() -> {
            try {
                String message;
                while (connected && (message = in.readLine()) != null) {
                    System.out.println("Received from server: " + message);
                    if (messageListener != null) {
                        messageListener.onMessageReceived(message);
                    }
                }
            } catch (IOException e) {
                if (connected) {
                    System.err.println("Connection lost: " + e.getMessage());
                    disconnect();
                }
            }
        });
    }

    public void setMessageListener(MessageListener listener) {
        this.messageListener = listener;
    }

    public void sendMessage(String message) {
        if (!connected || out == null) {
            System.err.println("Cannot send message - not connected");
            return;
        }
        try {
            out.println(message);
            System.out.println("Sent to server: " + message);
        } catch (Exception e) {
            System.err.println("Error sending message: " + e.getMessage());
            disconnect();
        }
    }

    // Authentication methods
    public void login(String username, String password) {
        sendMessage("login;" + username + ";" + password);
    }

    public void register(String username, String password) {
        sendMessage("register;" + username + ";" + password);
    }

    public void logout() {
        if (currentCookie != null) {
            sendMessage("logout;" + currentCookie);
            currentCookie = null;
        }
    }

    // Room management
    public void createRoom(String roomName) {
        sendMessage("createRoom;" + currentCookie + ";" + roomName);
    }

    public void addBot(int difficulty) {
        sendMessage("addBot;" + currentCookie + ";" + difficulty);
    }

    public void joinRoom(String roomName) {
        sendMessage("joinRoom;" + currentCookie + ";" + roomName);
    }

    public void leaveRoom() {
        sendMessage("leaveRoom;" + currentCookie);
    }

    public void getRoomDetails(String roomName) { sendMessage("getRoomDetails;" + currentCookie + ";" + roomName);}

    public void editRoom(String roomName) {sendMessage("editRoom;" + currentCookie + ";" + roomName);}

    public void deleteRoom() { sendMessage("deleteRoom;" + currentCookie);}

    public void removePlayer(String playerName) { sendMessage("removePlayer;" + currentCookie);}

    // Game methods
    public void startGame() {
        sendMessage("startGame;" + currentCookie);
    }

    public void playCard(String card) {
        sendMessage("playCard;" + currentCookie + ";" + card);
    }

    public void setTrump(String trumpCard) {
        sendMessage("setTrump;" + currentCookie + ";" + trumpCard);
    }

    public void getGameState() {
        sendMessage("getGameState;" + currentCookie);
    }

    public void getPlayerHand() {
        sendMessage("getPlayerHand;" + currentCookie);
    }

    // Chat methods
    public void sendChatMessage(String message) {
        sendMessage("sendChat;" + currentCookie + ";" + message);
    }

    public void getChat() {
        sendMessage("getChat;" + currentCookie);
    }

    public void getRooms() {
        sendMessage("getRooms;" + currentCookie);
    }

    // Utility methods
    public void setCookie(String cookie) {
        this.currentCookie = cookie;
    }

    public String getCookie() {
        return currentCookie;
    }

    public boolean isConnected() {
        return connected;
    }

    public static String[] parseMessage(String message) {
        return message.split(";");
    }

    public static boolean isSuccess(String message) {
        return message.startsWith("success;");
    }

    public static boolean isError(String message) {
        return message.startsWith("error;");
    }

    public static String getErrorType(String message) {
        if (isError(message)) {
            String[] parts = parseMessage(message);
            return parts.length > 1 ? parts[1] : "unknown";
        }
        return null;
    }

    public interface MessageListener {
        void onMessageReceived(String message);
    }
}