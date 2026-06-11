Dining Philosophers Problem - Swing Submission

How to run:
1. Open the project in IntelliJ IDEA.
2. Open src/main/java/org/example/Main.java.
3. Run Main.

Alternative terminal run:
1. javac -d out $(find src/main/java -name "*.java")
2. java -cp out org.example.Main

What is implemented:
- Swing visual simulation.
- Starts with 5 philosophers.
- Each philosopher has a separate Thread.
- Each philosopher can be Thinking, Waiting for first fork, Waiting for second fork, or Eating.
- Forks change color when held and move closer to the philosopher holding them.
- Each philosopher displays how many times they ate.
- Button to stop one or more selected philosophers.
- Button to add up to 2 philosophers, for a maximum of 7.
- Deadlock prevention using fixed global fork ordering.

See SynchronizationExplanation.txt for the synchronization explanation required for submission.
