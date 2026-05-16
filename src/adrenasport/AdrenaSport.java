package adrenasport;

import adrenasport.view.LoginFrame;
import javax.swing.SwingUtilities;

public class AdrenaSport {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
