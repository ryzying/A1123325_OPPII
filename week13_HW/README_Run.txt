Week 13 Java Dice Game - Run Guide
=================================

Important: Assignment1 and Assignment2 are separate versions. Do not put their
Java files into the same folder or run both servers on port 2525 at once.

Windows command-line steps (use a JDK, not only a JRE):

1. Open Command Prompt.
2. cd to the folder, for example:
   cd path\to\Week13_Java_Dice_Assignments\Assignment1
3. Compile:
   javac *.java
4. Start the server:
   java Server
   Keep this window open.
5. Open a SECOND Command Prompt in the same folder:
   java Client
6. To test multiple players, run java Client in additional windows.

For Assignment2, repeat the steps in the Assignment2 folder instead.

If using IntelliJ/Eclipse/NetBeans:
- Import each Assignment folder as its own Java project/source folder.
- Run Server.java first, then Client.java.
- If the IDE reports duplicate classes, the two assignments were likely imported
  into one source folder. Separate them into two projects/folders.

Troubleshooting:
- "Connection refused": server is not running yet, or host/port is wrong.
- "Address already in use": another server is using port 2525; stop it or change PORT
  in both Server.java and Client.java.
- "Could not find or load main class": run from the assignment folder after javac *.java.
- ReflectionDemo can be run separately using: java ReflectionDemo
- Client currently connects to localhost. For a second computer, change HOST in
  Client.java to the server computer's LAN IP and allow port 2525 through the firewall.
