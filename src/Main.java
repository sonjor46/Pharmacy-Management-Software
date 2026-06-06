import ui.LoginFrame;
/* Here is the main java file. Run this file the software automatically runs */

import util.UiTheme;
public class Main {
    public static void main(String[] args) {
        UiTheme.applyGlobal();
        javax.swing.SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}