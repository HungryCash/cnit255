package gamestore.model;

/**
 * Games sold for consoles. 
 */
public class ConsoleGame extends GameTitle {

    /** Flat platform licence fee added to paid console games. */
    public static final double PLATFORM_LICENSE_FEE = 2.99;

    private String consoleName;

    /**
     * Creates a new, unsaved console game with default developer/genre.
     */
    public ConsoleGame(String title, double retailPrice, boolean multiplayer, String consoleName) {
        super(title, retailPrice, multiplayer);
        setConsoleName(consoleName);
    }

    /**
     * Full constructor used when loading from the database or from the form.
     */
    public ConsoleGame(int id, String title, String developer, String genre, double retailPrice,
                       boolean multiplayer, boolean owned, String consoleName) {
        super(id, title, developer, genre, retailPrice, multiplayer, owned);
        setConsoleName(consoleName);
    }

    /** Return the target console name */
    public String getConsoleName() { return consoleName; }

    /**
     * Sets the console name.
     */
    public final void setConsoleName(String consoleName) {
        if (consoleName == null || consoleName.trim().isEmpty()) {  // Makes sure that the user sets the consoleNaeme field. 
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
     * Returns the game price with the fee. 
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
