import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class Server {
    private static final int PORT = 2525;
    private static final GameManager GAME = GameManager.getInstance(); // Singleton
    private static final Map<String, ClientHandler> players = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        System.out.println("Dice Game Server (Assignment 1) listening on " + PORT);
        try (ServerSocket server = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = server.accept();
                new ClientHandler(socket).start();
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    static synchronized String play(String name, int bet) {
        int chips = GAME.getChips(name);
        if (bet <= 0 || bet > chips) return "ERROR Bet must be between 1 and your chips (" + chips + ").";
        GAME.setChips(name, chips - bet);
        int p1 = 1 + new Random().nextInt(6);
        int p2 = 1 + new Random().nextInt(6);
        int s1 = 1 + new Random().nextInt(6);
        int s2 = 1 + new Random().nextInt(6);
        int result = GAME.getStrategy().compare(p1,p2,s1,s2);
        if (result > 0) GAME.setChips(name, GAME.getChips(name) + bet * 2);
        else if (result == 0) GAME.setChips(name, GAME.getChips(name) + bet);
        String outcome = result > 0 ? "YOU WIN" : result < 0 ? "YOU LOSE" : "DRAW";
        return "RESULT Your dice: " + p1 + "," + p2 + " | Server dice: " + s1 + "," + s2
                + " | " + outcome + " | Chips: " + GAME.getChips(name);
    }

    static class ClientHandler extends Thread {
        private final Socket socket;
        private String name;
        private PrintWriter out;
        ClientHandler(Socket socket) { this.socket = socket; }
        public void run() {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                 PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)) {
                out = writer;
                out.println("WELCOME Enter name with: NAME yourName");
                String line;
                while ((line = in.readLine()) != null) {
                    String[] parts = line.trim().split("\\\\s+", 3);
                    if (parts.length == 0) continue;
                    if (parts[0].equalsIgnoreCase("NAME") && parts.length >= 2) {
                        name = parts[1];
                        players.put(name, this);
                        GAME.initPlayer(name);
                        out.println("INFO Welcome " + name + ". Starting chips: " + GAME.getChips(name));
                    } else if (parts[0].equalsIgnoreCase("BET") && parts.length >= 2 && name != null) {
                        try { out.println(play(name, Integer.parseInt(parts[1]))); }
                        catch (NumberFormatException ex) { out.println("ERROR Bet must be a number."); }
                    } else if (parts[0].equalsIgnoreCase("CHIPS") && name != null) {
                        out.println("INFO Chips: " + GAME.getChips(name));
                    } else out.println("ERROR Unknown command. Use NAME, BET, CHIPS.");
                }
            } catch (IOException e) {
                System.out.println("Client disconnected.");
            } finally {
                if (name != null) players.remove(name, this);
                try { socket.close(); } catch (IOException ignored) {}
            }
        }
    }
}


class GameManager {
    private static final GameManager INSTANCE = new GameManager();
    private final Map<String,Integer> chips = new HashMap<>();
    private DiceStrategy strategy = new LeopardStrategy();
    private GameManager() {}
    public static GameManager getInstance() { return INSTANCE; }
    synchronized void initPlayer(String name) { chips.putIfAbsent(name,100); }
    synchronized int getChips(String name) { return chips.getOrDefault(name,100); }
    synchronized void setChips(String name,int value) { chips.put(name,value); }
    DiceStrategy getStrategy() { return strategy; }
    void setStrategy(DiceStrategy strategy) { this.strategy = strategy; }
}
interface DiceStrategy { int compare(int a,int b,int c,int d); }
class LeopardStrategy implements DiceStrategy {
    public int compare(int a,int b,int c,int d) {
        boolean playerLeopard = a == b, serverLeopard = c == d;
        if (playerLeopard && !serverLeopard) return 1;
        if (!playerLeopard && serverLeopard) return -1;
        int playerSum = a+b, serverSum = c+d;
        return Integer.compare(playerSum,serverSum);
    }
}
