import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginWindow(authManager -> {
                Dashboard dashboard = new Dashboard(authManager);
                dashboard.setVisible(true);
            });
        });
    }
}