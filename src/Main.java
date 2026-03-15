import javax.swing.*;

void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        new LoginFrame().setVisible(true);
    });
}
