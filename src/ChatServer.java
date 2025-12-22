import java.io.*;
import java.net.*;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.net.ssl.SSLServerSocketFactory;

public class ChatServer {

    private static final int PORT = 42069;

    private static final Set<ClientHandler> clients =
            ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {
        System.setProperty("javax.net.ssl.keyStore", "ChatKeyStore.jks");
        System.setProperty("javax.net.ssl.keyStorePassword", "yacht_petal_chair");

        System.out.println("chat server started on port " + PORT);

        try {
            SSLServerSocketFactory sslServerSocketFactory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();

            ServerSocket serverSocket = sslServerSocketFactory.createServerSocket(PORT);

            while (true) {
                Socket socket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(socket);
                clients.add(handler);
                new Thread(handler).start();
            }

        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void broadcast(String message) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    public static void removeClient(ClientHandler client) {
        clients.remove(client);
    }

    // CLIENT HANDLER CLASS
    private static class ClientHandler implements Runnable {

        private final Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private String username;
        private long lastMessageTime = 0;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                requestUsername();

                broadcast(username + " has joined the chat.");

                String message;
                while ((message = in.readLine()) != null) {
                    long currentTime = System.currentTimeMillis();
                    if (currentTime - lastMessageTime < 800){
                        out.println("YOU ARE SENDING MESSAGES TOO FAST SLOW DOWN - RATE LIMITED");
                        continue;
                    }
                    lastMessageTime = currentTime;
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
                broadcast(username + " has left the chat.");

                if (in != null) in.close();
                if (out != null) out.close();
                if (socket != null) socket.close();

            } catch (IOException e) {
                // ignore
            }
        }
    }
}
