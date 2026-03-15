import javax.swing.JOptionPane;
import java.awt.Component;

public class AlertService {

    private AlertService() {}   // clase utilitaria, no instanciar

    public static void success(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Listo", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void warning(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Atención", JOptionPane.WARNING_MESSAGE);
    }

    public static void error(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String msg) {
        int result = JOptionPane.showConfirmDialog(
                parent, msg, "Confirmar",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        return result == JOptionPane.YES_OPTION;
    }
}