package ahnx.scuola;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler {

    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;

    ClientHandler(Socket s) throws IOException {
        socket = s;
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);
    }

    void sendMessage(String msg) {
        out.println(msg);
    }

    String readMessage() throws IOException {
        return in.readLine();
    }

    void close() {
        try {
            in.close();
            out.close();
            socket.close();
        } catch (IOException ignored) {
        }
    }

}
