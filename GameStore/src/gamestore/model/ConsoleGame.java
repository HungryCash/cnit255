package gamestore.model;

/**
 * A game sold for a home console. Console releases carry a flat digital
 * platform licence fee on top of the retail price (free titles stay free).
 */
public class ConsoleGame extends GameTitle {

    /** Flat platform licence fee added to paid console games. */
    public static final double PLATFORM_LICENSE_FEE = 2.99;

    private String consoleName;

    /**
     * Creates a new, unsaved console game with default developer/genre.
     *
     * @param title       the title
     * @param retailPrice the list price
     * @param multiplayer whether multiplayer is supported
     * @param consoleName the target console (must not be blank)
     */
    public ConsoleGame(String title, double retailPrice, boolean multiplayer, String consoleName) {
        super(title, retailPrice, multiplayer);
        setConsoleName(consoleName);
    }

    /**
     * Full constructor used when loading from the database or from the form.
     *
     * @param id          database id (0 for new)
     * @param title       the title
     * @param developer   the developer
     * @param genre       the genre
     * @param retailPrice the list price
     * @param multiplayer whether multiplayer is supported
     * @param owned       whether the game is in the library
     * @param consoleName the target console
     */
    public ConsoleGame(int id, String title, String developer, String genre, double retailPrice,
                       boolean multiplayer, boolean owned, String consoleName) {
        super(id, title, developer, genre, retailPrice, multiplayer, owned);
        setConsoleName(consoleName);
    }

    /** @return the target console name */
    public String getConsoleName() { return consoleName; }

    /**
     * Sets the console name.
     *
     * @param consoleName the console; must not be null or blank
     * @throws IllegalArgumentException if blank
     */
    public final void setConsoleName(String consoleName) {
        if (consoleName == null || consoleName.trim().isEmpty()) {
            throw new IllegalArgumentException("Please choose a console.");
        }
        this.consoleName = consoleName.trim();
    }

    @Override
    public String getPlatformName() { return "Console"; }

    @Override
    public String getPlatformDetailValue() { return consoleName; }

    @Override
    public String getPlatformDetail() { return consoleName; }

    /**
     * Console games add a flat licence fee (unless the game is free).
     *
     * @return the price including the licence fee
     */
    @Override
    public double calculateFinalPrice() {
        if (getRetailPrice() == 0) {
            return 0.0;
        }
        return roundToCents(getRetailPrice() + PLATFORM_LICENSE_FEE);
    }

    @Override
    public String toString() {
        return super.toString() + " ConsoleGame{console='" + consoleName + "'}";
    }
}
