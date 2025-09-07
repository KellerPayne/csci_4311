import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class PCMSServer implements Runnable {
   
    private ServerSocket server;                                                            // Stores the server socket
    private ArrayList<ClientConnectionHandler> connections;                                 // Stores connections to server
    private boolean done;                                                                   // Stores true if server is "done"
    private ExecutorService pool;                                                           // Thread pool that manages concurrent threads


    public PCMSServer() {

        connections = new ArrayList<>();                                                    // Instantiates a new ArrayList to store client connections
        done = false;                                                                       // Sets done to false

    }


    public void broadcast(String message) {                                                 // broadcasts messages to server

        System.out.println(message);

    }


    public void shutDownServer() {                                                          // shuts down server

        done = true;                                                                        // sets done equal to true
        pool.shutdown();                                                                    // shuts down thread pool

        try {

            if (!server.isClosed()) {                                                       // if server is not closed

                server.close();                                                             // close server
                System.exit(0);                                                             // exit program

            }

            for (ClientConnectionHandler connection : connections) {                        // for each connection in connections

                shutDownServer();                                                           // shut down server

            }

        } catch (IOException e) {                                                           // catch IOException and ignore

            // ignore

        }

    }


    @Override
    public void run() {

        try {
            server = new ServerSocket(5000);                                                // creates new ServerSocket on port 5000
            pool = Executors.newCachedThreadPool();                                         // creates new thread pool

            while (!done) {                                                                 // while done is false

                Socket client = server.accept();                                            // server accepts new client sockets
                ClientConnectionHandler handler = new ClientConnectionHandler(client);      // creates new ClientConnectionHandler instance
                connections.add(handler);                                                   // adds instances of ClientConnectionHandler to conenctions
                pool.execute(handler);                                                      // executes handler in thread pool

            }

        } catch (Exception e) {                                                             // catches exceptions

            shutDownServer();                                                               // shuts down server if connections are caught

        }

    }


    class ClientConnectionHandler implements Runnable {

        private Socket client;                                                              // stores client socket
        private BufferedReader in;                                                          // BufferedReader to read information sent from client
        private PrintWriter out;                                                            // PrintWriter to print information from client
        private String username;                                                            // Stores client username

        public ClientConnectionHandler(Socket client) {

            this.client = client;                                                           // sets this.client to client

        }


        public void sendMessage(String message) {                                           // sends messages to client

            System.out.println(message);

        }


        public void shutDownConnectionHandler() {                                           // shuts down connection handler

            try {

                in.close();                                                                 // closes BufferedReader
                out.close();                                                                // closes PrintWriter
                
                if (!client.isClosed()) {                                                   // if client is not closed

                    client.close();                                                         // closes client

                }

            } catch (IOException e) {                                                       // catches IOExceptions and ignores

                // ignore

            }

        }


        @Override
        public void run() {

            try {

                out = new PrintWriter(client.getOutputStream(), true);                     // sets out to new PrintWriter
                in = new BufferedReader(new InputStreamReader(client.getInputStream()));   // sets in to new BufferedReader

                out.println("Please enter a username.");                                   // Asks client to enter username
                out.println("To exit the program, enter 'Bye'.");                          // Informs client of controls
                out.println("To see a list of active users, enter 'AllUsers'.");           // Informs client of controls

                username = in.readLine();                                                  // Sets username to client input

                while (username == null || username.equals("")){                           // while username is null or equal to empty string

                    if (username == null || username.equals("")) {                         // if username is null or equals empty string

                    out.println("Please enter a username before continuing!");             // prompt client to enter a username before continuing
                    username = in.readLine();                                              // takes client input and stores it as username

                    }

                }


                out.println("User: " + username + " connected.");                          // prints client welcome message to client
                broadcast("Server: Welcome " + username);                                  // welcomes client to server
                
                String message;                                                            // variable to store user message

                while((message = in.readLine()) != null) {                                  // while message is not null

                    if (message.startsWith("Bye")) {                                        // if message is equal to "Bye"

                        System.out.println("Goodbye " + username);                          // prints Goodbye + username to server

                        connections.remove(client);                                         // removes client from connections
                        shutDownConnectionHandler();                                        // shuts down client's specific ClientConnectionHandler instance


                    } else if (message.equals("AllUsers")) {                                // if message is equal to 'AllUsers'                     

                        for (ClientConnectionHandler connection : connections) {            // iterates through connections

                            out.println(connection.username);                               // prints each active user on client's end

                        }

                    } else {                                                                // else

                        broadcast (username + ": " + message);                              // prints client's message to server

                    }

                }

            } catch (IOException e) {                                                       // catches IOExceptions

                shutDownConnectionHandler();                                                // If caught, shuts down ClientConnectionHandler

            }

        }

    }

    public static void main(String[] args) {

        PCMSServer server = new PCMSServer();

        server.run();

    }

}
