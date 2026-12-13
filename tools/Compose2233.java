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
 * 把 2233 娘素材合成到哔哩粉底上，产出图标与 banner 候选方案。
 *
 * 素材来源是一组 162x162 的透明底表情 PNG（粗描边平涂风格），
 * 因此放大时统一用双三次插值；图标尺寸控制在素材原尺寸附近，避免明显发虚。
 */
public final class Compose2233 {

    static final Color PINK = new Color(0xFB, 0x72, 0x99);
    static final Color PINK_DEEP = new Color(0x8E, 0x2B, 0x4E);

    public static void main(String[] args) throws Exception {
        File art = new File(args[0]);
        File outDir = new File(args[1]);
        outDir.mkdirs();
        BufferedImage src = ImageIO.read(art);

        // 方案 A：纯粉底 + 角色居中（最干净，启动器里最稳）
        writeIcon(src, new File(outDir, "icon-A-plain.png"), 256, 0.74f, false, false);

        // 方案 B：角色 + 白色圆形衬底（像头像牌，边界更清楚）
        writeIcon(src, new File(outDir, "icon-B-disc.png"), 256, 0.62f, true, false);

        // 方案 C：角色 + 细白描边环（提示"可点击"，也拉开与底色的层次）
        writeIcon(src, new File(outDir, "icon-C-ring.png"), 256, 0.72f, false, true);

        writeBanner(src, new File(outDir, "banner-2233.png"), 640, 360);
        System.out.println("composed to " + outDir.getAbsolutePath());
    }

    static void writeIcon(
            BufferedImage src,
            File out,
            int size,
            float fillRatio,
            boolean whiteDisc,
            boolean ring) throws Exception {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = quality(img);

        float r = size * 0.22f;
        g.setPaint(new GradientPaint(0, 0, new Color(0xFF, 0x8F, 0xB1), size, size, PINK));
        g.fill(new RoundRectangle2D.Float(0, 0, size, size, r, r));

        if (whiteDisc) {
            float d = size * 0.80f;
            g.setColor(new Color(255, 255, 255, 235));
            g.fill(new Ellipse2D.Float((size - d) / 2f, (size - d) / 2f, d, d));
        }

        float target = size * fillRatio;
        int w = Math.round(target);
        int h = Math.round(target * src.getHeight() / (float) src.getWidth());
        BufferedImage scaled = scale(src, w, h);
        g.drawImage(scaled, Math.round((size - w) / 2f), Math.round((size - h) / 2f), null);

        if (ring) {
            g.setColor(new Color(255, 255, 255, 200));
            g.setStroke(new java.awt.BasicStroke(size * 0.022f));
            g.draw(new RoundRectangle2D.Float(
                    size * 0.055f, size * 0.055f, size * 0.89f, size * 0.89f,
                    size * 0.18f, size * 0.18f));
        }

        g.dispose();
        ImageIO.write(img, "png", out);
    }

    static void writeBanner(BufferedImage src, File out, int w, int h) throws Exception {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = quality(img);

        g.setPaint(new GradientPaint(0, 0, PINK_DEEP, w, h, PINK));
        g.fillRect(0, 0, w, h);

        g.setColor(new Color(255, 255, 255, 26));
        g.fill(new Ellipse2D.Float(w * 0.58f, -h * 0.80f, w * 0.85f, w * 0.85f));

        // 素材 162px，banner 里控制在 150px 左右，接近 1:1 不虚
        int artH = Math.round(h * 0.46f);
        int artW = Math.round(artH * src.getWidth() / (float) src.getHeight());
        BufferedImage scaled = scale(src, artW, artH);
        g.drawImage(scaled, Math.round(h * 0.30f - artW / 2f), Math.round((h - artH) / 2f), null);

        int nameX = (int) (h * 0.95f);
        Fix f = pickFont(Font.BOLD, (int) (h * 0.215f), "Mikufans", w - nameX - (int) (h * 0.06f));
        g.setFont(f.font);
        g.setColor(Color.WHITE);
        int nameY = (int) (h * 0.47f);
        g.drawString("Mikufans", nameX, nameY);

        Fix sub = pickFont(Font.PLAIN, (int) (h * 0.105f), "客厅大屏 · 二次元观影", w - nameX - (int) (h * 0.06f));
        g.setFont(sub.font);
        g.setColor(new Color(255, 255, 255, 215));
        g.drawString("客厅大屏 · 二次元观影", nameX, nameY + (int) (h * 0.21f));

        g.setColor(new Color(255, 255, 255, 130));
        float pillH = h * 0.016f;
        g.fill(new RoundRectangle2D.Float(
                nameX, nameY + h * 0.285f, g.getFontMetrics().stringWidth("Mikufans") * 0.26f, pillH, pillH, pillH));

        g.dispose();
        ImageIO.write(img, "png", out);
    }

    static final class Fix {
        final Font font;

        Fix(Font font) {
            this.font = font;
        }
    }

    static Fix pickFont(int style, int preferSize, String text, int maxWidth) {
        BufferedImage probe = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pg = probe.createGraphics();
        int size = preferSize;
        while (size > 8) {
            Font f = load(style, size);
            pg.setFont(f);
            if (pg.getFontMetrics().stringWidth(text) <= maxWidth) {
                pg.dispose();
                return new Fix(f);
            }
            size--;
        }
        pg.dispose();
        return new Fix(load(style, Math.max(8, size)));
    }

    static Font load(int style, int size) {
        boolean bold = (style & Font.BOLD) != 0;
        String[] files =
            bold
                ? new String[] {"C:/Windows/Fonts/simhei.ttf", "C:/Windows/Fonts/Dengb.ttf"}
                : new String[] {"C:/Windows/Fonts/msyh.ttc", "C:/Windows/Fonts/Deng.ttf"};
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

    static BufferedImage scale(BufferedImage src, int w, int h) {
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return out;
    }

    static Graphics2D quality(BufferedImage img) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g;
    }
}
