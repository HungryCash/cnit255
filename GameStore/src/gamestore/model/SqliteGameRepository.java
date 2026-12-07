package gamestore.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 * Data Access Object that stores games in a local SQLite database and keeps an
 * in-memory {@code ArrayList} cache synchronized with it. The database file and
 * table are created automatically on first run.
 */
public class SqliteGameRepository implements GameRepository {

    /** Default database location (a file next to the application). */
    public static final String DEFAULT_URL = "jdbc:sqlite:project.db";

    private static final String TYPE_PC = "PC";
    private static final String TYPE_CONSOLE = "CONSOLE";

    private final String url;
    private final ArrayList<GameTitle> cache = new ArrayList<>();

    /** Creates a repository that uses {@link #DEFAULT_URL}. */
    public SqliteGameRepository() {
        this(DEFAULT_URL);
    }

    /**
     * Creates a repository for the given JDBC URL.
     *
     * @param url a SQLite JDBC URL such as {@code jdbc:sqlite:project.db}
     */
    public SqliteGameRepository(String url) {
        this.url = url;
    }

    /**
     * Opens a new connection to the database.
     *
     * @return an open connection (caller closes it)
     * @throws SQLException if the driver is missing or the connection fails
     */
    private Connection connect() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver not found. "
                    + "Add lib/sqlite-jdbc-3.41.2.2.jar to the project libraries.", e);
        }
        return DriverManager.getConnection(url);
    }

    /**
     * Creates the table if it is missing, inserts sample games into an empty
     * table, then loads everything into the cache.
     *
     * @throws SQLException if setup fails
     */
    public void initialize() throws SQLException {
        String createTable =
                "CREATE TABLE IF NOT EXISTS games ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "game_type TEXT NOT NULL CHECK (game_type IN ('PC','CONSOLE')), "
                + "title TEXT NOT NULL, "
                + "developer TEXT NOT NULL, "
                + "genre TEXT NOT NULL, "
                + "price REAL NOT NULL, "
                + "multiplayer INTEGER NOT NULL DEFAULT 0, "
                + "owned INTEGER NOT NULL DEFAULT 0, "
                + "min_ram_gb INTEGER, "
                + "console_name TEXT)";
        int rowCount;
        try (Connection conn = connect();
             Statement st = conn.createStatement()) {
            st.executeUpdate(createTable);
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM games")) {
                rs.next();
                rowCount = rs.getInt(1);
            }
        }
        if (rowCount == 0) {
            seedSampleData();
        }
        loadFromDatabase();
    }

    /** Inserts a few sample indie games so the storefront is not empty. */
    private void seedSampleData() throws SQLException {
        create(new PCGame(0, "Hollow Garden", "Moss Studio", "Adventure", 14.99, false, true, 4));
        create(new PCGame(0, "Pixel Pirates", "Tidal Bytes", "Platformer", 9.99, true, false, 2));
        create(new PCGame(0, "Rogue Lantern", "Candle Games", "Roguelike", 19.99, false, false, 8));
        create(new ConsoleGame(0, "Starfall Racers", "Nova Works", "Racing", 24.99, true, false, "Nintendo Switch"));
        create(new ConsoleGame(0, "Tiny Tavern", "Hearth Studio", "Simulation", 12.99, false, true, "PlayStation 5"));
        create(new ConsoleGame(0, "Echoes of Ash", "Lantern Lab", "RPG", 29.99, true, false, "Xbox Series X|S"));
    }

    // ------------------------------------------------------------------
    // READ
    // ------------------------------------------------------------------

    @Override
    public void loadFromDatabase() throws SQLException {
        String sql = "SELECT id, game_type, title, developer, genre, price, multiplayer, owned, "
                   + "min_ram_gb, console_name FROM games ORDER BY id";
        ArrayList<GameTitle> loaded = new ArrayList<>();
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                loaded.add(mapRow(rs));
            }
        }
        cache.clear();
        cache.addAll(loaded);
    }

    /** Converts the current result-set row into a PCGame or ConsoleGame. */
    private GameTitle mapRow(ResultSet rs) throws SQLException {
        try {
            int id = rs.getInt("id");
            String type = rs.getString("game_type");
            String title = rs.getString("title");
            String developer = rs.getString("developer");
            String genre = rs.getString("genre");
            double price = rs.getDouble("price");
            boolean multiplayer = rs.getInt("multiplayer") == 1;
            boolean owned = rs.getInt("owned") == 1;

            if (TYPE_PC.equals(type)) {
                return new PCGame(id, title, developer, genre, price, multiplayer, owned,
                        rs.getInt("min_ram_gb"));
            }
            return new ConsoleGame(id, title, developer, genre, price, multiplayer, owned,
                    rs.getString("console_name"));
        } catch (IllegalArgumentException e) {
            throw new SQLException("A stored game record is invalid: " + e.getMessage(), e);
        }
    }

    @Override
    public ArrayList<GameTitle> findAll() {
        return new ArrayList<>(cache);
    }

    @Override
    public GameTitle findById(int id) {
        for (GameTitle g : cache) {
            if (g.getId() == id) {
                return g;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    // CREATE
    // ------------------------------------------------------------------

    @Override
    public GameTitle create(GameTitle game) throws SQLException {
        String sql = "INSERT INTO games (game_type, title, developer, genre, price, "
                   + "multiplayer, owned, min_ram_gb, console_name) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindGame(ps, game);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    game.setId(keys.getInt(1));
                }
            }
        }
        cache.add(game);
        return game;
    }

    // ------------------------------------------------------------------
    // UPDATE
    // ------------------------------------------------------------------

    @Override
    public GameTitle update(GameTitle game) throws SQLException {
        String sql = "UPDATE games SET game_type=?, title=?, developer=?, genre=?, price=?, "
                   + "multiplayer=?, owned=?, min_ram_gb=?, console_name=? WHERE id=?";
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindGame(ps, game);
            ps.setInt(10, game.getId());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No game with id " + game.getId() + " exists.");
            }
        }
        cache.removeIf(g -> g.getId() == game.getId());
        cache.add(game);
        cache.sort((a, b) -> Integer.compare(a.getId(), b.getId()));
        return game;
    }

    // ------------------------------------------------------------------
    // DELETE
    // ------------------------------------------------------------------

    @Override
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM games WHERE id=?";
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No game with id " + id + " exists.");
            }
        }
        cache.removeIf(g -> g.getId() == id);
    }

    /**
     * Binds parameters 1-9 shared by INSERT and UPDATE. The platform-specific
     * columns are filled according to the concrete subclass.
     */
    private void bindGame(PreparedStatement ps, GameTitle game) throws SQLException {
        boolean isPc = game instanceof PCGame;
        ps.setString(1, isPc ? TYPE_PC : TYPE_CONSOLE);
        ps.setString(2, game.getTitle());
        ps.setString(3, game.getDeveloper());
        ps.setString(4, game.getGenre());
        ps.setDouble(5, game.getRetailPrice());
        ps.setInt(6, game.isMultiplayer() ? 1 : 0);
        ps.setInt(7, game.isOwned() ? 1 : 0);
        if (isPc) {
            ps.setInt(8, ((PCGame) game).getMinRamGb());
            ps.setNull(9, java.sql.Types.VARCHAR);
        } else {
            ps.setNull(8, java.sql.Types.INTEGER);
            ps.setString(9, ((ConsoleGame) game).getConsoleName());
        }
    }
}
