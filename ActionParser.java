import java.util.HashMap;
import java.util.Map;

// translates raw user input into Action values
// allows View to stay display only
// Controller handles enum instead of parsing strings
public class ActionParser {
    private static final Map<String, Action> SYNONYMS = new HashMap<>();

    static {
        // Identify active player
        addAll(Action.WHO, "who", "active", "active player", "whose turn");

        // Show all players
        addAll(Action.PLAYERS, "players", "all players", "locations", "where");

        // Show board
        addAll(Action.BOARD, "board", "show board");

        // Movement
        addAll(Action.MOVE, "move", "go", "walk");

        // Take a role
        addAll(Action.WORK, "work", "take role", "take a role", "take part", "take a part");

        // Acting
        addAll(Action.ACT, "act", "perform");

        // Rehearsing
        addAll(Action.REHEARSE, "rehearse", "practice");

        // Upgrade
        addAll(Action.UPGRADE, "upgrade", "rank up", "level up");

        // End turn
        addAll(Action.END_TURN, "end", "end turn", "done", "pass");

        // End game
        addAll(Action.END_GAME, "end game", "quit", "exit");

        // Help
        addAll(Action.HELP, "help", "?", "commands");
    }

    private static void addAll(Action action, String... synonyms) {
        for (String s : synonyms) {
            SYNONYMS.put(s, action);
        }
    }

    // parse raw user input string into an Action
    public Action parse(String input) {
        if (input == null) return Action.UNKNOWN;
        String normalized = input.trim().toLowerCase().replaceAll("\\s+", " ");
        if (normalized.isEmpty()) return Action.UNKNOWN;
        return SYNONYMS.getOrDefault(normalized, Action.UNKNOWN);
    }
}
