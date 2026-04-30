/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rrx.chatapp;

/**
 *
 * @author Emperor_RR
 */
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ChatClient {
    public static void main(String[] args) {
        String hostname = "localhost"; // Use "localhost" if in the same PC
        int port = 5000;//port here must be the same as the one in the server

        try {
            //CONNECT: Attempt to reach the server
            Socket socket = new Socket(hostname, port);
            System.out.println("Connected to the chat server!");

            //START THE LISTENER: This thread waits for incoming messages
            new Thread(new ReadThread(socket)).start();

            /*START THE WRITER: this part is done by main thread...takes input 
             from keyboard.
            it opens the pipe to for the connection with the other end. Without
            this the program can't receive or send anything....getoutputstream 
            is the destination, printwriter the translator allowing strings to 
            to be sent, true for auto-flush which sends everything in the buffer
            whenever the println() is called.*/
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            //
            Scanner scanner = new Scanner(System.in);

            System.out.print("Enter your username: ");
            String username = scanner.nextLine();
            out.println(username); // First thing we send is our name

            while (true) {
                String message = scanner.nextLine();
                if (message.equalsIgnoreCase("exit")) {
                    break;
                }
                out.println(message);
            }

            socket.close();
            scanner.close();
            System.out.println("Disconnected.");

        } catch (IOException e) {
            System.out.println("Client Error: " + e.getMessage());
        }
    }
}

/**
 * The ReadThread:
 * This runs in the background. It sits on 'in.readLine()' and 
 * waits for the server to push a message to us.
 */
class ReadThread implements Runnable {
    private BufferedReader in;
    private Socket socket;

    public ReadThread(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(
                    socket.getInputStream()));
            String response;

            /*This loop keeps running even while the user is typing in the 
            main thread*/
            while ((response = in.readLine()) != null) {
                System.out.println("\n" + response);
                System.out.print("> "); // Just a prompt for the user
            }
        } catch (IOException e) {
            System.out.println("Lost connection to server.");
        }
    }
}
