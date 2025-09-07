import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class RockPaperScissorsServer implements Runnable {
   
    private ServerSocket server;    // stores ServerSocket
    private ArrayList<ClientConnectionHandler> connections;     // ArrayList to store instances of CLientConnectionHandlers
    private boolean done;   // stores if done is true or false
    private ExecutorService pool;   // Thread pool that manages concurrent threads


    public RockPaperScissorsServer() {

        connections = new ArrayList<>();    // instantiates a new ArrayList to store ClientConnectionHandler instances                                  
        done = false;   // sets done to false

    }


    public void broadcast(String message) {     //broadcasts messages to server

        System.out.println(message);

    }


    public void shutDownServer() {  // shuts server down             

        done = true;                                                                        
        pool.shutdown();                                                                    

        try {

            if (!server.isClosed()) {                                                       

                server.close();                                                             
                System.exit(0);                                                             

            }

            for (ClientConnectionHandler connection : connections) {                        

                shutDownServer();                                                           

            }

        } catch (IOException e) {                                                           

            // ignore

        }

    }


    @Override
    public void run() {

        try {
            server = new ServerSocket(5000);                                                
            pool = Executors.newCachedThreadPool();                                         

            while (!done) {                                                                 

                Socket player1Socket = server.accept();                                            
                System.out.println("Player 1 connected!");
                Socket player2Socket = server.accept();
                System.out.println("Player 2 connected!");
                ClientConnectionHandler handler = new ClientConnectionHandler(player1Socket, player2Socket);      
                connections.add(handler);                                                   
                pool.execute(handler);                                                      

            }

        } catch (Exception e) {                                                             

            shutDownServer();                                                               

        }

    }


    class ClientConnectionHandler implements Runnable {

        private Socket player1;                                                              
        private Socket player2;
        private BufferedReader in1;                                                          
        private BufferedReader in2;
        private PrintWriter out1;                                                            
        private PrintWriter out2;
        private String username1;                                                            
        private String username2;

        public ClientConnectionHandler(Socket player1, Socket player2) {

            this.player1 = player1;
            this.player2 = player2;                                                         

        }


        public void sendMessage(String message) {                                           

            System.out.println(message);

        }


        public void shutDownConnectionHandler() {                                           

            try {

                in1.close();                                                                 
                out1.close();                                                                
                
                if (!player1.isClosed() && !player2.isClosed()) {                                                   

                    player1.close();                                                         
                    player2.close();

                }

            } catch (IOException e) {                                                       

                // ignore

            }

        }


        @Override
        public void run() {

            try {

                out1 = new PrintWriter(player1.getOutputStream(), true);                     
                in1 = new BufferedReader(new InputStreamReader(player1.getInputStream()));   
                out2 = new PrintWriter(player2.getOutputStream(), true);
                in2 = new BufferedReader(new InputStreamReader(player2.getInputStream()));

                out1.println("Please enter a username.");                                   
                out1.println("To exit the program, enter 'Bye'.");                          
                out2.println("Please enter a username.");
                out2.println("To exit the program, enter 'Bye'.");

                username1 = in1.readLine();                                                 
                username2 = in2.readLine();

                while (username1 == null || username1.equals("")){                           

                    if (username1 == null || username1.equals("")) {                         

                    out1.println("Please enter a username before continuing!");             
                    username1 = in1.readLine();                                              

                    }

                }

                while (username2 == null || username2.equals("")){

                    if (username2 == null || username2.equals("")) {

                        out2.println("Please enter a username before continuing!");
                        username2 = in2.readLine();
                    }
                }


                out1.println("User: " + username1 + " connected.");                        
                broadcast("Server: Welcome " + username1);                                 
                out2.println("User: " + username2 + " connected.");
                broadcast("Server: Welcome " + username2);
                broadcast("Please enter 'rock', 'paper', or 'scissors'.");
                
                String answer1;                                                            
                String answer2;

                while((answer1 = in1.readLine()) == null) {                                 

                    if (answer1.startsWith("Bye")) {                                        

                        System.out.println("Goodbye " + username1);                         

                        connections.remove(player1);                                        
                        connections.remove(player2);
                        shutDownConnectionHandler();                                        
                        broadcast("The game has ended. " + username1 + " has left the game.");

                    }
                }

                while((answer2 = in2.readLine()) != null) {

                    if (answer2.startsWith("Bye")) {

                        System.out.println("Goodbye " + username2);
                        connections.remove(player2);
                        connections.remove(player1);
                        shutDownConnectionHandler();
                        broadcast("The game has ended. " + username2 + " has left the game.");
                    }

                    if ((answer1.equals("rock") && answer2.equals("rock")) || (answer1.equals("paper") && answer2.equals("paper")) || (answer1.equals("scissors") && answer2.equals("scissors"))) {

                        broadcast("It was a tie!");

                    } else if ((answer1.equals("rock") && answer2.equals("scissors")) || (answer1.equals("paper") && answer2.equals("rock")) || (answer1.equals("scissors") && answer2.equals("paper"))){

                        broadcast(username1 + " wins!");

                    } else if ((answer1.equals("scissors") && answer2.equals("rock")) || (answer1.equals("rock") && answer2.equals("paper")) || (answer1.equals("paper") && answer2.equals("scissors"))){

                        broadcast(username2 + " wins!");
                    }
                }

            } catch (IOException e) {                                                       

                shutDownConnectionHandler();                                                

            }

        }

    }

    public static void main(String[] args) {

        RockPaperScissorsServer server = new RockPaperScissorsServer();

        server.run();

    }

}
