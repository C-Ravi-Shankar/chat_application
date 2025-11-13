import java.io.*;
import java.net.*;
import java.util.*;

public class Server {

    private static final int PORT = 5000;
    private static ArrayList<ClientHandler> clients = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("🔥 Chat Server Started on port " + PORT + "...");
        
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("🔗 New Client Connected: " + socket);

                ClientHandler clientHandler = new ClientHandler(socket);
                clients.add(clientHandler);

                Thread thread = new Thread(clientHandler);
                thread.start();
            }

        } catch (IOException e) {
            System.out.println("Server Error: " + e.getMessage());
        }
    }

    // Broadcast message to all connected clients
    public static void broadcastMessage(String message, ClientHandler sender) {
        for (ClientHandler client : clients) {
            if (client != sender) {
                client.sendMessage(message);
            }
        }
    }

    // Remove disconnected client from list
    public static void removeClient(ClientHandler client) {
        clients.remove(client);
        System.out.println("❌ Client Disconnected: " + client.socket);
    }
}

// Handles each client in a separate thread
class ClientHandler implements Runnable {

    Socket socket;
    BufferedReader reader;
    PrintWriter writer;

    public ClientHandler(Socket socket) {
        try {
            this.socket = socket;

            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true);

        } catch (IOException e) {
            System.out.println("ClientHandler Error: " + e.getMessage());
        }
    }

    @Override
    public void run() {
        String message;

        try {
            writer.println("✔ Connected to Chat Server!");

            while ((message = reader.readLine()) != null) {
                System.out.println("📩 Message from " + socket + ": " + message);
                Server.broadcastMessage(message, this);
            }

        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());

        } finally {
            try {
                socket.close();
            } catch (IOException e) {}
            Server.removeClient(this);
        }
    }

    public void sendMessage(String message) {
        writer.println(message);
    }
}
