import javax.swing.*;
import java.awt.*;

public class BackgroundPanel extends JPanel {

    private final Image gambar;

    public BackgroundPanel(String namaFile) {
        ImageIcon icon = new ImageIcon(namaFile);
        if (icon.getIconWidth() <= 0) {
            System.out.println("Gambar gagal dimuat: "
                + new java.io.File(namaFile).getAbsolutePath());
        }
        gambar = icon.getImage();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(gambar, 0, 0, getWidth(), getHeight(), this);
    }
}
