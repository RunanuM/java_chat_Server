Multi-User Java Chat Application

This project is a real-time, terminal-based chat system built using Java Sockets. It consists of a central server that manages multiple concurrent user connections and a client application that allows users to send and receive messages simultaneously.
Features

    Multithreaded Architecture: Supports multiple simultaneous connections without blocking the server or other users.  

    Real-time Broadcasting: Messages sent by one user are instantly distributed to all other active participants.  

    Thread-Safe Management: Utilizes CopyOnWriteArrayList to safely manage the list of active users during concurrent joins and departures.  

    Background Listening: The client uses a dedicated background thread (ReadThread) to listen for incoming messages so you can receive updates while typing.  

    Automatic Cleanup: Automatically detects when a user disconnects, removes them from the registry, and notifies remaining participants.  

How It Works
1. The Server (ChatServer.java)

The server acts as the central hub. It listens on Port 5000 for incoming connections. Once a connection is accepted, it creates a ClientHandler for that user, adds them to a thread-safe list, and starts a new thread to manage that specific user's communication.  

2. The Assistant (ClientHandler)

Located inside the ChatServer.java file, this is a private static class that manages the "In" (Listening) and "Out" (Speaking) channels for a single connected client. It handles the initial username registration and relays all subsequent messages to the server's broadcast method.  

3. The Client (ChatClient.java)

The user-facing application. When started, it attempts to connect to the server's hostname and port.  

    The Writer: The main thread handles keyboard input using a Scanner and sends it to the server.  

    The Listener: A separate ReadThread runs in the background, waiting for messages to be pushed from the server so they appear on your screen instantly.  

Installation and Usage
1. Compile the Source Code

Navigate to your project directory and compile both files:
javac com/rrx/chatapp/ChatServer.java com/rrx/chatapp/ChatClient.java

2. Run the Server

The server must be running before any clients can connect:
java com.rrx.chatapp.ChatServer
3. Run the Client

Open a new terminal window for each user you wish to add to the chat:
java com.rrx.chatapp.ChatClient

    Enter your username when prompted.  

    Type your messages and hit Enter to chat.  

    Type "exit" to disconnect safely.  

Technical Details

    Port: 5000  

    Networking: TCP Sockets (ServerSocket and Socket)  

    Input Handling: Scanner for user input, BufferedReader for network streams  

    Output Handling: PrintWriter with auto-flush enabled to ensure messages are sent immediately  


