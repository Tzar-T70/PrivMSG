import java.io.*;
import java.net.*;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ChatServer {

    private static final int PORT = 12346;

    // Thread-safe set of connected clients
    private static final Set<ClientHandler> clients =
            ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {
        System.out.println("Chat Server started on port " + PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            while (true) {
                Socket socket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(socket);
                clients.add(handler);
                new Thread(handler).start();
            }

        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    // Broadcast message to all clients
    public static void broadcast(String message) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    // Remove client from chat
    public static void removeClient(ClientHandler client) {
        clients.remove(client);
    }

    // ================= CLIENT HANDLER =================

    private static class ClientHandler implements Runnable {

        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private String username;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                requestUsername();

                broadcast("📢 " + username + " has joined the chat.");

                String message;
                while ((message = in.readLine()) != null) {
                    broadcast("[" + username + "]: " + message);
                }

            } catch (IOException e) {
                System.out.println(username + " connection lost.");
            } finally {
                cleanup();
            }
        }

        private void requestUsername() throws IOException {
            while (true) {
                out.println("Enter username:");
                String name = in.readLine();

                if (name == null || name.trim().isEmpty()) {
                    out.println("Username cannot be empty.");
                    continue;
                }

                boolean nameTaken = clients.stream()
                        .anyMatch(c -> name.equalsIgnoreCase(c.username));

                if (nameTaken) {
                    out.println("Username already taken.");
                } else {
                    username = name;
                    out.println("Welcome, " + username + "!");
                    break;
                }
            }
        }

        public void sendMessage(String message) {
            out.println(message);
        }

        private void cleanup() {
            try {
                ChatServer.removeClient(this);
                broadcast("📢 " + username + " has left the chat.");

                if (in != null) in.close();
                if (out != null) out.close();
                if (socket != null) socket.close();

            } catch (IOException e) {
                // ignore
            }
        }
    }
}
