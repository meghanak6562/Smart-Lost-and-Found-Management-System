import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Desktop Swing application entry point for the Smart Lost and Found Management System.
 * Reuses LostAndFoundService and existing domain models (Item, LostItem, FoundItem).
 */
public class SmartLostAndFoundApp {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing look and feel if system L&F is unavailable.
        }

        SwingUtilities.invokeLater(() -> {
            LostAndFoundService service = new LostAndFoundService();
            SmartLostAndFoundFrame frame = new SmartLostAndFoundFrame(service);
            frame.setVisible(true);
        });
    }
}
