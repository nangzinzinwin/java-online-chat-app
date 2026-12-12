# Java Online Chat Application

![Java CI with Maven](https://github.com/nangzinzinwin/java-online-chat-app/actions/workflows/ci.yml/badge.svg)

A lightweight, multi-threaded console-based chat application built with Java Sockets (`ServerSocket` and `Socket`). It enables multiple clients to connect to a central server and exchange real-time messages simultaneously, backed by automated JUnit 5 integration tests and GitHub Actions CI.

## Features

- **Multi-Client Support:** Handles multiple concurrent client connections using dedicated threads (`Runnable`).
- **Thread-Safe Broadcasting:** Uses `ConcurrentHashMap.newKeySet()` and `AtomicInteger` to safely manage active clients and assign unique User IDs.
- **Real-Time Messaging:** Background daemon listener thread displays incoming messages immediately without blocking user input.
- **Graceful Lifecycle & Disconnection:** Supports clean server start/stop controls and allows clients to disconnect anytime by typing `exit`.
- **Automated Testing & CI:** Verified with JUnit 5 integration tests that run automatically on every push and pull request via GitHub Actions.

## Tech Stack

- **Language:** Java (JDK 17+)
- **Core APIs:** `java.net` (Sockets), `java.io` (Streams), `java.util.concurrent` (Multithreading)
- **Build & Dependency Management:** Apache Maven
- **Testing:** JUnit 5 (Jupiter)
- **CI/CD:** GitHub Actions

## Project Structure

```text
java-online-chat-app/
├── .github/
│   └── workflows/
│       └── ci.yml
├── src/
│   ├── main/
│   │   └── java/
│   │       ├── ChatServer.java
│   │       └── ChatClient.java
│   └── test/
│       └── java/
│           └── ChatServerTest.java
├── pom.xml
├── .gitignore
└── README.md
