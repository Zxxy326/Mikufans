import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * 用 2233 娘素材合成 TV banner。
 *
 * 版式：左侧 22 娘 + 33 娘并排（略错位，有前后层次），右侧应用名与标语。
 * 素材只有 162px，所以角色高度控制在 160px 左右，接近 1:1 避免放大发虚。
 */
public final class BannerDuo {

    static final Color PINK = new Color(0xFB, 0x72, 0x99);
    static final Color DEEP = new Color(0x8E, 0x2B, 0x4E);
    static final String NAME = "Mikufans";
    static final String TAGLINE = "客厅大屏 · 二次元观影";

    public static void main(String[] args) throws Exception {
        File dir = new File(args[0]);
        BufferedImage left = ImageIO.read(new File(dir, "maimeng.png"));   // 22 娘
        BufferedImage right = ImageIO.read(new File(dir, "daxiao.png"));   // 33 娘
        write(left, right, new File(args[1]), 640, 360);
        System.out.println("banner written");
    }

    static void write(BufferedImage l, BufferedImage r, File out, int w, int h) throws Exception {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = quality(img);

        g.setPaint(new GradientPaint(0, 0, DEEP, w, h, PINK));
        g.fillRect(0, 0, w, h);

        g.setColor(new Color(255, 255, 255, 24));
        g.fill(new Ellipse2D.Float(w * 0.55f, -h * 0.85f, w * 0.9f, w * 0.9f));
        g.setColor(new Color(255, 179, 203, 24));
        g.fill(new Ellipse2D.Float(-w * 0.14f, h * 0.62f, w * 0.6f, w * 0.6f));

        // 角色：高度 0.44h，双人横向略交叠
        int ah = Math.round(h * 0.44f);
        int aw = Math.round(ah * l.getWidth() / (float) l.getHeight());
        BufferedImage li = scale(l, aw, ah);
        BufferedImage ri = scale(r, aw, ah);
        int overlap = Math.round(aw * 0.28f);
        int total = aw * 2 - overlap;
        int startX = Math.round(h * 0.38f - total / 2f);
        g.drawImage(ri, startX + aw - overlap, Math.round((h - ah) / 2f - h * 0.015f), null);
        g.drawImage(li, startX, Math.round((h - ah) / 2f + h * 0.015f), null);

        // 文字区：自适应宽度，避免英文名被右边缘裁切
        int nameX = (int) (h * 0.80f);
        int avail = w - nameX - (int) (h * 0.06f);

        int nameSize = (int) (h * 0.19f);
        while (nameSize > 10 && textWidth(latin(Font.BOLD, nameSize), NAME) > avail) nameSize--;
        Font nameFont = latin(Font.BOLD, nameSize);
        g.setFont(nameFont);
        g.setColor(Color.WHITE);
        int nameY = (int) (h * 0.48f);
        g.drawString(NAME, nameX, nameY);
        int nameW = g.getFontMetrics().stringWidth(NAME);

        int subSize = (int) (h * 0.096f);
        while (subSize > 8 && textWidth(cjk(Font.PLAIN, subSize), TAGLINE) > avail) subSize--;
        g.setFont(cjk(Font.PLAIN, subSize));
        g.setColor(new Color(255, 255, 255, 214));
        g.drawString(TAGLINE, nameX, nameY + (int) (h * 0.20f));

        g.setColor(new Color(255, 255, 255, 128));
        float ph = h * 0.015f;
        g.fill(new RoundRectangle2D.Float(nameX, nameY + h * 0.275f, nameW * 0.30f, ph, ph, ph));

        g.dispose();
        ImageIO.write(img, "png", out);
    }

    static int textWidth(Font f, String text) {
        BufferedImage probe = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = probe.createGraphics();
        g.setFont(f);
        int w = g.getFontMetrics().stringWidth(text);
        g.dispose();
        return w;
    }

    static Font latin(int style, int size) {
        String[] files = {"C:/Windows/Fonts/segoeuib.ttf", "C:/Windows/Fonts/arialbd.ttf"};
        for (String p : files) {
            File f = new File(p);
            if (!f.exists()) continue;
            try {
                return Font.createFont(Font.TRUETYPE_FONT, f).deriveFont((float) size);
            } catch (Exception ignored) {
            }
        }
        return new Font(Font.SANS_SERIF, style, size);
    }

    static Font cjk(int style, int size) {
        String[] files = {"C:/Windows/Fonts/msyh.ttc", "C:/Windows/Fonts/simhei.ttf"};
        for (String p : files) {
            File f = new File(p);
            if (!f.exists()) continue;
            try {
                return Font.createFont(Font.TRUETYPE_FONT, f).deriveFont((float) size);
            } catch (Exception ignored) {
            }
        }
        return new Font(Font.SANS_SERIF, style, size);
    }

    static BufferedImage scale(BufferedImage s, int w, int h) {
        BufferedImage o = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = o.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(s, 0, 0, w, h, null);
        g.dispose();
        return o;
    }

    static Graphics2D quality(BufferedImage img) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        return g;
    }
}
