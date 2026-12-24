import java.io.*;
import java.net.*;

public class Client {
    private static final String HOST="localhost";
    private static final int PORT=2525;
    public static void main(String[] args){
        try{GameGUI gui=new GameGUI(new Socket(HOST,PORT),true);gui.setVisible(true);}
        catch(IOException e){System.err.println("Cannot connect: "+e.getMessage());}
    }
}
