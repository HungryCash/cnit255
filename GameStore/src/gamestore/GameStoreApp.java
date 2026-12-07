package gamestore;

import gamestore.controller.GameStoreController;
import gamestore.model.SqliteGameRepository;
import gamestore.view.GameStoreView;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Application launcher. Creates the Model, the View and the Controller and
 * shows the window.
 */
public class GameStoreApp {

    /**
     * Program entry point.
     *
     * @param args unused
     */
    public static void main(String[] args) {
        
        SwingUtilities.invokeLater(() -> {

            try {
                SqliteGameRepository repo = new SqliteGameRepository();   // Model
                repo.initialize();
                GameStoreView view = new GameStoreView();                 // View
                new GameStoreController(repo, view);                      // Controller
                view.setVisible(true);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                        "Could not open the database:\n" + e.getMessage(),
                        "Startup Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
