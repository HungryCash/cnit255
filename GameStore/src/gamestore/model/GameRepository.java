package gamestore.model;

import java.sql.SQLException;
import java.util.ArrayList;

/**
 * The contract for storing and retrieving games. The controller depends on this
 * interface and does not know which database sits behind it.
 */
public interface GameRepository {

    /**
     * Reloads every game from the database into the in-memory cache.
     *
     * @throws SQLException if the database cannot be read
     */
    void loadFromDatabase() throws SQLException;

    /**
     * Returns all cached games.
     *
     * @return a copy of the cached list
     */
    ArrayList<GameTitle> findAll();

    /**
     * Finds one game by id.
     *
     * @param id the game id
     * @return the game, or null if none exists
     */
    GameTitle findById(int id);

    /**
     * CREATE: inserts a new game and assigns its generated id.
     *
     * @param game the game to insert
     * @return the same game with its id set
     * @throws SQLException if the insert fails
     */
    GameTitle create(GameTitle game) throws SQLException;

    /**
     * UPDATE: saves changes to an existing game (matched by id).
     *
     * @param game the game with its changed values
     * @return the updated game
     * @throws SQLException if the update fails or no row matches
     */
    GameTitle update(GameTitle game) throws SQLException;

    /**
     * DELETE: removes a game by id.
     *
     * @param id the id of the game to remove
     * @throws SQLException if the delete fails or no row matches
     */
    void delete(int id) throws SQLException;
}
