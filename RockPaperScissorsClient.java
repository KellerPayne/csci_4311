import java.io.*;
import java.net.*;

public class RockPaperScissorsClient implements Runnable {

    private Socket clientSocket;                                                                    // stores Socket client is using
    private BufferedReader in;                                                                      // stores BufferedReader instance
    private PrintWriter out;                                                                        // stores PrintWriter instance
    private boolean done = false;                                                                   // stores if program is finished or not

    public void shutDownClient() {                                                                  // shuts down PCMSClient instance

        done = true;                                                                                // sets done to true

        try {   

            in.close();                                                                             // closes BufferedReader
            out.close();                                                                            // closes PrintWriter

            if (!clientSocket.isClosed()) {                                                         // if clientSocket is not closed

                clientSocket.close();                                                               // closes clientSocket

            }

        } catch (IOException e) {                                                                   // catches IOException and ignores

            //ignore

        }

    }

    @Override
    public void run() {

        try {

            clientSocket = new Socket("localhost", 5000);                                           // creates new client socket on localhost on port 5000
            out = new PrintWriter(clientSocket.getOutputStream(), true);                            // creates new PrintWriter from clientSocket output Stream
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));          // creates new BufferedReader from new InputStreamReader from client InputStream
            InputHandler inHandler = new InputHandler();                                            // creates new instance of InputHandler
            Thread t = new Thread(inHandler);                                                       // creates new thread for inHandler
            t.start();                                                                              // starts the thread

            String inMessage;                                                                       // stores client input messages

            while ((inMessage = in.readLine()) != null) {                                           // while message is not null
                System.out.println(inMessage);                                                      // prints message on server

            }

        } catch (IOException e) {                                                                   // catches IOExceptions

            shutDownClient();                                                                       // if caught, shuts down client

        }
    }

    class InputHandler implements Runnable {

        @Override
        public void run() {

            try {

                BufferedReader inReader = new BufferedReader(new InputStreamReader(System.in));     // creates new BufferedReader from new InputStreamReader from System.in

                while (!done) {                                                                     // while the program is not done

                    String message = inReader.readLine();                                           //  sets message to client input

                    if(message.startsWith("Bye")) {                                                 // checks if message starts with 'Bye'

                        out.println(message);                                                       // if so, prints message
                        inReader.close();                                                           // closes inReader
                        shutDownClient();                                                           // shuts down client instance
                        System.exit(0);                                                             // closes program on client's end

                    } else {                                                                        // else

                        out.println(message);                                                       // prints out client message to server

                    }

                }

            } catch (IOException e) {                                                               // catches IOExceptions

                shutDownClient();                                                                   // if caught, shuts down client

            }

        }

    }

    public static void main(String[] args) {

        RockPaperScissorsClient client = new RockPaperScissorsClient();
        client.run();

    }

}