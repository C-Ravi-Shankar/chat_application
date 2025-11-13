import java.io.*;
import java.net.*;

public class Client {

    private static final String SERVER_IP = "localhost";
    private static final int SERVER_PORT = 5000;

    public static void main(String[] args) {
        try {
            Socket socket = new Socket(SERVER_IP, SERVER_PORT);
            System.out.println("✔ Connected to Chat Server!");

            BufferedReader serverReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            BufferedReader userInput = new BufferedReader(new InputStreamReader(System.in));
            PrintWriter serverWriter = new PrintWriter(socket.getOutputStream(), true);

            Thread receiverThread = new Thread(() -> {
                try {
                    String msg;
                    while ((msg = serverReader.readLine()) != null) {
                        System.out.println("📨 " + msg);
                    }
                } catch (IOException e) {
                    System.out.println("Receiver Error: " + e.getMessage());
                }
            });

            receiverThread.start();

            String userMessage;
            while ((userMessage = userInput.readLine()) != null) {
                serverWriter.println(userMessage);
            }

        } catch (IOException e) {
            System.out.println("Connection Error: " + e.getMessage());
        }
    }
}
