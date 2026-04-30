/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.rrx.chatapp;

/**
 *
 * @author Emperor_RR
 */
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class ChatServer {
    // A thread-safe list to keep track of all active client handlers
    private static List<ClientHandler> clients = new CopyOnWriteArrayList<>();

    public static void main(String[] args) {
        int port = 5000; // port occupied by the server

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Chat Server is running on port " + port);

            // The main loop....stays open always for new connections
            Scanner scanner = new Scanner(System.in);
            while (true) {
                // BLOCKING CALL: Wait here until a client connects
                Socket socket = serverSocket.accept();
                System.out.println("New client connected!");

                /*  Create a handler for this specific client
                A new object is created with the socket passed as a
                parameter such that the client handler can easily 
                reach/communicate with the specific client*/
                ClientHandler clientThread = new ClientHandler(socket);
                
                // The new object created is now added to the thread safe list.
                clients.add(clientThread);

                /*the object that was created is now wrapped into a its own
                thread and the thread is run by the '.start()'*/
                new Thread(clientThread).start();
            }
        } catch (IOException e) {
            System.out.println("Server exception: " + e.getMessage());
        }
    }

    /*
      The Broadcast Method:
      This loops through every connected client and sends them the message.*/
    public static void broadcast(String message, ClientHandler sender) {
        for (ClientHandler client : clients) {
            // No sending the message to the that sent it
            if (client != sender) {
                client.sendMessage(message);
            }
        }
    }

    /**
     * Cleanup: Removes a client from the list when they disconnect
     */
        private static class ClientHandler implements Runnable {
            private Socket socket;
            private PrintWriter out;
            private BufferedReader in;
            private String username;

        //constructor
            public ClientHandler(Socket socket) {
                this.socket = socket;
            }

            @Override
            public void run() {
                try {
                    // Set up the "In" (Listening) and "Out" (Speaking) channels
                    in = new BufferedReader(new InputStreamReader(
                            socket.getInputStream()));
                    // auto-flush by including 'true'
                    out = new PrintWriter(socket.getOutputStream(), true); 

                    // Get the username first
                    username = in.readLine();
                    //out that username has joined the chat in the server
                    System.out.println(
                            "---" + username + "--- has joined the chat.");
                    /*output that username has joined in the chat to all connected 
                    clients*/
                    broadcast("--" + username + "-- joined the chat!", this);

                    String message;
                    // Loop: Stay here as long as the client is sending text
                    while ((message = in.readLine()) != null) {
                        System.out.println("[" + username + "]: " + message);
                        // Tell the server to tell everyone else
                        broadcast(username + ": " + message, this);
                    }

                } catch (IOException e) {
                    System.out.println("Connection error with " + username);
                } finally {
                    // Clean up when the user leaves
                    removeClient(this);
                    System.out.println(username + " has left.");//in the server
                    broadcast(username + " left the chat.", this);//toclients
                    try {
                        socket.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }

            // Helper method for the Server to push messages TO this specific client
            public void sendMessage(String message) {
                out.println(message);
            }
    }
    public static void removeClient(ClientHandler client) {
        clients.remove(client);
    }
}
