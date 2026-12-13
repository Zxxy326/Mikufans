import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * 生成 Mikufans 的应用图标与 TV banner 位图。
 *
 * 矢量版（mipmap-anydpi-v26 + drawable/ic_launcher_foreground.xml）覆盖 API 26+；
 * 这里补两处必须位图的地方：
 * 1. API 21~25 的旧版 mipmap 图标（各密度 PNG）
 * 2. TV 启动器 banner（640x360，需要把应用名渲染成像素）
 *
 * 形象：猫耳电视机 + 萌脸（竖椭圆大眼 + 播放三角当嘴），底色哔哩粉 #FB7299。
 * 二次元向但不靠细节取胜——TV 图标在 320px 上也要一眼认出来。
 */
public final class IconGen {

    static final Color ACCENT = new Color(0xFB, 0x72, 0x99);
    static final Color ACCENT_DEEP = new Color(0x8E, 0x2B, 0x4E);
    static final Color BODY = Color.WHITE;
    static final Color FACE = new Color(0x24, 0x1F, 0x2B);
    static final Color BLUSH = new Color(0xFF, 0x9E, 0xBB);
    static final String APP_NAME = "Mikufans";
    static final String TAGLINE = "客厅大屏 · 二次元观影";

    public static void main(String[] args) throws Exception {
        File res = new File(args[0]);
        File nodpi = new File(res, "drawable-nodpi");
        nodpi.mkdirs();

        writeBanner(new File(nodpi, "ic_launcher_banner.png"), 640, 360);

        int[] sizes = {48, 72, 96, 144, 192};
        String[] dirs = {"mipmap-mdpi", "mipmap-hdpi", "mipmap-xhdpi", "mipmap-xxhdpi", "mipmap-xxxhdpi"};
        for (int i = 0; i < sizes.length; i++) {
            File d = new File(res, dirs[i]);
            d.mkdirs();
            writeLauncher(new File(d, "ic_launcher.png"), sizes[i], false);
            writeLauncher(new File(d, "ic_launcher_round.png"), sizes[i], true);
        }
        System.out.println("icons written to " + res.getAbsolutePath());
    }

    /** 方形/圆形旧版图标：粉底 + 猫耳电视萌脸。 */
    static void writeLauncher(File out, int size, boolean round) throws Exception {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = quality(img);

        if (round) {
            g.setColor(ACCENT);
            g.fill(new Ellipse2D.Float(0, 0, size, size));
        } else {
            float r = size * 0.22f;
            g.setColor(ACCENT);
            g.fill(new RoundRectangle2D.Float(0, 0, size, size, r, r));
        }

        drawMark(g, size / 2f, size * 0.53f, size * 0.56f);

        g.dispose();
        ImageIO.write(img, "png", out);
    }

    /**
     * 核心形象：猫耳电视机。
     *
     * @param cx,cy 机体中心
     * @param s 机体宽度基准（其余尺寸按比例推导）
     */
    static void drawMark(Graphics2D g, float cx, float cy, float s) {
        float bw = s;
        float bh = s * 0.74f;
        float x = cx - bw / 2f;
        float y = cy - bh / 2f;
        float rad = s * 0.17f;

        // 猫耳：先画，机体压在上面形成"耳朵从后脑长出"的层次
        g.setColor(BODY);
        Path2D.Float earL = new Path2D.Float();
        earL.moveTo(x + bw * 0.04f, y + bh * 0.14f);
        earL.lineTo(x + bw * 0.17f, y - bh * 0.34f);
        earL.lineTo(x + bw * 0.44f, y + bh * 0.02f);
        earL.closePath();
        g.fill(earL);

        Path2D.Float earR = new Path2D.Float();
        earR.moveTo(x + bw * 0.96f, y + bh * 0.14f);
        earR.lineTo(x + bw * 0.83f, y - bh * 0.34f);
        earR.lineTo(x + bw * 0.56f, y + bh * 0.02f);
        earR.closePath();
        g.fill(earR);

        // 耳内粉色小块，增加二次元层次
        g.setColor(BLUSH);
        Path2D.Float innerL = new Path2D.Float();
        innerL.moveTo(x + bw * 0.14f, y + bh * 0.08f);
        innerL.lineTo(x + bw * 0.20f, y - bh * 0.16f);
        innerL.lineTo(x + bw * 0.35f, y + bh * 0.04f);
        innerL.closePath();
        g.fill(innerL);

        Path2D.Float innerR = new Path2D.Float();
        innerR.moveTo(x + bw * 0.86f, y + bh * 0.08f);
        innerR.lineTo(x + bw * 0.80f, y - bh * 0.16f);
        innerR.lineTo(x + bw * 0.65f, y + bh * 0.04f);
        innerR.closePath();
        g.fill(innerR);

        // 机体
        g.setColor(BODY);
        g.fill(new RoundRectangle2D.Float(x, y, bw, bh, rad, rad));

        // 眼睛：竖椭圆 + 高光
        float eyeRx = s * 0.075f;
        float eyeRy = s * 0.105f;
        float eyeY = cy - bh * 0.05f;
        g.setColor(FACE);
        g.fill(new Ellipse2D.Float(cx - s * 0.19f - eyeRx, eyeY - eyeRy, eyeRx * 2, eyeRy * 2));
        g.fill(new Ellipse2D.Float(cx + s * 0.19f - eyeRx, eyeY - eyeRy, eyeRx * 2, eyeRy * 2));

        g.setColor(BODY);
        float hl = s * 0.028f;
        g.fill(new Ellipse2D.Float(cx - s * 0.19f - eyeRx * 0.55f, eyeY - eyeRy * 0.70f, hl * 2, hl * 2));
        g.fill(new Ellipse2D.Float(cx + s * 0.19f - eyeRx * 0.55f, eyeY - eyeRy * 0.70f, hl * 2, hl * 2));

        // 腮红
        g.setColor(new Color(255, 158, 187, 170));
        float br = s * 0.068f;
        g.fill(new Ellipse2D.Float(cx - s * 0.33f - br, eyeY + eyeRy * 0.60f, br * 2, br * 0.85f));
        g.fill(new Ellipse2D.Float(cx + s * 0.33f - br, eyeY + eyeRy * 0.60f, br * 2, br * 0.85f));

        // 嘴 = 播放三角（粉色），把"视频"语义藏进表情
        g.setColor(ACCENT);
        Path2D.Float mouth = new Path2D.Float();
        float my = eyeY + eyeRy * 1.85f;
        float ms = s * 0.13f;
        mouth.moveTo(cx - ms * 0.35f, my - ms * 0.42f);
        mouth.lineTo(cx + ms * 0.55f, my);
        mouth.lineTo(cx - ms * 0.35f, my + ms * 0.42f);
        mouth.closePath();
        g.fill(mouth);
    }

