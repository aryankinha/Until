import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class MakeIcon {
    static final Color PAPER = new Color(0xF7, 0xF6, 0xF2);
    static final Color INK = new Color(0x17, 0x17, 0x14);
    static final Color CLAY = new Color(0x8C, 0x4B, 0x34);
    static Font base;

    public static void main(String[] args) throws Exception {
        base = Font.createFont(Font.TRUETYPE_FONT,
                new File("/Users/aryankinha/Downloads/Until/app/src/main/res/font/inter_display_medium.ttf"));
        File res = new File("/Users/aryankinha/Downloads/Until/app/src/main/res");
        String[] names = {"mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi"};
        int[] legacy = {48, 72, 96, 144, 192};
        int[] adaptive = {108, 162, 216, 324, 432};

        for (int i = 0; i < names.length; i++) {
            File dir = new File(res, "mipmap-" + names[i]);
            dir.mkdirs();
            ImageIO.write(icon(legacy[i], true, true), "png", new File(dir, "ic_launcher.png"));
            ImageIO.write(icon(legacy[i], true, true), "png", new File(dir, "ic_launcher_round.png"));
            ImageIO.write(icon(adaptive[i], false, false), "png",
                    new File(dir, "ic_launcher_foreground.png"));
        }
        BufferedImage preview = icon(512, true, true);
        File artifacts = new File("/Users/aryankinha/Downloads/Until/artifacts");
        artifacts.mkdirs();
        ImageIO.write(preview, "png", new File(artifacts, "icon-preview.png"));
        ImageIO.write(icon(512, false, false), "png", new File(artifacts, "icon-foreground.png"));
        System.out.println("icons written");
    }

    static BufferedImage icon(int size, boolean background, boolean rounded) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        if (background) {
            g.setColor(PAPER);
            if (rounded) {
                int r = (int) (size * 0.235);
                g.fillRoundRect(0, 0, size, size, r, r);
            } else {
                g.fillRect(0, 0, size, size);
            }
        } else {
            g.setColor(new Color(0, 0, 0, 0));
            g.fillRect(0, 0, size, size);
        }

        Font font = base.deriveFont(Font.PLAIN, size * 0.56f);
        g.setFont(font);
        FontRenderContext frc = g.getFontRenderContext();
        GlyphVector gv = font.createGlyphVector(frc, "u");
        Rectangle2D b = gv.getVisualBounds();

        double glyphH = b.getHeight();
        double glyphW = b.getWidth();
        double dotR = size * 0.042;
        double gap = size * 0.045;
        double totalW = glyphW + gap + dotR * 2;
        double originX = (size - totalW) / 2.0;

        // Baseline so the lowercase body is optically centered.
        double centerY = size * 0.505;
        double baseline = centerY + glyphH / 2.0 - b.getMaxY();
        g.setColor(INK);
        g.drawString("u", (float) (originX - b.getMinX()), (float) baseline);

        double dotX = originX + glyphW + gap + dotR;
        double dotY = baseline - dotR;
        g.setColor(CLAY);
        g.fillOval((int) Math.round(dotX - dotR), (int) Math.round(dotY - dotR),
                (int) Math.round(dotR * 2), (int) Math.round(dotR * 2));

        g.dispose();
        return img;
    }
}
