package ui;

import util.UiTheme;

import javax.swing.*;
import java.awt.*;

public class ProductPanel extends JPanel {

    public ProductPanel(MedicinePanel medicinePanel) {
        setLayout(new BorderLayout(0, 0));
        UiTheme.markBg(this);

        JLabel title = new JLabel("  Products (Medicine Stock)");
        UiTheme.markText(title);
        title.setFont(UiTheme.headingFont());
        title.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));

        add(title, BorderLayout.NORTH);
        add(medicinePanel, BorderLayout.CENTER);
    }
}
