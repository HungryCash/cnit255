package gamestore;

import gamestore.controller.GameStoreController;
import gamestore.model.SqliteGameRepository;
import gamestore.view.GameStoreView;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * This is the application launcher. It creates the model, view, and controller. It also shows the window. 
 */
public class GameStoreApp {


    public static void main(String[] args) {
        
        SwingUtilities.invokeLater(() -> {

            try {
                SqliteGameRepository repo = new SqliteGameRepository();   // Creates Model
                repo.initialize();
                GameStoreView view = new GameStoreView();                 // Creates View
                new GameStoreController(repo, view);                      // Creates Controller
                view.setVisible(true); // This is the line that shows the user the window. 
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                        "Could not open the database:\n" + e.getMessage(),
                        "Startup Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
