import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

public class GameGUI extends JFrame {
    private final BufferedReader in; private final PrintWriter out;
    private final JTextArea messages=new JTextArea(14,40);
    private final JTextField name=new JTextField("Player",10), chat=new JTextField(18);
    private final JSpinner betValue=new JSpinner(new SpinnerNumberModel(10,1,100,1));
    public GameGUI(Socket socket,boolean extended)throws IOException{
        super("Network Dice Game - Extended");
        in=new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out=new PrintWriter(socket.getOutputStream(),true);messages.setEditable(false);
        JPanel north=new JPanel();north.add(new JLabel("Name"));north.add(name);JButton join=new JButton("Join");north.add(join);
        JPanel south=new JPanel();south.add(new JLabel("Bet"));south.add(betValue);
        JButton bet=new JButton("Roll / Bet"),rank=new JButton("排行榜 RANK"),say=new JButton("送出 SAY");
        south.add(bet);south.add(rank);south.add(chat);south.add(say);
        add(north,BorderLayout.NORTH);add(new JScrollPane(messages),BorderLayout.CENTER);add(south,BorderLayout.SOUTH);
        join.addActionListener(e->send("NAME "+name.getText().trim()));
        bet.addActionListener(e->send("BET "+betValue.getValue()));
        rank.addActionListener(e->send("RANK"));
        say.addActionListener(e->send("SAY "+chat.getText()));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);pack();setLocationRelativeTo(null);
        new Thread(()->{try{String line;while((line=in.readLine())!=null){final String msg=line;SwingUtilities.invokeLater(()->messages.append(msg+"\n"));}}catch(IOException ex){SwingUtilities.invokeLater(()->messages.append("Connection closed\n"));}}).start();
    }
    private void send(String s){out.println(s);}
}
