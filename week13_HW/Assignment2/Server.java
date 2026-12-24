import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

// Assignment 2: Factory + Observer + Command + inherited Singleton/Strategy ideas
public class Server {
    private static final int PORT=2525;
    private static final GameService SERVICE=GameService.getInstance();
    private static final Map<String,ClientHandler> clients=new ConcurrentHashMap<>();
    public static void main(String[] args) {
        System.out.println("Dice Game Server (Assignment 2) listening on "+PORT);
        try(ServerSocket server=new ServerSocket(PORT)) {
            while(true) new ClientHandler(server.accept()).start();
        } catch(IOException e){System.err.println(e.getMessage());}
    }
    static void broadcast(String msg) {
        for(ClientHandler c:clients.values()) c.send("CHAT "+msg);
    }
    static class ClientHandler extends Thread implements ChatObserver {
        Socket socket; String name=""; PrintWriter out;
        ClientHandler(Socket s){socket=s;}
        public void update(String msg){send("CHAT "+msg);}
        void send(String msg){if(out!=null)out.println(msg);}
        public void run(){
            try(BufferedReader in=new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter writer=new PrintWriter(socket.getOutputStream(),true)){
                out=writer; send("WELCOME Use NAME yourName to join.");
                String line;
                while((line=in.readLine())!=null){
                    String[] p=line.trim().split("\\\\s+",3);
                    if(p[0].equalsIgnoreCase("NAME")&&p.length>1){
                        name=p[1]; clients.put(name,this); SERVICE.addObserver(this);
                        SERVICE.init(name); send("INFO Welcome "+name+" | Chips: "+SERVICE.chips(name));
                    } else if(p[0].equalsIgnoreCase("BET")&&p.length>1&&!name.isEmpty()){
                        try{send(CommandFactory.create("BET",name,p[1]).execute(SERVICE));}
                        catch(Exception ex){send("ERROR "+ex.getMessage());}
                    } else if(p[0].equalsIgnoreCase("RANK")){
                        send(CommandFactory.create("RANK",name,"").execute(SERVICE));
                    } else if(p[0].equalsIgnoreCase("SAY")&&p.length>1&&!name.isEmpty()){
                        SERVICE.notifyObservers(name+": "+p[1]); send("INFO Message sent.");
                    } else if(p[0].equalsIgnoreCase("CHIPS")&&!name.isEmpty()){
                        send("INFO Chips: "+SERVICE.chips(name));
                    } else send("ERROR Commands: NAME, BET, RANK, SAY, CHIPS");
                }
            }catch(IOException e){System.out.println("Client left: "+name);}
            finally{clients.remove(name,this); SERVICE.removeObserver(this); try{socket.close();}catch(IOException ignored){}}
        }
    }
}
class GameService {
    private static final GameService INSTANCE=new GameService();
    private final Map<String,Integer> chips=new ConcurrentHashMap<>();
    private final Map<String,Integer> wins=new ConcurrentHashMap<>();
    private final List<ChatObserver> observers=new CopyOnWriteArrayList<>();
    private final DiceStrategy strategy=new LeopardStrategy();
    private GameService(){}
    static GameService getInstance(){return INSTANCE;}
    void init(String n){chips.putIfAbsent(n,100);wins.putIfAbsent(n,0);}
    int chips(String n){return chips.getOrDefault(n,100);}
    synchronized String bet(String n,int amount){
        if(amount<1||amount>chips(n))return "ERROR Bet must be 1 to "+chips(n);
        chips.put(n,chips(n)-amount);
        int a=1+(int)(Math.random()*6),b=1+(int)(Math.random()*6);
        int c=1+(int)(Math.random()*6),d=1+(int)(Math.random()*6);
        int r=strategy.compare(a,b,c,d);
        if(r>0){chips.put(n,chips(n)+2*amount);wins.merge(n,1,Integer::sum);}
        else if(r==0)chips.put(n,chips(n)+amount);
        return "RESULT You: "+a+","+b+" | House: "+c+","+d+" | "+(r>0?"WIN":r<0?"LOSE":"DRAW")+" | Chips: "+chips(n);
    }
    String rank(){
        List<Map.Entry<String,Integer>> list=new ArrayList<>(wins.entrySet());
        list.sort((x,y)->Integer.compare(y.getValue(),x.getValue()));
        StringBuilder sb=new StringBuilder("RANK Top 3: ");
        for(int i=0;i<Math.min(3,list.size());i++)sb.append(i+1).append(". ").append(list.get(i).getKey()).append(" (").append(list.get(i).getValue()).append(" wins) ");
        return sb.toString();
    }
    void addObserver(ChatObserver o){observers.add(o);}
    void removeObserver(ChatObserver o){observers.remove(o);}
    void notifyObservers(String msg){for(ChatObserver o:observers)o.update(msg);}
}
interface ChatObserver {void update(String msg);}
interface DiceStrategy {int compare(int a,int b,int c,int d);}
class LeopardStrategy implements DiceStrategy {
    public int compare(int a,int b,int c,int d){
        boolean x=a==b,y=c==d;
        if(x&&!y)return 1;if(!x&&y)return -1;
        return Integer.compare(a+b,c+d);
    }
}
interface GameCommand {String execute(GameService service);}
class BetCommand implements GameCommand {
    String name;int amount;BetCommand(String n,int a){name=n;amount=a;}
    public String execute(GameService s){return s.bet(name,amount);}
}
class RankCommand implements GameCommand {
    public String execute(GameService s){return s.rank();}
}
class CommandFactory {
    static GameCommand create(String type,String name,String arg){
        if(type.equalsIgnoreCase("BET"))return new BetCommand(name,Integer.parseInt(arg));
        if(type.equalsIgnoreCase("RANK"))return new RankCommand();
        throw new IllegalArgumentException("Unknown command type");
    }
}
