package gamestore.model;

/**
 * Abstract base class for every game sold in the Indie Game Digital Storefront.
 * This class belongs to the Model layer and is not dependent on the GUI .
 */
public abstract class GameTitle {

    
    public static final double MAX_PRICE = 999.99; // This is the max price the store front can accept. 

    private int id;                 // null or 0 is not saved to the database. 
    private String title;
    private String developer;
    private String genre;
    private double retailPrice;
    private boolean multiplayer;
    private boolean owned;          // set to true, as the user owns it. 

    /**
     * Creates a brand-new game that has not been stored yet (id = 0),
     * using default developer/genre values and not owned. (Must be selected by the user.)
     */
    protected GameTitle(String title, double retailPrice, boolean multiplayer) {
        this(0, title, "Independent Studio", "Other", retailPrice, multiplayer, false);
    }

    /**
     * Full constructor, used when loading a game from the database.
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


    /**
     * Returns the platform family name, e.g. "PC" or "Console".
     */
    public abstract String getPlatformName();

    /**
     * Returns the raw platform-specific value (e.g. "8" GB of RAM or the
     * console name).
     */
    public abstract String getPlatformDetailValue();

    /**
     * Returns a human readable description of the platform-specific attribute.
     */
    public abstract String getPlatformDetail();

    /**
     * Calculates the final price a customer pays at checkout. Each platform
     * applies its own rule (PC: direct-sale discount, Console: licence fee).
     */
    public abstract double calculateFinalPrice();

    /**
     * Builds a one-line summary using the polymorphic methods above.
     */
    public String getStatusSummary() {
        return String.format("%s [%s, %s] - $%.2f - %s - %s", // place holders for the formated one-line summary
                title, getPlatformName(), getPlatformDetail(), calculateFinalPrice(),
                multiplayer ? "Multiplayer" : "Single-player", 
                owned ? "In Library" : "In Store");
    }

    /**
     * Rounds a dollar amount to two decimal places.
     */
    protected static double roundToCents(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }

    // Getters and setters

    /** Return the database id (0 if not stored yet) */
    public int getId() { return id; }

    /** Set the database id */
    public void setId(int id) { this.id = id; }

    /** Return the game title */
    public String getTitle() { return title; }

    /**
     * Sets the title.
     */
    public final void setTitle(String title) { 
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Game title cannot be empty."); // Throws IllegalArgumentException if the title is left blank by the user. 
        }
        this.title = title.trim();
    }

    /** Returns the developer */
    public String getDeveloper() { return developer; }

    /**
     * Sets the developer.
     */
    public final void setDeveloper(String developer) {
        if (developer == null || developer.trim().isEmpty()) { // Throws IllegalArgumentException if the developer name is left blank by the user. 
            throw new IllegalArgumentException("Developer name cannot be empty.");
        }
        this.developer = developer.trim();
    }

    /** Returns the genre */
    public String getGenre() { return genre; }

    /**
     * Sets the genre.
     */
    public final void setGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) { // Throws IllegalArgumentException if the genre is left blank by the user. 
            throw new IllegalArgumentException("Genre cannot be empty.");
        }
        this.genre = genre.trim();
    }

    /** Returns the retail (list) price */
    public double getRetailPrice() { return retailPrice; }

    /**
     * Sets the retail price.
     */
    public final void setRetailPrice(double retailPrice) {
        if (Double.isNaN(retailPrice) || Double.isInfinite(retailPrice)
                || retailPrice < 0 || retailPrice > MAX_PRICE) {
            throw new IllegalArgumentException( // Throws IllegalArgumentException if the price is negative, if the number is too large, or if the input is not a number. 
                    "Price must be between 0.00 and " + MAX_PRICE + ".");
        }
        this.retailPrice = roundToCents(retailPrice);
    }

    /** Returns true if multiplayer is supported */
    public boolean isMultiplayer() { return multiplayer; }

   
    public void setMultiplayer(boolean multiplayer) { this.multiplayer = multiplayer; }

    /** Returns true if the game is in the player's library */
    public boolean isOwned() { return owned; }

    
    public void setOwned(boolean owned) { this.owned = owned; }

    @Override
    public String toString() { // Formats the one-line summary
        return "GameTitle{id=" + id + ", title='" + title + "', developer='" + developer
                + "', genre='" + genre + "', platform=" + getPlatformName()
                + ", price=" + String.format("%.2f", retailPrice)
                + ", multiplayer=" + multiplayer + ", owned=" + owned + "}";
    }
}
