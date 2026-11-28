 ⚓ Multiplayer Battleship Game

A two-player, real-time Multiplayer Battleship Game developed using **Java Swing, TCP Socket Programming, and Multithreading**.

Players connect through a client-server architecture, strategically place their ships on a 10×10 board, and take turns attacking their opponent's fleet. The first player to destroy all the opponent's ships wins!

 🎮 Project Overview

This project is a desktop-based implementation of the classic Battleship game. It demonstrates core Java concepts, graphical user interface development, network communication, and multithreaded programming.

The game supports two players communicating through a central server, with game events synchronized between both clients.

 ✨ Features

- Two-Player Multiplayer: Two players can connect to the same server.
- Interactive GUI: User-friendly interface developed using Java Swing.
- 10×10 Game Board: Each player gets a 10×10 grid.
- Ship Placement: Place ships horizontally or vertically.
- Placement Validation: Prevents overlapping ships and invalid placements outside the board.
- Ready System: Players confirm their ship placements before starting.
- Turn-Based Gameplay: Players take turns attacking the opponent's board.
- Hit and Miss Detection: Displays attack results.
- Real-Time Synchronization: Game updates are communicated between connected players.
- Winner Detection: Automatically identifies the winner when all opponent ships are destroyed.
- Rematch System: Both players must accept before a new match starts.
- Persistent Scoreboard: Game scores are saved in a text file.

 📸 Screenshots

 Multiplayer Game Interface

Both players successfully connected to the Battleship server. Each player can view their own board and the opponent's board.

![Multiplayer Battleship Game](screenshots.png)

 🛠️ Technologies Used

|       Technology       |            Purpose                   |
|          ---           |              ---                     |
| Java                   | Core programming language            |
| Java Swing             | Graphical User Interface             |
| TCP Socket Programming | Client-server communication          |
| ServerSocket & Socket  | Network connections                  |
| Multithreading         | Handling multiple client connections |
| File Handling          | Persistent scoreboard                | 
| Git & GitHub           | Version control                      |

 🏗️ Project Architecture

The project follows a Client-Server architecture.

- Server: Manages connections and coordinates the game.
- Client: Provides the graphical interface and sends player actions.
- Game Logic: Handles ship placement, attacks, turns, and winner detection.
- Network Communication: Exchanges game messages using TCP sockets.

 Architecture Diagram


             PLAYER 1
                 |
             GAME CLIENT
                 |
                 |
          TCP CONNECTION
                 |
                 v
          BATTLESHIP SERVER
                 |
          TCP CONNECTION
                 |
                 |
             GAME CLIENT
                 |
             PLAYER 2


 📁 Project Structure

```
MultiplayerBattleship/
│
├── src/
│   ├── Main.java
│   │
│   ├── client/
│   │   ├── GameClient.java
│   │   └── GameGUI.java
│   │
│   ├── model/
│   │   ├── Board.java
│   │   ├── Game.java
│   │   ├── Player.java
│   │   └── Ship.java
│   │
│   ├── network/
│   │   └── GameMessage.java
│   │
│   └── server/
│       ├── ClientHandler.java
│       └── GameServer.java
│
├── battleship.ico
├── .gitignore
└── README.md

```
 🚢 Ships and Configuration

Each player has five ships with a total of 17 occupied cells.

|    Ship    |  Size |
|    ---     |  ---  |
| Carrier    |   5   |
| Battleship |   4   |
| Cruiser    |   3   |
| Submarine  |   3   |
| Destroyer  |   2   |
| Total      |   17  |

⚙️ Installation and Setup

 Option 1: Windows Installer (Recommended)

1. Download the `Battleship-1.0.0.exe` installer.
2. Run the installer.
3. Complete the installation.
4. Open Battleship Server first.
5. Launch the Battleship game twice to start two player windows.

 The installer is generated locally and is not included in the GitHub source repository. Add it to a GitHub Release if you want others to download it.

 Option 2: Run from Source Code

Prerequisites:
- Java Development Kit (JDK 26 or compatible).
- Windows, Linux, or macOS.
- An IDE such as VS Code or IntelliJ IDEA.

Step 1: Clone the repository


git clone https://github.com/sushmitasingh23/Multiplayer-Battleship-Game.git


Step 2: Navigate to the project directory


cd Multiplayer-Battleship-Game


Step 3: Compile the source code

On Windows PowerShell, run:


mkdir out
javac -d out src\Main.java src\model\*.java src\network\*.java src\server\*.java src\client\*.java


Step 4: Start the server


java -cp out server.GameServer


Step 5: Start the first player

Open another terminal:


java -cp out client.GameGUI


Step 6: Start the second player

Open one more terminal:


java -cp out client.GameGUI


The server must be running before launching the clients.

 🕹️ How to Play

1. Start the Battleship server.
2. Launch two game clients.
3. Place all five ships on your board.
4. Select Ready after completing ship placement.
5. Wait for both players to become ready.
6. Take turns selecting cells on the opponent's board.
7. Identify hits and misses.
8. Destroy all five opponent ships to win.
9. Accept a rematch if you want to play again.

🧠 Core Java Concepts Demonstrated

- Object-Oriented Programming (OOP)
- Classes and Objects
- Encapsulation
- Java Swing and Event Handling
- TCP Socket Programming
- Client-Server Architecture
- Multithreading
- Exception Handling
- File Handling
- Data Synchronization

 🔮 Future Improvements

- Support for online multiplayer over different networks.
- Configurable server IP and port.
- Improved game animations and sound effects.
- Player names and profiles.
- Enhanced scoreboard and match history.

👨‍💻 Author

Sushmita Singh

GitHub: [@sushmitasingh23](https://github.com/sushmitasingh23)

 📜 License

This project is developed for educational and academic purposes.
