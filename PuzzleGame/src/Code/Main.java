package Code;

import Code.database.DataBaseManager;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Set system look and feel with custom theme
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            DataBaseManager dbManager = new DataBaseManager();
            new LoginScreen(dbManager);
        });
    }
}
