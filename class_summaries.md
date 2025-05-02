# Citadels Class Summaries

## 1. GameObject (Interface)
**Methods:**
- `JSONObject exportJSON()` - Export object to JSON
- `void loadJSON(JSONObject obj)` - Load object from JSON
- `GameObject generateStub()` - Generate a stub of this object

## 2. Card (Abstract Class)
**Extends/Implements:** implements GameObject
**Attributes:**
- `protected final App app`
- `private String ability`
- `private String name`

**Methods:**
- Constructor: `Card(App app, String name, String ability)`
- `abstract String toString()`
- `abstract boolean useAbility(Player player, String param)` - Attempt to use card's ability
- `String getAbility()` - Getter for ability
- `void setAbility(String ability)` - Setter for ability
- `String getName()` - Getter for name
- `void setName(String name)` - Setter for name

## 3. DistrictCard (Class)
**Extends/Implements:** extends Card
**Attributes:**
- `private String colour`
- `private int cost`
- `private int cardCountUnderMuseum`
- `private boolean abilityUsed`

**Methods:**
- Constructor: `DistrictCard(App app, String[] args)`
- `String toString()` - Override from Card
- `boolean useAbility(Player player, String param)` - Override from Card
- `JSONObject exportJSON()` - Override from GameObject
- `void loadJSON(JSONObject obj)` - Override from GameObject
- `DistrictCard generateStub()` - Override from GameObject
- `String getColour()` - Getter for colour
- `int getCost()` - Getter for cost
- `boolean betterColourThan(DistrictCard other)` - Compare card colours
- `int getCardCountUnderMuseum()` - Getter for cardCountUnderMuseum
- `boolean isAbilityUsed()` - Getter for abilityUsed
- `void setAbilityUsed(boolean abilityUsed)` - Setter for abilityUsed

## 4. CharacterCard (Class)
**Extends/Implements:** extends Card
**Attributes:**
- `private int rank`

**Methods:**
- Constructor: `CharacterCard(App app, String name, String ability, int rank)`
- `String toString()` - Override from Card
- `boolean useAbility(Player player, String param)` - Override from Card
- `JSONObject exportJSON()` - Override from GameObject
- `void loadJSON(JSONObject obj)` - Override from GameObject
- `CharacterCard generateStub()` - Override from GameObject
- `int getRank()` - Getter for rank

## 5. Player (Abstract Class)
**Extends/Implements:** implements GameObject
**Attributes:**
- `protected final App app`
- `private final ArrayList<DistrictCard> cityCards`
- `private ArrayList<DistrictCard> handCards`
- `private ArrayList<String> faceUpCharactersNames`
- `private CharacterCard characterCard`
- `private int playerNum`
- `private int goldTokens`
- `private int builtCount`
- `private boolean abilityUsed`
- `private boolean firstCity`
- `private boolean alive`

**Methods:**
- Constructor: `Player(App app, int playerNum)`
- `abstract int chooseCharacterCard(LinkedList<CharacterCard> characterCards, ArrayList<CharacterCard> faceUpCards)`
- `abstract void gainResources()`
- `abstract void moreActions()`
- `abstract int useAbility(ArrayList<String> characterNames)`
- `JSONObject exportJSON()` - Override from GameObject
- `void loadJSON(JSONObject obj)` - Override from GameObject
- `boolean build(String targetNum)` - Build a district
- `int calculateScore()` - Calculate player's score
- `void destroyCard(DistrictCard card, boolean byWarlord)` - Destroy a card
- `int gainExtraCoinsFromCard(String colour)` - Get extra coins from card
- `boolean notDuplicated(DistrictCard targetCard)` - Check if card is duplicated
- `void printRow(Object leftCol, Object rightCol)` - Print table row
- `void redraw(DistrictCard card)` - Redraw a card
- `void swapHandCards(Player other)` - Swap hand cards with another player
- `void verifyFirstCity()` - Verify if this is the first complete city
- Various getters and setters for all attributes

## 6. HumanPlayer (Class)
**Extends/Implements:** extends Player
**Methods:**
- Constructor: `HumanPlayer(App app, int playerNum)`
- `int chooseCharacterCard(LinkedList<CharacterCard> characterCards, ArrayList<CharacterCard> faceUpCards)` - Override from Player
- `void gainResources()` - Override from Player
- `void moreActions()` - Override from Player
- `int useAbility(ArrayList<String> characterNames)` - Override from Player
- `Player generateStub()` - Override from GameObject

## 7. ComputerPlayer (Class)
**Extends/Implements:** extends Player
**Attributes:**
- Private attributes for AI decision-making

**Methods:**
- Constructor: `ComputerPlayer(App app, int playerNum)`
- `int chooseCharacterCard(LinkedList<CharacterCard> characterCards, ArrayList<CharacterCard> faceUpCards)` - Override from Player
- `void gainResources()` - Override from Player
- `void moreActions()` - Override from Player
- `int useAbility(ArrayList<String> characterNames)` - Override from Player
- `Player generateStub()` - Override from GameObject
- Various AI strategy methods

## 8. App (Class)
**Attributes:**
- Various game state attributes

**Methods:**
- Game lifecycle methods
- Card management methods
- Player management methods
- Game mechanics methods

## 9. Util (Class)
**Methods:**
- Static utility methods for common operations
- Random number generation
- Input/output helpers
- Collection handling methods

## 10. ExitException (Class)
**Extends/Implements:** extends Exception
**Methods:**
- Constructor: `ExitException()`

## 11. RunCmdReturn (Class)
**Attributes:**
- `private String result`
- `private int code`

**Methods:**
- Constructor: `RunCmdReturn(String result, int code)`
- `String getResult()` - Getter for result
- `int getCode()` - Getter for code

## 12. Threshold (Class)
**Attributes:**
- Static threshold constants for game mechanics

**Methods:**
- Getters for threshold values 