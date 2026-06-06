package util;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.net.URL;

public final class ImageLoader {

    private ImageLoader() {}

    public static ImageIcon load(String path, int maxW, int maxH) {
        ImageIcon icon = loadRaw(path);
        if (icon == null || icon.getIconWidth() <= 0) {
            return null;
        }
        Image img = icon.getImage();
        double scale = Math.min((double) maxW / icon.getIconWidth(), (double) maxH / icon.getIconHeight());
        int w = (int) (icon.getIconWidth() * scale);
        int h = (int) (icon.getIconHeight() * scale);
        return new ImageIcon(img.getScaledInstance(w, h, Image.SCALE_SMOOTH));
    }

    public static ImageIcon loadRaw(String path) {
        File file = new File(path);
        if (file.exists()) {
            return new ImageIcon(path);
        }
        URL url = ImageLoader.class.getResource("/" + path);
        if (url != null) {
            return new ImageIcon(url);
        }
        return null;
    }
}
