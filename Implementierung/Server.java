public class Server {
    private LoginManager loginManager;


    //methods:

    public Server() {
        loginManager = new LoginManager();
    }

    public String processRequest(String request) {
        String[] parts = request.split(";");
        String command = parts[0];

        switch (command) {
            case "register":
                return loginManager.register(parts[1], parts[2]) ? "OK" : "FAIL";
            case "login":
                return loginManager.login(parts[1], parts[2]) ? "OK" : "FAIL";
            case "logout":
                return loginManager.logout(parts[1]) ? "OK" : "FAIL";
            case "edit":
                return loginManager.edit(parts[1], parts[2]) ? "OK" : "FAIL";
            default:
                return "UNKNOWN COMMAND";
        }
    }

    public static void main(String[] args) {
        Server server = new Server();
        //System.out.println(server.processRequest("register;Shabnam;1234"));
        System.out.println(server.processRequest("login;Shabnam;1987"));
        //System.out.println(server.processRequest("logout;Shabnam"));
        //System.out.println(server.processRequest("edit;1234;1987"));
    }
}
