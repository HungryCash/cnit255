package gamestore.controller;

import gamestore.model.ConsoleGame;
import gamestore.model.GameRepository;
import gamestore.model.GameTitle;
import gamestore.model.PCGame;
import gamestore.view.GameStoreView;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;

/**
 * The Controller: the only class that knows both the Model and the View.
 * It listens to the View's buttons, validates the input, builds the correct
 * Model object (PCGame or ConsoleGame), calls the repository, and then tells
 * the View to refresh. Errors are shown with user-friendly dialogs so the
 * AWT event thread never crashes.
 */
public class GameStoreController {

    private final GameRepository repo;
    private final GameStoreView view;

    /**
     * Connects the model and view, registers listeners and loads the table.
     *
     * @param repo the repository (Model)
     * @param view the Swing window (View)
     */
    public GameStoreController(GameRepository repo, GameStoreView view) {
        this.repo = repo;
        this.view = view;
        initListeners();
        refreshView();
    }

    private void initListeners() {
        view.addAddListener(e -> handleAdd());
        view.addUpdateListener(e -> handleUpdate());
        view.addDeleteListener(e -> handleDelete());
        view.addClearListener(e -> view.clearForm());
        view.addRefreshListener(e -> handleRefresh());
        view.addSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                GameTitle selected = view.getSelectedGame();
                if (selected != null) {
                    view.showGame(selected);
                }
            }
        });
    }

    // ------------------------------------------------------------------
    // CRUD handlers
    // ------------------------------------------------------------------

    /** CREATE: validates the form, inserts a new game, refreshes the table. */
    private void handleAdd() {
        try {
            GameTitle game = buildGameFromForm(0);
            repo.create(game);
            refreshView();
            view.clearForm();
            view.setStatus("Added \"" + game.getTitle() + "\". " + libraryStats());
        } catch (Exception ex) {
            showProblem(ex);
        }
    }

    /** UPDATE: applies the form values to the selected game. */
    private void handleUpdate() {
        try {
            GameTitle selected = view.getSelectedGame();
            if (selected == null) {
                throw new IllegalStateException("Select a game in the table to update.");
            }
            GameTitle updated = buildGameFromForm(selected.getId());
            repo.update(updated);
            refreshView();
            view.clearForm();
            view.setStatus("Updated \"" + updated.getTitle() + "\". " + libraryStats());
        } catch (Exception ex) {
            showProblem(ex);
        }
    }

    /** DELETE: removes the selected game after the user confirms. */
    private void handleDelete() {
        try {
            GameTitle selected = view.getSelectedGame();
            if (selected == null) {
                throw new IllegalStateException("Select a game in the table to delete.");
            }
            int choice = JOptionPane.showConfirmDialog(view,
                    "Delete \"" + selected.getTitle() + "\" permanently?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                repo.delete(selected.getId());
                refreshView();
                view.clearForm();
                view.setStatus("Deleted \"" + selected.getTitle() + "\". " + libraryStats());
            }
        } catch (Exception ex) {
            showProblem(ex);
        }
    }

    /** READ: reloads everything from the database. */
    private void handleRefresh() {
        try {
            repo.loadFromDatabase();
            refreshView();
            view.setStatus("Reloaded from database. " + libraryStats());
        } catch (Exception ex) {
            showProblem(ex);
        }
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /**
     * Validates the form and builds a PCGame or ConsoleGame from it.
     *
     * @param id the id to give the object (0 for a new game)
     * @return the constructed game
     * @throws NumberFormatException    if price or RAM is not a number
     * @throws IllegalArgumentException if a value fails model validation
     */
    private GameTitle buildGameFromForm(int id) {
        String title = view.getTitleInput().trim();
        String developer = view.getDeveloperInput().trim();
        if (title.isEmpty()) {
            throw new IllegalArgumentException("Game title cannot be empty.");
        }
        if (developer.isEmpty()) {
            throw new IllegalArgumentException("Developer name cannot be empty.");
        }

        double price = parseDouble(view.getPriceInput(), "Price");
        String genre = view.getGenreInput();
        boolean multiplayer = view.isMultiplayerSelected();
        boolean owned = view.isOwnedSelected();

        // Polymorphism: the concrete subclass depends on the chosen platform.
        if ("PC".equals(view.getPlatformInput())) {
            int ram = parseInt(view.getMinRamInput(), "Minimum RAM");
            return new PCGame(id, title, developer, genre, price, multiplayer, owned, ram);
        }
        return new ConsoleGame(id, title, developer, genre, price, multiplayer, owned,
                view.getConsoleInput());
    }

    private double parseDouble(String text, String field) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new NumberFormatException(field + " must be a number, for example 14.99.");
        }
    }

    private int parseInt(String text, String field) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new NumberFormatException(field + " must be a whole number, for example 8.");
        }
    }

    /** Pushes the repository's current games into the View's table. */
    private void refreshView() {
        List<GameTitle> games = repo.findAll();
        view.setGames(games);
        view.setStatus(libraryStats());
    }

    /** Builds the status-bar summary using each game's polymorphic final price. */
    private String libraryStats() {
        List<GameTitle> games = repo.findAll();
        int owned = 0;
        double libraryValue = 0;
        for (GameTitle g : games) {
            if (g.isOwned()) {
                owned++;
                libraryValue += g.calculateFinalPrice();
            }
        }
        return String.format("Games: %d  |  In library: %d  |  Library value: $%.2f",
                games.size(), owned, libraryValue);
    }

    /** Shows a friendly dialog for any problem; never lets it reach the EDT. */
    private void showProblem(Exception ex) {
        String title;
        String message = ex.getMessage();
        if (ex instanceof NumberFormatException) {
            title = "Invalid Number";
        } else if (ex instanceof IllegalArgumentException || ex instanceof IllegalStateException) {
            title = "Check Your Input";
        } else if (ex instanceof SQLException) {
            title = "Database Error";
            message = "The database could not complete the request:\n" + ex.getMessage();
        } else {
            title = "Unexpected Error";
            message = "Something went wrong: " + ex;
        }
        JOptionPane.showMessageDialog(view, message, title, JOptionPane.WARNING_MESSAGE);
    }
}
