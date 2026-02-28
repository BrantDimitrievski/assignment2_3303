## SYSC 3303 
### Assignment 2

## Components
This project implements three component UDP system:
- Client: sends player commands to host.
- Host: relays packets between Client and Server.
- Server: processes game logic and updates state.

All components communicate using UDP datagrams.


## How to Compile and Run (IntelliJ)

Start by running the server, then the host, then the client.
Each has their own main function to initiate the thread.

- File: Server.java
- Port: 6000
- Run: Right-click → Run Server.main()


- File: Host.java
- Listens on 5000, forwards to 6000
- Run: Right-click → Run Host.main()


- File: Client.java
- Sends to Host on 5000
- Run: Right-click → Run Client.main()
- Enter a player name when prompted.



## Client Commands
- MOVE dx dy
- PICKUP lootId
- STATE
- QUIT


## Files Included
- Client.java
- Host.java
- Server.java
- GameState.java
- Player.java
- LootBox.java
- README.md
- UML diagrams

### Author: Brant Dimitrievski
### Student: 101272046

