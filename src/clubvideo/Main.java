package clubvideo;

import clubvideo.ui.LoginFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Apparence système
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
