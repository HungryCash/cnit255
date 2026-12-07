package gamestore.model;

/**
 * Abstract base class for every game sold in the Indie Game Digital Storefront.
 * <p>
 * It defines the shared data (title, developer, genre, retail price, multiplayer
 * support, library ownership) and the polymorphic contract that each platform
 * subclass must fulfil: how the final checkout price is calculated and how the
 * platform-specific detail is described.
 * <p>
 * This class belongs to the Model layer and has no GUI dependency.
 */
public abstract class GameTitle {

    /** Highest retail price the storefront accepts. */
    public static final double MAX_PRICE = 999.99;

    private int id;                 // 0 = not yet saved in the database
    private String title;
    private String developer;
    private String genre;
    private double retailPrice;
    private boolean multiplayer;
    private boolean owned;          // true = already in the player's library

    /**
     * Creates a brand-new game that has not been stored yet (id = 0),
     * using default developer/genre values and not owned.
     *
     * @param title       the game title (must not be blank)
     * @param retailPrice the list price in dollars (0 to {@link #MAX_PRICE})
     * @param multiplayer whether the game supports multiplayer
     */
    protected GameTitle(String title, double retailPrice, boolean multiplayer) {
        this(0, title, "Independent Studio", "Other", retailPrice, multiplayer, false);
    }

    /**
     * Full constructor, used when loading a game from the database.
     *
     * @param id          the unique database id (0 for a new game)
     * @param title       the game title
     * @param developer   the studio or developer name
     * @param genre       the genre label
     * @param retailPrice the list price in dollars
     * @param multiplayer whether multiplayer is supported
     * @param owned       whether the game is already in the library
     */
    protected GameTitle(int id, String title, String developer, String genre,
                        double retailPrice, boolean multiplayer, boolean owned) {
        this.id = id;
        setTitle(title);
        setDeveloper(developer);
        setGenre(genre);
        setRetailPrice(retailPrice);
        this.multiplayer = multiplayer;
        this.owned = owned;
    }

    // ------------------------------------------------------------------
    // Polymorphic contract
    // ------------------------------------------------------------------

    /**
     * Returns the platform family name, e.g. "PC" or "Console".
     *
     * @return the platform name
     */
    public abstract String getPlatformName();

    /**
     * Returns the raw platform-specific value (e.g. "8" GB of RAM or the
     * console name). Used to refill form fields and to persist the record.
     *
     * @return the raw platform detail value
     */
    public abstract String getPlatformDetailValue();

    /**
     * Returns a human readable description of the platform-specific attribute.
     *
     * @return e.g. "Min 8 GB RAM" or "Nintendo Switch"
     */
    public abstract String getPlatformDetail();

    /**
     * Calculates the final price a customer pays at checkout. Each platform
     * applies its own rule (PC: direct-sale discount, Console: licence fee).
     *
     * @return the final price, rounded to cents
     */
    public abstract double calculateFinalPrice();

    /**
     * Builds a one-line summary using the polymorphic methods above.
     *
     * @return a formatted status summary
     */
    public String getStatusSummary() {
        return String.format("%s [%s, %s] - $%.2f - %s - %s",
                title, getPlatformName(), getPlatformDetail(), calculateFinalPrice(),
                multiplayer ? "Multiplayer" : "Single-player",
                owned ? "In Library" : "In Store");
    }

    /**
     * Rounds a dollar amount to two decimal places.
     *
     * @param amount the raw amount
     * @return the amount rounded to cents
     */
    protected static double roundToCents(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }

    // ------------------------------------------------------------------
    // Getters and validated setters
    // ------------------------------------------------------------------

    /** @return the database id (0 if not stored yet) */
    public int getId() { return id; }

    /** @param id the database id */
    public void setId(int id) { this.id = id; }

    /** @return the game title */
    public String getTitle() { return title; }

    /**
     * Sets the title.
     *
     * @param title the title; must not be null or blank
     * @throws IllegalArgumentException if the title is blank
     */
    public final void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Game title cannot be empty.");
        }
        this.title = title.trim();
    }

    /** @return the developer name */
    public String getDeveloper() { return developer; }

    /**
     * Sets the developer.
     *
     * @param developer the developer; must not be null or blank
     * @throws IllegalArgumentException if the developer is blank
     */
    public final void setDeveloper(String developer) {
        if (developer == null || developer.trim().isEmpty()) {
            throw new IllegalArgumentException("Developer name cannot be empty.");
        }
        this.developer = developer.trim();
    }

    /** @return the genre */
    public String getGenre() { return genre; }

    /**
     * Sets the genre.
     *
     * @param genre the genre; must not be null or blank
     * @throws IllegalArgumentException if the genre is blank
     */
    public final void setGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            throw new IllegalArgumentException("Genre cannot be empty.");
        }
        this.genre = genre.trim();
    }

    /** @return the retail (list) price */
    public double getRetailPrice() { return retailPrice; }

    /**
     * Sets the retail price.
     *
     * @param retailPrice a price between 0 and {@link #MAX_PRICE}
     * @throws IllegalArgumentException if the price is negative, too large or not a number
     */
    public final void setRetailPrice(double retailPrice) {
        if (Double.isNaN(retailPrice) || Double.isInfinite(retailPrice)
                || retailPrice < 0 || retailPrice > MAX_PRICE) {
            throw new IllegalArgumentException(
                    "Price must be between 0.00 and " + MAX_PRICE + ".");
        }
        this.retailPrice = roundToCents(retailPrice);
    }

    /** @return true if multiplayer is supported */
    public boolean isMultiplayer() { return multiplayer; }

    /** @param multiplayer true if multiplayer is supported */
    public void setMultiplayer(boolean multiplayer) { this.multiplayer = multiplayer; }

    /** @return true if the game is in the player's library */
    public boolean isOwned() { return owned; }

    /** @param owned true if the game is in the player's library */
    public void setOwned(boolean owned) { this.owned = owned; }

    @Override
    public String toString() {
        return "GameTitle{id=" + id + ", title='" + title + "', developer='" + developer
                + "', genre='" + genre + "', platform=" + getPlatformName()
                + ", price=" + String.format("%.2f", retailPrice)
                + ", multiplayer=" + multiplayer + ", owned=" + owned + "}";
    }
}
