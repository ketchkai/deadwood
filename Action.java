// actions a player can take on their turn. string parsing from user input to Action is handled by ActionParser
// Controller handles Action values, not strings
public enum Action {
    WHO,         // identify active player and show their info
    PLAYERS,     // show all players' locations
    BOARD,       // show the board
    MOVE,        // move to an adjacent area
    WORK,        // take a role on the current set
    ACT,         // act on current role
    REHEARSE,    // rehearse on current role
    UPGRADE,     // upgrade rank at casting office
    END_TURN,    // explicitly end current player's turn
    END_GAME,    // end the game (testing aid)
    HELP,        // list available actions
    UNKNOWN      // unrecognized input
}
