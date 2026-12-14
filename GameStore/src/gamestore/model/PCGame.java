package gamestore.model;

/**
 * A game sold for desktop PC. PC titles are sold directly from the storefront,
 * so they receive a direct-sale discount at checkout.
 */
public class PCGame extends GameTitle {

   
    public static final double DIRECT_SALE_DISCOUNT = 0.10; // This is the discount rate. 

    private int minRamGb;

    /**
     * Creates a new, unsaved PC game with default developer and genre.
     */
    public PCGame(String title, double retailPrice, boolean multiplayer, int minRamGb) {
        super(title, retailPrice, multiplayer);
        setMinRamGb(minRamGb);
    }

    /**
     * Full constructor used when loading from the database or from the form.
     */
    public PCGame(int id, String title, String developer, String genre, double retailPrice,
                  boolean multiplayer, boolean owned, int minRamGb) {
        super(id, title, developer, genre, retailPrice, multiplayer, owned);
        setMinRamGb(minRamGb);
    }

    /** Returns the minimum RAM requirement in GB */
    public int getMinRamGb() { return minRamGb; }

    /**
     * Sets the minimum RAM requirement.
     */
    public final void setMinRamGb(int minRamGb) {
        if (minRamGb < 1 || minRamGb > 128) {
            throw new IllegalArgumentException("Minimum RAM must be between 1 and 128 GB."); // Throws IllegalArgumentException if the amount of RAM is outside the limit. 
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
     * Returns the discounted price. 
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
