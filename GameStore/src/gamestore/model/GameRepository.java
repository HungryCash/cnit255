package gamestore.model;

import java.sql.SQLException;
import java.util.ArrayList;

/**
 * The contract for storing and retrieving games. It is important to know the controller does not know what database sits behind this repository. 
 * However the controller relies on this repository to function. 
 */
public interface GameRepository {

    /**
     * Reloads every game from the database into the in-memory cache.
     */
    void loadFromDatabase() throws SQLException; // Throws a SQL exception if the database can't be read.

    /**
     * Returns all cached games.
     */
    ArrayList<GameTitle> findAll();

    /**
     * Finds one game by id.
     * Returns null if no game is found. 
     */
    GameTitle findById(int id);

    /**
     * Create: inserts a new game and assigns its generated id.
     */
    GameTitle create(GameTitle game) throws SQLException;

    /**
     * Update: saves changes to an existing game (matched by id).
     */
    GameTitle update(GameTitle game) throws SQLException; // Throws a SQL exception if the update fails or if no row matches. 

    /**
     * Delete: removes a game by id.
     */
    void delete(int id) throws SQLException; // Throws SQL exception if the delete fails or no row matches. 
}
