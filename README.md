# Citadels

**Citadels** is a Java command-line implementation of the *Citadels* strategy board game, built with Object-Oriented Programming principles, polymorphic card and player hierarchies, JSON state persistence, and heuristic AI opponents.

## System Architecture

- **Language & Build**: Java with **Gradle** (`build.gradle`), JUnit 5 for unit testing, and **JaCoCo** for code coverage reporting.
- **Serialization (`GameObject`)**: Uniform state contract (`exportJSON()`, `loadJSON(JSONObject)`, `generateStub()`) using `json-simple` for mid-game saving and loading.
- **Polymorphic Hierarchies**:
  - `Card` → `DistrictCard` (Noble, Religious, Trade, Military, and Unique purple abilities such as Museum, Laboratory, and Smithy) and `CharacterCard` (Ranks 1–8: Assassin through Warlord).
  - `Player` → `HumanPlayer` (interactive CLI) and `ComputerPlayer` (heuristic AI).
- **Documentation**: Architecture and design diagrams are included in `Design_Report.tex`, `Designe_Report.pdf`, `UML.drawio`, `UML.pdf`, and `class_summaries.md`.

## Key Features

- **Full Turn & Rules Engine**: Character drafting, gold/card income, district construction, unique district abilities, and end-game scoring (base costs, first-finisher and completion bonuses, all-five-colors bonus).
- **Heuristic AI Players**: Evaluates hand sizes, gold reserves, and opponent scores to draft roles, build districts, and target leading players.
- **Mid-Game Save & Load**: Persist and restore full match state to structured JSON files.

## Setup & Running

```bash
./gradlew build   # Compile, run tests, and build citadels.jar
./gradlew run     # Start an interactive game in the terminal
./gradlew test    # Run the JUnit 5 test suite
```
