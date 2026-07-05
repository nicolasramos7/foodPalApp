# FoodPal

FoodPal is a recipe management application that lets you create, organize, search, and scale your recipes, while automatically tracking their nutritional value. It is built as a **client-server** application: a Spring Boot backend that stores and serves the data, and a JavaFX desktop client that people actually use.

> This project was built as part of the university course **Collaborative Software Engineering Project**, developed together with a team of 6 students (myself + 5 team members).

---

## Features

### Recipes
- **Create, edit, and delete recipes**, including their name, number of servings, and steps.
- **Step-by-step instructions** that can be added, edited, deleted, and reordered individually.
- **Search for recipes** by name or keyword.
- **Scale a recipe** up or down (e.g. double a recipe, or shrink it to a single portion) — ingredient amounts are recalculated automatically.
- **Print a recipe** to a clean, shareable text file.
- **Favorite recipes**, stored locally so your favorites are remembered between sessions.

### Ingredients
- **Reusable ingredient list** shared across recipes (no need to redefine "flour" every time).
- Each ingredient stores **protein, fat, and carbohydrate values** (per 100g), from which **calories are calculated automatically**.
- **Add, edit, and delete ingredients**, with usage tracking that shows which recipes use a given ingredient before you delete it.
- Support for a wide range of **units** (grams, kilograms, milliliters, liters, teaspoons, tablespoons, cups, pieces, pinches, dashes, "to taste", etc.), including friendly parsing of common synonyms (e.g. "tbsp" or "tablespoon").

### Nutritional Information
- Automatic **calorie and macronutrient calculation** for ingredients and full recipes, so you always know what you're eating.

### Client Application
- Built with **JavaFX** for a native desktop experience.
- Simple, consistent interactions: `+` to add items, `-` to remove them.
- Dedicated screens for browsing recipes, viewing recipe/ingredient details, and adding new recipes.
- Configurable **favorites file**, so favorites can be stored in a custom location if needed.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java 25, Spring Boot 3, Spring Data JPA |
| Frontend | JavaFX |
| Build tool | Maven (multi-module: `client`, `server`, `commons`) |
| Testing | JUnit, Mockito |

The project is split into three Maven modules:
- **`commons`** – shared data models (Recipe, Ingredient, Unit, etc.) used by both client and server.
- **`server`** – the Spring Boot REST API and database layer.
- **`client`** – the JavaFX desktop application that talks to the server.

---

## Getting Started

The server must be running before the client is started. You can use **Maven** (`mvn`) or the included **Maven Wrapper** (`mvnw` / `mvnw.cmd`).

### 1. Build the project
From the root of the repository:
```bash
mvn clean install
```

### 2. Run the server
From the root of the repository:
```bash
mvn -pl server -am spring-boot:run
```

### 3. Run the client
In a separate terminal:
```bash
mvn -pl client -am javafx:run
```
Make sure the server is already running before starting the client.

### Optional: Run the client with a custom favorites file
Favorite recipes are stored separately from the main config. To point to a custom favorites file:
```bash
mvn -pl client javafx:run "-Djavafx.run.args=-cfg /path/to/favorites_config.json"
```
The default favorites file lives at `client/favorites_config.json`.

---

## Using the App

- Press **`+`** on the home screen to add a new recipe.
- Select a recipe and press **`-`** to delete it.
- Click a recipe and press **Edit** to modify its details.
- Go to the **Ingredients** page and double-click an ingredient to see its details, including which recipes use it.

---

## Course Context

This project was developed for the **Collaborative Software Engineering Project** university course, as a team effort with 4 other members. It follows an agile workflow, including regular meetings, sprint planning, and code review practices as part of the course requirements.

**Team members:**
- Aryan Vidyarthi
- Kerim Bilginsoy
- Momchil Indzhov
- Xinyi Yu
- Zeynep Çakır
- Nico Ramos (me)

---

## License

See [`LICENSE.txt`](./LICENSE.txt) for details.