    /** TV banner：粉色渐变底 + 猫耳电视 + 应用名。 */
    static void writeBanner(File out, int w, int h) throws Exception {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = quality(img);

        g.setPaint(new GradientPaint(0, 0, ACCENT_DEEP, w, h, ACCENT));
        g.fillRect(0, 0, w, h);

        g.setColor(new Color(255, 255, 255, 26));
        g.fill(new Ellipse2D.Float(w * 0.60f, -h * 0.80f, w * 0.85f, w * 0.85f));
        g.setColor(new Color(255, 179, 203, 30));
        g.fill(new Ellipse2D.Float(-w * 0.12f, h * 0.58f, w * 0.55f, w * 0.55f));

        drawMark(g, h * 0.50f, h * 0.48f, h * 0.40f);

        int nameX = (int) (h * 0.95f);
        int available = w - nameX - (int) (h * 0.06f);

        Font nameFont = fitFont(Font.BOLD, (int) (h * 0.215f), APP_NAME, available);
        g.setFont(nameFont);
        g.setColor(Color.WHITE);
        int nameWidth = g.getFontMetrics().stringWidth(APP_NAME);
        int nameY = (int) (h * 0.47f);
        g.drawString(APP_NAME, nameX, nameY);

        Font subFont = fitFont(Font.PLAIN, (int) (h * 0.105f), TAGLINE, available);
        g.setFont(subFont);
        g.setColor(new Color(255, 255, 255, 215));
        g.drawString(TAGLINE, nameX, nameY + (int) (h * 0.21f));

        g.setColor(new Color(255, 255, 255, 130));
        float pillH = h * 0.016f;
        g.fill(new RoundRectangle2D.Float(
                nameX, nameY + h * 0.285f, nameWidth * 0.26f, pillH, pillH, pillH));

        g.dispose();
        ImageIO.write(img, "png", out);
    }

    /** 按可用宽度收缩字号，保证不溢出右边界。 */
    static Font fitFont(int style, int preferSize, String text, int maxWidth) {
        BufferedImage probe = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pg = probe.createGraphics();
        int size = preferSize;
        while (size > 8) {
            Font f = pickFont(style, size);
            pg.setFont(f);
            if (pg.getFontMetrics().stringWidth(text) <= maxWidth) {
                pg.dispose();
                return f;
            }
            size--;
        }
        pg.dispose();
        return pickFont(style, Math.max(8, size));
    }

    /**
     * 选取字体。
     *
     * 标题是纯 ASCII（Mikufans），用系统中较重的无衬线；副标题含中文，必须用中文字体。
     * 注意：**msyhbd.ttc（微软雅黑粗体）渲染中文会丢部首/缺笔画**，所以中文一律避开它。
     */
    static Font pickFont(int style, int size) {
        boolean wantBold = (style & Font.BOLD) != 0;
        String[] files =
            wantBold
                ? new String[] {"C:/Windows/Fonts/simhei.ttf", "C:/Windows/Fonts/Dengb.ttf"}
                : new String[] {
                    "C:/Windows/Fonts/msyh.ttc",
                    "C:/Windows/Fonts/Deng.ttf",
                    "C:/Windows/Fonts/simhei.ttf",
                };
        for (String path : files) {
            File f = new File(path);
            if (!f.exists()) continue;
            try {
                return Font.createFont(Font.TRUETYPE_FONT, f).deriveFont((float) size);
            } catch (Exception ignored) {
                // 继续尝试下一个
            }
        }
        return new Font(Font.SANS_SERIF, style, size);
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
