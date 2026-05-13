import java.io.*;
import java.net.*;
import java.util.*;

// Server: accepts many clients, broadcasts messages, keeps online users list.
public class ChatServer {

    // Port from academic ID (last 5 digits). Example ID 2220550 -> 20550.
    // If > 65535 use last 4 digits. If < 1024 add 10000.
    public static final int PORT = 20550;

    // List of all connected clients (shared between threads).
    static List<ClientHandler> clients = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("Server started on port " + PORT);

        while (true) {
            Socket socket = serverSocket.accept();
            System.out.println("New client connected: " + socket);

            ClientHandler handler = new ClientHandler(socket);
            synchronized (clients) {
                clients.add(handler);
            }
            new Thread(handler).start();
        }
    }

    // Send a message to every connected client.
    public static void broadcast(String message, ClientHandler sender) {
        synchronized (clients) {
            for (ClientHandler c : clients) {
                if (c != sender) {
                    c.send(message);
                }
            }
        }
    }

    // Build the list of online usernames as a single string.
    public static String onlineUsers() {
        StringBuilder sb = new StringBuilder("Online users: ");
        synchronized (clients) {
            for (ClientHandler c : clients) {
                sb.append(c.username).append(" ");
            }
        }
        return sb.toString();
    }

    // Remove a client when it disconnects.
    public static void remove(ClientHandler handler) {
        synchronized (clients) {
            clients.remove(handler);
        }
        broadcast(handler.username + " left the chat.", handler);
        System.out.println(handler.username + " disconnected.");
    }
}

// One thread per client.
class ClientHandler implements Runnable {
    Socket socket;
    BufferedReader in;
    PrintWriter out;
    String username;

    ClientHandler(Socket socket) throws IOException {
        this.socket = socket;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);
    }

    public void send(String message) {
        out.println(message);
    }

    @Override
    public void run() {
        try {
            out.println("Enter your username:");
            username = in.readLine();
            if (username == null || username.isEmpty()) username = "Guest";

            out.println("Welcome " + username + "! Type /users to see online list, /quit to leave.");
            ChatServer.broadcast(username + " joined the chat.", this);

            String line;
            while ((line = in.readLine()) != null) {
                if (line.equalsIgnoreCase("/quit")) {
                    break;
                } else if (line.equalsIgnoreCase("/users")) {
                    out.println(ChatServer.onlineUsers());
                } else {
                    String msg = username + ": " + line;
                    System.out.println(msg);
                    ChatServer.broadcast(msg, this);
                }
            }
        } catch (IOException e) {
            System.out.println("Connection error with " + username);
        } finally {
            try { socket.close(); } catch (IOException ignored) {}
            ChatServer.remove(this);
        }
    }
}
