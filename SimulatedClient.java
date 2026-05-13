import java.io.*;
import java.net.*;

// Simulated Client (Bonus): a "robot" user that connects to the server
// and sends automatic messages every few seconds.
// Run it like a normal client. You can run several at once.
public class SimulatedClient {

    public static final String SERVER_IP = "localhost";
    public static final int PORT = 20550;

    public static void main(String[] args) throws Exception {
        // Pick a name from command line or use "Bot".
        String name = (args.length > 0) ? args[0] : "Bot";

        Socket socket = new Socket(SERVER_IP, PORT);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

        // Reader thread: print whatever the server sends.
        new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    System.out.println("[" + name + "] " + line);
                }
            } catch (IOException ignored) {}
        }).start();

        // Send the username.
        out.println(name);

        // Send 5 automatic messages, one every 2 seconds, then quit.
        String[] messages = {
            "Hello everyone!",
            "I am a simulated client.",
            "How are you?",
            "Testing the chat...",
            "Goodbye!"
        };

        for (String m : messages) {
            Thread.sleep(2000);
            out.println(m);
        }

        Thread.sleep(1000);
        out.println("/quit");
        socket.close();
    }
}
