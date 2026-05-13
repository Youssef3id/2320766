import java.io.*;
import java.net.*;

// Client: connects to server, sends and receives messages.
// Bonus: reconnection handling — if the server is down or disconnects,
// the client waits a few seconds and tries again automatically.
public class ChatClient {

    public static final String SERVER_IP = "localhost";
    public static final int PORT = 20550;

    public static void main(String[] args) throws IOException {
        BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in));

        Socket socket = null;

        // Keep trying to connect (Reconnection Handling bonus).
        while (true) {
            try {
                System.out.println("Connecting to " + SERVER_IP + ":" + PORT + " ...");
                socket = new Socket(SERVER_IP, PORT);
                System.out.println("Connected to server.");
                break;
            } catch (IOException e) {
                System.out.println("Server not available. Retrying in 3 seconds...");
                try { Thread.sleep(3000); } catch (InterruptedException ignored) {}
            }
        }

        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

        // A separate thread to read messages coming from the server,
        // so the user can type and receive at the same time.
        Thread reader = new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    System.out.println(line);
                }
            } catch (IOException e) {
                // server connection lost
            }
            System.out.println("Disconnected from server.");
        });
        reader.start();

        // Main thread: read user input and send to server.
        String text;
        while ((text = keyboard.readLine()) != null) {
            out.println(text);
            if (text.equalsIgnoreCase("/quit")) break;
        }

        socket.close();
    }
}
