package ahnx.scuola;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Session implements Runnable {

    private final ClientHandler client;
    boolean over = false;

    private final Map<String, Integer> initial;
    private volatile Map<String, Integer> free;
    private final ArrayList<String> userList;

    public Session(ClientHandler c, Map<String, Integer> free, ArrayList<String> users) {
        client = c;
        this.free = free;
        initial = new HashMap<>();
        free.forEach((key, value) -> {
            initial.put(key, value);
        });
        this.userList = users;
    }

    // Se ci sono errori, per esempio l'user si disconnette senza comando, faccio
    // chiudere il thread

    /*
     * ARGOMENTI MANCANTI E ARGOMENTI ECCESSIVI SONO TUTTI
     * ERRORI DI SINTASSI
     */

    /* ERRORI DI TIPO SONO COMANDI SCONOSCIUTI */
    @Override
    public void run() {
        client.sendMessage("WELCOME");

        // Qua fa il login
        try {
            do {
                String line = client.readMessage();
                if (line == null) {
                    client.close();
                    return;
                }

                String[] command = line.split(" ");

                if (command.length <= 0) {
                    client.sendMessage("ERR UNKNOWNCMD");
                    continue;
                }

                if (isCommand(command[0])) {
                    client.sendMessage("ERR LOGINREQUIRED");
                    continue;
                }

                if (command.length > 2) {
                    if (!command[0].equals("LOGIN")) {
                        client.sendMessage("ERR UNKNOWNCMD");
                        continue;
                    }
                    client.sendMessage("ERR SYNTAX");
                    continue;
                }

                if (command.length == 1) {
                    switch (command[0]) {
                        case "QUIT":
                            over = true;
                            client.sendMessage("BYE");
                            continue;

                        case "LOGIN":
                            // argomenti mancanti
                            client.sendMessage("ERR SYNTAX");
                            continue;

                        default:
                            client.sendMessage("ERR UNKNOWNCMD");
                            continue;
                    }
                }

                // a questo punto il comando è giusto e viene memorizzato l'user
                // + break del while
                if (!addUser(command[1])) {
                    client.sendMessage("ERR USERINUSE");
                    continue;
                }
                client.sendMessage("OK");
                break;
            } while (true);
        } catch (IOException e) {
            e.printStackTrace();
            client.close();
            return;
        }

        while (!over) {
            try {
                String line = client.readMessage();
                if (line == null) {
                    client.close();
                    return;
                }

                String[] command = line.split(" ");

                // Controllo se almeno la prima parte della stringa sia un comando
                if (command.length <= 0) {
                    client.sendMessage("ERR UNKNOWNCMD");
                    continue;
                }

                if (!isCommand(command[0]) && !commandIsQuit(command[0])) {
                    client.sendMessage("ERR UNKNOWNCMD");
                    continue;
                }

                switch (command[0]) {
                    case "LIST":
                        if (command.length != 1) {
                            client.sendMessage("ERR SYNTAX");
                            continue;
                        }
                        free.forEach((corridoio, rimanenti) -> {
                            client.sendMessage("FREE " + corridoio + ":" + rimanenti);
                        });
                        continue;

                    case "RESERVE":
                        if (command.length != 3) {
                            client.sendMessage("ERR SYNTAX");
                            continue;
                        }

                        if (!isInt(command[2])) {
                            client.sendMessage("ERR UNKNOWNCMD");
                            continue;
                        }

                        switch (command[1]) {
                            case "A":

                            case "B":

                            case "C":
                                int i = Integer.parseInt(command[2]);
                                if (!isValidNum(i)) {
                                    client.sendMessage("KO");
                                }
                                if (reserve(command[1], Integer.parseInt(command[2]))) {
                                    client.sendMessage("OK");
                                    continue;
                                }
                                client.sendMessage("KO");
                                continue;

                            default:
                                client.sendMessage("ERR UNKNOWNCORRIDOR");
                                continue;
                        }

                    case "FREE":
                        if (command.length != 3) {
                            client.sendMessage("ERR SYNTAX");
                            continue;
                        }

                        if (!isInt(command[2])) {
                            client.sendMessage("ERR UNKNOWNCMD");
                            continue;
                        }

                        switch (command[1]) {
                            case "A":

                            case "B":

                            case "C":
                                int i = Integer.parseInt(command[2]);
                                if (!isValidNum(i)) {
                                    client.sendMessage("ERR RANGE");
                                }
                                if (release(command[1], Integer.parseInt(command[2]))) {
                                    client.sendMessage("OK");
                                    continue;
                                }
                                client.sendMessage("ERR RANGE");
                                continue;

                            default:
                                client.sendMessage("ERR UNKNOWNCORRIDOR");
                                continue;
                        }

                        // Rimane QUIT
                    default:
                        over = true;
                        client.sendMessage("BYE");
                        continue;
                }
            } catch (IOException e) {
                e.printStackTrace();
                client.close();
                return;
            }
        }

        client.close();
    }

    private boolean isCommand(String command) {
        return command.equals("LIST") || command.equals("RESERVE") || command.equals("FREE");
    }

    private boolean commandIsQuit(String command) {
        return command.equals("QUIT");
    }

    public boolean isInt(String strNum) {
        if (strNum == null) {
            return false;
        }
        try {
            Integer.parseInt(strNum);
        } catch (NumberFormatException nfe) {
            return false;
        }
        return true;
    }

    public boolean isValidNum(int n) {
        return n > 0;
    }

    synchronized private boolean reserve(String corridor, int qty) {
        int available = free.get(corridor);
        if (available < qty) {
            return false;
        }
        free.put(corridor, available - qty);
        return true;
    }

    synchronized private boolean release(String corridor, int qty) {
        int available = free.get(corridor);
        if (initial.get(corridor) - available < qty) {
            return false;
        }
        free.put(corridor, available + qty);
        return true;
    }

    synchronized private boolean isAvailable(String username) {
        return userList.indexOf(username) == -1;
    }

    synchronized private boolean addUser(String username) {
        if (isAvailable(username)) {
            userList.add(username);
            return true;
        }
        return false;
    }

}
