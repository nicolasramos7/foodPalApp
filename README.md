# CSE Project 2025–2026 – FoodPal

---

## How to Run the Project

This project consists of a server and a client application.  
The server must be running before the client can be started.

You can run the project either using **Maven** (`mvn`) or the included **Maven Wrapper** (`mvnw` / `mvnw.cmd`).

---

## Build Instructions


From the root directory of the repository, run:

```bash
mvn clean install
```
---

## Running the Server

From the root of the repository, run:

```bash
mvn -pl server -am spring-boot:run
```

This will start the backend server.

---

## Running the Client
In a separate terminal, navigate to the client module and run:
```bash
mvn -pl client -am javafx:run
```
This starts the JavaFX client application.
Make sure the server is already running before starting the client.

---
## Running the Client with a Custom Favorites Config
The user’s favorite recipes are stored separately from the main configuration file.

You can explicitly specify the favorites configuration file using:
```bash
mvn -pl client javafx:run "-Djavafx.run.args=-cfg C:\temp\favorites_config.json"

Note: The example path above is for Windows.  
On macOS/Linux, replace it with a valid local file path.

```
The default favorites file is located at:
```bash
client/favorites_config.json
```
---

## Application Usage

- `+` is used to add items
- `-` is used to delete items

### Recipes

- Add a recipe  
  Press the `+` button on the home screen

- Delete a recipe  
  Select a recipe and press the `-` button

- Edit a recipe  
  Click on a recipe and press **Edit** to modify its details

### Ingredients

- Navigate to the Ingredients page
- Double-click an ingredient to open its detailed view

---
## Implemented Extensions
4.1 - Basic Requirements
4.3 - Nutritional Value
4.4 - Searching for Recipes

---