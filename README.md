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

The game supports 4–7 players. Player 1 is always the human player; the others are computer-controlled. At startup the game asks `Enter how many players [4-7]:`.

## Supported Commands

Commands are typed at the `>` prompt. If you type an unknown command or `help`, the game prints the help message.

| Command | Description |
|---|---|
| `t` | Process turns: move to the next step of the game (e.g. the next computer player's turn). |
| `hand` | Show the cards in your hand and how much gold you have. |
| `gold [p]` | Show a player's gold (player 1 if `p` is omitted), e.g. `You have 4 gold.` |
| `build <h>` | Build the district at position `h` in your hand. |
| `citadel [p]` / `list [p]` / `city [p]` | Show the districts in player `p`'s city (player 1 if omitted). |
| `all` | Show every player's card count, gold and city. |
| `action` | Explain your character's special ability and how to use it. |
| `action swap <player>` | Magician: swap hands with another player. |
| `action redraw <id1,id2,...>` | Magician: discard the listed hand positions and draw the same number of cards. |
| `action destroy <player> <id>` | Warlord: destroy the district at position `id` in a player's city, for one gold less than its cost. |
| `card <purple_card_name> {params}` | Use the special ability of a purple district you have built (`card <name> help` or `card <name> ?` shows how). |
| `info <h>` / `info <name>` | Show what a purple card in your hand does, or what a character does. |
| `end` | End your turn (`You ended your turn.`). |
| `save <file>` / `load <file>` | Save the game to a JSON file, or load a game from one. |
| `debug` | Turn debug mode on or off. In debug mode you can see computer players' hands. |
| `exit` / `quit` | Leave the game. Any unsaved progress is lost. |
| `help` | Show the list of commands. |

### Turn Prompts

- **Character selection**: `Choose your character. Available characters: ...`. Type a character name, e.g. `assassin`.
- **Assassin / Thief**: `Who do you want to kill? Choose a character from 2-8:` / `Who do you want to steal from? Choose a character from 3-8:`. Type a number.
- **Income**: `Collect 2 gold or draw two cards and pick one [gold/cards]:`. Type `gold` or `cards`. If you choose `cards`, keep one with `collect card <option>`.

### Example Output

```
> build 2
Built Docks [green3]
> all
Player 1 (you): cards=3 gold=1 city=Docks [green3]
Player 2: cards=4 gold=2 city=
```

When the game ends, it prints how each player's score was calculated and announces the winner.

## Errors and Invalid Input

Invalid input never crashes the game. It prints a message and waits for the next command. Common messages:

| Situation | Message |
|---|---|
| Typing a command when it is not your turn | `It is not your turn. Press t to continue with other player turns.` |
| Building or using actions outside your turn | `You cannot build outside your turn.` / `You cannot perform actions outside your turn.` |
| Not enough gold | `You cannot afford to build this building.` / `You cannot afford to destroy this card.` |
| Duplicate district | `You cannot build duplicated districts.` |
| Over the build limit (1 per turn, 3 for the Architect) | `You cannot build any more buildings in this turn.` |
| Bad card or player number | `Invalid card number. Expected a number between 1 and N, Got X.` / `Invalid player number. Expected a number between 1 and N, Got X.` |
| Invalid character choice | `Invalid character. Please try again.` |
| Unknown `action` subcommand | `Unknown action X, type 'action' for help.` |
| Character with no `action` ability | `Your character does not have any special ability that requires 'action' command.` |
| Using an ability a second time | `You cannot use this ability again in this turn.` |
| Magician swapping with themself | `You cannot swap cards with yourself.` |
| Warlord restrictions | `You cannot destroy a district in a city with 8 or more districts.`, `You cannot destroy a district Bishop while the character is alive.`, `The Keep cannot be destroyed by the Warlord`, `You cannot destroy your own city.` |
| Save / load failure | `Cannot save to '<file>'. Check if the filename is valid and if you have the permission to access the file.` / `Cannot load '<file>'. File not found` |
