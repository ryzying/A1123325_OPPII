import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

public class GameGUI extends JFrame {
    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;
    private final JTextArea messages = new JTextArea(12,35);
    private final JTextField nameField = new JTextField("Player",10);
    private final JSpinner betSpinner = new JSpinner(new SpinnerNumberModel(10,1,100,1));
    private final JButton login = new JButton("Join");
    private final JButton bet = new JButton("下注 / 擲骰");
    private final JButton chips = new JButton("查詢籌碼");

    public GameGUI(Socket socket) throws IOException {
        super("Network Dice Game");
        this.socket=socket;
        in=new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out=new PrintWriter(socket.getOutputStream(),true);
        messages.setEditable(false);
        JPanel top=new JPanel(); top.add(new JLabel("玩家名稱")); top.add(nameField); top.add(login);
        JPanel bottom=new JPanel(); bottom.add(new JLabel("下注金額")); bottom.add(betSpinner); bottom.add(bet); bottom.add(chips);
        add(top,BorderLayout.NORTH); add(new JScrollPane(messages),BorderLayout.CENTER); add(bottom,BorderLayout.SOUTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); pack(); setLocationRelativeTo(null);
        login.addActionListener(e -> send("NAME "+nameField.getText().trim()));
        bet.addActionListener(e -> send("BET "+betSpinner.getValue()));
        chips.addActionListener(e -> send("CHIPS"));
        new Thread(this::readMessages).start();
    }
    private void send(String s) { out.println(s); }
    private void readMessages() {
        try { String line; while((line=in.readLine())!=null) {
            final String msg = line;
            SwingUtilities.invokeLater(() -> messages.append(msg+"\n"));
        }} catch(IOException e) { SwingUtilities.invokeLater(() -> messages.append("Connection closed.\n")); }
    }
}
