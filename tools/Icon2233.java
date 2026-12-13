import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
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
 * 生成 Mikufans 图标（22 娘 + 33 娘双人）与 TV banner。
 *
 * 关键点：素材 PNG 的透明留白并不均匀（底边 margin=0、上方 24~32px），
 * 直接按画布居中会整体偏下。因此这里一律走「先合成 -> 量 alpha 包围盒 ->
 * 按包围盒缩放到目标占比 -> 对齐画布中心」的流程，输出位置可预测。
 */
public final class Icon2233 {

    static final Color PINK = new Color(0xFB, 0x72, 0x99);
    static final Color PINK_LIGHT = new Color(0xFF, 0x8F, 0xB1);
    static final Color DEEP = new Color(0x8E, 0x2B, 0x4E);
    static final String NAME = "Mikufans";
    static final float OVERLAP = 0.26f;

    public static void main(String[] args) throws Exception {
        File artDir = new File(args[0]);
        File res = new File(args[1]);
        BufferedImage left = ImageIO.read(new File(artDir, "maimeng.png"));   // 22 娘
        BufferedImage right = ImageIO.read(new File(artDir, "daxiao.png"));   // 33 娘

        File nodpi = new File(res, "drawable-nodpi");
        nodpi.mkdirs();

        // 1. 自适应图标前景 432x432：内容占宽 76%
        writeForeground(left, right, new File(nodpi, "ic_launcher_foreground.png"), 432, 0.76f);

        // 2. 旧版 mipmap：粉底 + 双人（各密度单独渲染）
        int[] sizes = {48, 72, 96, 144, 192};
        String[] dirs = {"mipmap-mdpi", "mipmap-hdpi", "mipmap-xhdpi", "mipmap-xxhdpi", "mipmap-xxxhdpi"};
        for (int i = 0; i < sizes.length; i++) {
            File d = new File(res, dirs[i]);
            d.mkdirs();
            writeLegacy(left, right, new File(d, "ic_launcher.png"), sizes[i], false);
            writeLegacy(left, right, new File(d, "ic_launcher_round.png"), sizes[i], true);
        }

        // 3. TV banner：角色左区、名称右区，无中文
        writeBanner(left, right, new File(nodpi, "ic_launcher_banner.png"), 640, 360);
        System.out.println("icons written to " + res.getAbsolutePath());
    }

