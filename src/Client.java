import java.net.*;
import java.io.*;
import java.util.Scanner;

public class Client{
    private static final String saddress = "localhost";
    private static final int serverport = 42069;
    public static void main(String[] args){
        try {
            Socket socket = new Socket(saddress, serverport);
            System.out.print("connected to the server");
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            new Thread(() -> {
                try {
                    String serverResponse;
                    while ((serverResponse = in.readLine()) != null) {
                        System.out.println(serverResponse);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }).start();
            Scanner scanner = new Scanner(System.in);
            String userInput;
            while (true) {
                userInput = scanner.nextLine();
                out.println(userInput);
            }
        }catch (IOException e){
            e.printStackTrace();
                    }
                }
            }