import java.io.*;
import java.net.*;

public class Client {
    private static final String HOST = "localhost";
    private static final int PORT = 2525;
    public static void main(String[] args) {
        try {
            Socket socket = new Socket(HOST,PORT);
            GameGUI gui = new GameGUI(socket);
            gui.setVisible(true);
        } catch (IOException e) {
            System.err.println("Cannot connect to server: " + e.getMessage());
        }
    }
}