    /** 在 2 倍画布上合成双人，避免角色超出后被裁。 */
    static BufferedImage duo(BufferedImage l, BufferedImage r, int canvasW, int canvasH, float widthRatio) {
        int aw = Math.round(canvasW * widthRatio / (2f - OVERLAP));
        int ah = Math.round(aw * l.getHeight() / (float) l.getWidth());
        BufferedImage li = scale(l, aw, ah);
        BufferedImage ri = scale(r, aw, ah);

        BufferedImage tmp = new BufferedImage(canvasW * 2, canvasH * 2, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = quality(tmp);
        int overlap = Math.round(aw * OVERLAP);
        int startX = canvasW - (aw * 2 - overlap) / 2;
        int baseY = canvasH - ah / 2;
        g.drawImage(ri, startX + aw - overlap, baseY - Math.round(ah * 0.03f), null);
        g.drawImage(li, startX, baseY + Math.round(ah * 0.03f), null);
        g.dispose();
        return tmp;
    }

    /** 量 alpha 包围盒，按内容缩放到目标宽度并居中输出。 */
    static BufferedImage fitContent(BufferedImage src, int canvasW, int canvasH, float widthRatio) {
        int[] box = alphaBox(src);
        int w = box[2] - box[0] + 1;
        int h = box[3] - box[1] + 1;
        float s = (canvasW * widthRatio) / (float) w;

        BufferedImage out = new BufferedImage(canvasW, canvasH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = quality(out);
        int dw = Math.round(w * s);
        int dh = Math.round(h * s);
        int dx = Math.round((canvasW - dw) / 2f);
        int dy = Math.round((canvasH - dh) / 2f);
        g.drawImage(src, dx, dy, dx + dw, dy + dh, box[0], box[1], box[0] + w, box[1] + h, null);
        g.dispose();
        return out;
    }

    static void writeForeground(BufferedImage l, BufferedImage r, File out, int size, float widthRatio) throws Exception {
        BufferedImage composed = duo(l, r, size, size, widthRatio);
        ImageIO.write(fitContent(composed, size, size, widthRatio), "png", out);
    }

    static void writeLegacy(BufferedImage l, BufferedImage r, File out, int size, boolean round) throws Exception {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = quality(img);
        if (round) {
            g.setPaint(new GradientPaint(0, 0, PINK_LIGHT, size, size, PINK));
            g.fill(new Ellipse2D.Float(0, 0, size, size));
        } else {
            float rad = size * 0.22f;
            g.setPaint(new GradientPaint(0, 0, PINK_LIGHT, size, size, PINK));
            g.fill(new RoundRectangle2D.Float(0, 0, size, size, rad, rad));
        }
        g.dispose();

        BufferedImage art = fitContent(duo(l, r, size, size, 0.72f), size, size, 0.72f);
        Graphics2D g2 = quality(img);
        g2.setComposite(AlphaComposite.SrcOver);
        g2.drawImage(art, 0, 0, null);
        g2.dispose();
        ImageIO.write(img, "png", out);
    }

    static void writeBanner(BufferedImage l, BufferedImage r, File out, int w, int h) throws Exception {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = quality(img);

        g.setPaint(new GradientPaint(0, 0, DEEP, w, h, PINK));
        g.fillRect(0, 0, w, h);
        g.setColor(new Color(255, 255, 255, 24));
        g.fill(new Ellipse2D.Float(w * 0.58f, -h * 0.90f, w * 0.95f, w * 0.95f));
        g.setColor(new Color(255, 179, 203, 24));
        g.fill(new Ellipse2D.Float(-w * 0.16f, h * 0.66f, w * 0.62f, w * 0.62f));

        // 角色区：左侧 46% 宽、整高，内容占该区宽度 88% 并垂直居中
        int zoneW = Math.round(w * 0.58f);
        g.drawImage(fitContent(duo(l, r, zoneW, h, 0.92f), zoneW, h, 0.92f), Math.round(w * 0.035f), 0, null);

        // 名称区：从 0.50w 起，按可用宽度自适应，垂直居中
        int nameX = Math.round(w * 0.61f);
        int avail = w - nameX - Math.round(w * 0.05f);
        int size = (int) (h * 0.22f);
        while (size > 10 && latinWidth(size) > avail) size--;
        Font f = latin(Font.BOLD, size);
        g.setFont(f);
        g.setColor(Color.WHITE);
        java.awt.FontMetrics fm = g.getFontMetrics();
        int baseline = Math.round(h / 2f + (fm.getAscent() - fm.getDescent()) / 2f);
        g.drawString(NAME, nameX, baseline);

        g.dispose();
        ImageIO.write(img, "png", out);
    }

    static int[] alphaBox(BufferedImage img) {
        int minX = img.getWidth(), minY = img.getHeight(), maxX = -1, maxY = -1;
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                if ((img.getRGB(x, y) >>> 24) > 16) {
                    if (x < minX) minX = x;
                    if (y < minY) minY = y;
                    if (x > maxX) maxX = x;
                    if (y > maxY) maxY = y;
                }
            }
        }
        if (maxX < 0) return new int[] {0, 0, img.getWidth() - 1, img.getHeight() - 1};
        return new int[] {minX, minY, maxX, maxY};
    }

    static int latinWidth(int size) {
        BufferedImage probe = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = probe.createGraphics();
        g.setFont(latin(Font.BOLD, size));
        int w = g.getFontMetrics().stringWidth(NAME);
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
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g;
    }
}
