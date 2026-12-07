package gamestore.model;

/**
 * A game sold for desktop PC. PC titles are sold directly from the storefront,
 * so they receive a direct-sale discount at checkout.
 */
public class PCGame extends GameTitle {

    /** Discount rate applied to PC games (10%). */
    public static final double DIRECT_SALE_DISCOUNT = 0.10;

    private int minRamGb;

    /**
     * Creates a new, unsaved PC game with default developer/genre.
     *
     * @param title       the title
     * @param retailPrice the list price
     * @param multiplayer whether multiplayer is supported
     * @param minRamGb    minimum RAM in gigabytes (must be positive)
     */
    public PCGame(String title, double retailPrice, boolean multiplayer, int minRamGb) {
        super(title, retailPrice, multiplayer);
        setMinRamGb(minRamGb);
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
     * @param minRamGb    minimum RAM in gigabytes
     */
    public PCGame(int id, String title, String developer, String genre, double retailPrice,
                  boolean multiplayer, boolean owned, int minRamGb) {
        super(id, title, developer, genre, retailPrice, multiplayer, owned);
        setMinRamGb(minRamGb);
    }

    /** @return the minimum RAM requirement in GB */
    public int getMinRamGb() { return minRamGb; }

    /**
     * Sets the minimum RAM requirement.
     *
     * @param minRamGb RAM in GB, between 1 and 128
     * @throws IllegalArgumentException if outside the allowed range
     */
    public final void setMinRamGb(int minRamGb) {
        if (minRamGb < 1 || minRamGb > 128) {
            throw new IllegalArgumentException("Minimum RAM must be between 1 and 128 GB.");
        }
        this.minRamGb = minRamGb;
    }

    @Override
    public String getPlatformName() { return "PC"; }

    @Override
    public String getPlatformDetailValue() { return String.valueOf(minRamGb); }

    @Override
    public String getPlatformDetail() { return "Min " + minRamGb + " GB RAM"; }

    /**
     * PC games get a 10% direct-sale discount.
     *
     * @return the discounted price
     */
    @Override
    public double calculateFinalPrice() {
        return roundToCents(getRetailPrice() * (1.0 - DIRECT_SALE_DISCOUNT));
    }

    @Override
    public String toString() {
        return super.toString() + " PCGame{minRamGb=" + minRamGb + "}";
    }
}
