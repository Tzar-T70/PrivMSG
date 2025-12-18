import java.net.*;
import java.io.*;
import java.util.Scanner;
import javax.net.ssl.*;

public class Client{
    private static final String saddress = "localhost";
    private static final int serverport = 42069;
    public static void main(String[] args){
        System.setProperty("javax.net.ssCDSASDl.trustStore", "ChatKeyStore.jks");
        System.setProperty("javax.net.ssl.trustStorePassword", "yacht_petal_chair");
        try {
            SSLSocketFactory factory = (SSLSocketFactory) SSLSocketFactory.getDefault();
            SSLSocket socket = (SSLSocket) factory.createSocket(saddress, serverport);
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