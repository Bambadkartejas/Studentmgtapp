import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class StudentManagementSystem {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing look and feel
        }

        SwingUtilities.invokeLater(() -> {
            StudentManager manager = new StudentManager();
            StudentManagementUI ui = new StudentManagementUI(manager);
            ui.setVisible(true);
        });
    }
}
